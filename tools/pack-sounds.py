#!/usr/bin/env python3
"""Makes the sounds in app/src/main/assets smaller without changing a single sample. Plain Python, nothing to install.

  python3 tools/pack-sounds.py

announce/*.wav (16-bit mono) gets a .flac copy in app/src/release/assets, checked by decoding it again, which a release
carries instead (app/build.gradle). The .wav stays: run this again after recording one.
adhan/*.mp3 loses its ID3 tags (titles, cover pictures), which nothing reads; the audio frames stay byte for byte.
"""
import hashlib, math, os, sys, wave
from array import array

BLOCK, ORDER, PREC = 4096, 12, 14


class Bits:
    def __init__(self): self.v, self.n, self.out = 0, 0, bytearray()

    def put(self, value, n):
        self.v = self.v << n | value & (1 << n) - 1; self.n += n
        if self.n >= 512: self.flush()

    def flush(self):
        k = self.n // 8; r = self.n - 8 * k
        self.out += (self.v >> r).to_bytes(k, 'big'); self.v &= (1 << r) - 1; self.n = r

    def pad(self): self.put(0, -self.n % 8); self.flush()


def crc(data, poly, bits):
    c, top, mask = 0, 1 << bits - 1, (1 << bits) - 1
    for b in data:
        c ^= b << bits - 8
        for _ in range(8): c = (c << 1 ^ poly if c & top else c << 1) & mask
    return c


def rice(res, order):
    """(bits, partition order, parameters) of the cheapest Rice coding of a block's residual."""
    best, n = None, len(res) + order
    fold = [r << 1 if r >= 0 else -r * 2 - 1 for r in res]
    for po in range(7):
        if n % (1 << po) or n >> po <= order: break
        size, at, total, ks = n >> po, 0, 0, []
        for p in range(1 << po):
            part = fold[at:at + size - (order if p == 0 else 0)]; at += len(part)
            guess = max(0, int(math.log2(sum(part) / len(part) + 1)))
            cost, k = min((sum(v >> k for v in part) + len(part) * (k + 1), k) for k in range(max(0, guess - 1), min(14, guess + 2) + 1))
            total += cost + 4; ks.append(k)
        if best is None or total < best[0]: best = total, po, ks
    return best, fold


def predictors(x):
    """Quantised linear predictors of rising order (Levinson-Durbin on a windowed block): (coefficients, shift)."""
    n = len(x)
    w = [v * (0.5 - 0.5 * math.cos(2 * math.pi * (i + 0.5) / n)) for i, v in enumerate(x)]
    ac = [sum(a * b for a, b in zip(w, w[k:])) for k in range(ORDER + 1)]
    if ac[0] == 0: return
    a, err = [], ac[0] * (1 + 1e-9)
    for i in range(ORDER):
        k = (ac[i + 1] - sum(a[j] * ac[i - j] for j in range(i))) / err
        a = [a[j] - k * a[i - 1 - j] for j in range(i)] + [k]; err *= 1 - k * k
        if err <= 0: return
        if i + 1 in (4, 6, 8, 10, 12):
            shift = min(15, PREC - 1 - max(0, math.frexp(max(map(abs, a)))[1])); lim = (1 << PREC - 1) - 1
            if shift >= 0: yield [max(-lim, min(lim, round(c * (1 << shift)))) for c in a], shift


def residual(x, q, shift):
    o = len(q); r = q[::-1]
    return [x[i] - (sum(c * v for c, v in zip(r, x[i - o:i])) >> shift) for i in range(o, len(x))]


