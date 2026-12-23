// The TV stage (Tv.astro scales it to its frame), driven by the arrow keys like the D-pad (WICG spatial navigation
// polyfill, contained in the stage), Enter as OK, Escape as Back. The TV takes the keys only once it holds the
// focus (a click, Tab, or arriving at #tv): the page's own arrows keep scrolling it until then.
// The key hints along the bottom follow focus: each focusable (or its container) carries data-hints (JSON).
import 'spatial-navigation-polyfill';

const frame = document.querySelector<HTMLElement>('.tv-frame');
const stage = document.querySelector<HTMLElement>('.tv');

if (frame && stage) {
  const visible = (e: HTMLElement) => e.getClientRects().length > 0;
  const start = () => stage.querySelector<HTMLElement>('[data-focus-start]')?.focus({ preventScroll: true });

  const hintsOut = stage.querySelector<HTMLElement>('[data-hints-out]');
  const showHints = (from: Element | null) => {
    if (!hintsOut) return;
    const src = from?.closest<HTMLElement>('[data-hints]') ?? stage.querySelector<HTMLElement>('[data-focus-start]');
    const list: string[] = src?.dataset.hints ? JSON.parse(src.dataset.hints) : [];
    hintsOut.replaceChildren(...list.map((h) => Object.assign(document.createElement('span'), { textContent: h })));
  };
  stage.addEventListener('focusin', (e) => showHints(e.target as Element));
  showHints(null);

  // Arrow keys move focus inside the TV (the polyfill's search, its own key handling off) while it holds the focus;
  // elsewhere on the page they scroll as usual. A click on the TV wakes it at its default focus.
  const DIRS: Record<string, 'left' | 'right' | 'up' | 'down'> = { ArrowLeft: 'left', ArrowRight: 'right', ArrowUp: 'up', ArrowDown: 'down' };
  const spatnav = (window as any).__spatialNavigation__;
  if (spatnav) spatnav.keyMode = 'NONE';
  window.addEventListener('keydown', (e) => {
    const dir = DIRS[e.key];
    if (!dir || e.altKey || e.ctrlKey || e.metaKey || e.shiftKey) return;
    if (!stage.contains(document.activeElement)) return;
    // An explicit target wins (data-nav-up=".radio-pill"), as the app's per-screen focus map.
    const key = 'nav' + dir[0].toUpperCase() + dir.slice(1);
    const sel = (document.activeElement as HTMLElement).dataset[key];
    const target = sel ? stage.querySelector<HTMLElement>(sel) : null;
    if (target && visible(target)) {
      e.preventDefault();
      target.focus({ preventScroll: true });
    }
    else {
      // Only search: the polyfill's navigate() scrolls the page 40px when nothing lies that way.
      // Nothing that way inside the TV: stay put rather than leave for the page's links.
      const from = document.activeElement as HTMLElement & { spatialNavigationSearch?: (d: string, o: object) => HTMLElement | null };
      const next = from.spatialNavigationSearch?.(dir, { container: stage });
      if (next && stage.contains(next)) {
        e.preventDefault();
        next.focus({ preventScroll: true });
      }
      // Nothing that way inside the TV: the key is left to the page, which scrolls.
      return;
    }
  });

  stage.addEventListener('keydown', (e) => {
    // Escape is Back inside the TV: it closes what is open there, and never leaves this page for another.
    if (e.key === 'Escape') {
      const close = [...stage.querySelectorAll<HTMLElement>('[data-back]')].find((b) => visible(b) || visible(b.parentElement!));
      if (close) { e.preventDefault(); close.click(); }
    }
  });

  // A click on the TV's frame (not on one of its controls) wakes it at its default focus.
  stage.addEventListener('pointerdown', (e) => {
    if (!(e.target as HTMLElement).closest('a[href], button, [tabindex]') && !stage.contains(document.activeElement)) start();
  });

  // Arriving from another screen of the TV (links end in #tv): focus lands where the app puts it.
  if (location.hash === '#tv' && !stage.contains(document.activeElement)) start();
}