def encode(pcm, rate):
    x = array('h', pcm)
    if sys.byteorder == 'big': x.byteswap()
    frames = []
    for f, at in enumerate(range(0, len(x), BLOCK)):
        b = list(x[at:at + BLOCK]); choices = []
        if len(b) > 2 * ORDER:
            for q, shift in predictors(b) or ():
                best, fold = rice(residual(b, q, shift), len(q))
                choices.append((best[0] + len(q) * (16 + PREC), best, fold, q, shift))
        w = Bits(); w.put(0b111111111111100, 15); w.put(0, 1)
        w.put(0b0111, 4); w.put(0, 4); w.put(0, 4); w.put(0b100, 3); w.put(0, 1)
        if f < 128: w.put(f, 8)
        else: w.put(0xC0 | f >> 6, 8); w.put(0x80 | f & 63, 8)
        w.put(len(b) - 1, 16); w.flush(); w.put(crc(w.out, 7, 8), 8)
        pick = min(choices, key=lambda c: c[0]) if choices else None
        if len(set(b)) == 1: w.put(0, 8); w.put(b[0], 16)
        elif pick is None or pick[0] >= 16 * len(b):
            w.put(1 << 1, 8)
            for v in b: w.put(v, 16)
        else:
            _, (_, po, ks), fold, q, shift = pick; o = len(q)
            w.put((32 | o - 1) << 1, 8)
            for v in b[:o]: w.put(v, 16)
            w.put(PREC - 1, 4); w.put(shift, 5)
            for c in q: w.put(c, PREC)
            w.put(0, 2); w.put(po, 4); i = 0
            for p, k in enumerate(ks):
                w.put(k, 4)
                for v in fold[i:i + (len(b) >> po) - (o if p == 0 else 0)]: w.put(1, (v >> k) + 1); w.put(v, k); i += 1
        w.pad(); w.put(crc(w.out, 0x8005, 16), 16); w.flush(); frames.append(bytes(w.out))
    s = Bits(); s.put(BLOCK, 16); s.put(BLOCK, 16); s.put(min(map(len, frames)), 24); s.put(max(map(len, frames)), 24)
    s.put(rate, 20); s.put(0, 3); s.put(15, 5); s.put(len(x), 36); s.flush()
    return b'fLaC' + bytes([0x80, 0, 0, 34]) + bytes(s.out) + hashlib.md5(pcm).digest() + b''.join(frames)


def decode(flac):
    """Reads back what encode writes, from the bits alone."""
    n = int.from_bytes(flac[18:26], 'big') & (1 << 36) - 1
    bits = bin(int.from_bytes(b'\1' + flac[42:], 'big'))[3:]; p, out = 0, array('h')

    def get(k, signed=False):
        nonlocal p
        v = int(bits[p:p + k], 2) if k else 0; p += k
        return v - (1 << k) if signed and v >> k - 1 else v
    while len(out) < n:
        assert get(15) == 0b111111111111100; p += 17
        p += 16 if bits[p] == '1' else 8
        size = get(16) + 1; p += 8; kind = get(8) >> 1
        if kind == 0: b = [get(16, True)] * size
        elif kind == 1: b = [get(16, True) for _ in range(size)]
        else:
            o = kind - 31; b = [get(16, True) for _ in range(o)]
            prec = get(4) + 1; shift = get(5); q = [get(prec, True) for _ in range(o)][::-1]; get(2); po = get(4)
            for part in range(1 << po):
                k = get(4)
                for _ in range((size >> po) - (o if part == 0 else 0)):
                    e = bits.index('1', p); v = e - p << k; p = e + 1; v |= get(k)
                    b.append((v >> 1 ^ -(v & 1)) + (sum(c * s for c, s in zip(q, b[-o:])) >> shift))
        out.extend(b); p += -p % 8 + 16
    if sys.byteorder == 'big': out.byteswap()
    return out.tobytes()


def untagged(b):
    """The MP3 without its ID3v2 tag in front and its ID3v1 tag at the end."""
    start = 10 + (b[6] << 21 | b[7] << 14 | b[8] << 7 | b[9]) if b[:3] == b'ID3' else 0
    end = len(b) - 128 if b[-128:-125] == b'TAG' else len(b)
    return b[start:end]


def main():
    if len(sys.argv) != 1: sys.exit(__doc__)
    src = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app', 'src')
    assets, packed = os.path.join(src, 'main', 'assets'), os.path.join(src, 'release', 'assets', 'announce')
    os.makedirs(packed, exist_ok=True)
    was = now = 0
    for folder, ext in (('announce', '.wav'), ('adhan', '.mp3')):
        d = os.path.join(assets, folder)
        for name in sorted(os.listdir(d)) if os.path.isdir(d) else ():
            path = os.path.join(d, name)
            if not name.endswith(ext): continue
            with open(path, 'rb') as f: old = f.read()
            if ext == '.mp3':
                new = untagged(old)
                if new != old:
                    with open(path, 'wb') as f: f.write(new)
            else:
                with wave.open(path) as w:
                    if w.getparams()[:2] != (1, 2): print('left as it is:', name); continue
                    pcm, rate = w.readframes(w.getnframes()), w.getframerate()
                new = encode(pcm, rate)
                if decode(new) != pcm: sys.exit(f'{name}: the packed copy differs; nothing changed')
                with open(os.path.join(packed, name[:-4] + '.flac'), 'wb') as f: f.write(new)
            was += len(old); now += len(new); print(f'{name}: {len(old)} -> {len(new)}')
    print(f'all: {was} -> {now}')


if __name__ == '__main__': main()
