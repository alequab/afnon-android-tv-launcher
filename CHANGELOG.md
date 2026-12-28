# Changelog

All notable changes to Afnon. Versions match `versionName` in `app/build.gradle` and the `vX.Y` git tags.

## [Unreleased]

### Added
- The phone installer asks first which TV you have. For an LG TV it shows the steps for Afnon LG Lite (any LG TV) or Afnon LG
  (a rooted one), with the TV's address and the newest version already in the commands, and sends them to your computer.
- The phone installer can put egyjs's original Afnon on an Android TV too (**Which Afnon**).
- The website's install page and footer link to all four versions of Afnon.
- Settings → What's new lists this fork's versions too, from 0.9.0.1.

### Fixed
- The phone installer: what scrolls stays between the stages and the buttons. In 0.12.0.1 a long page, the first one too, showed
  under the buttons. The installer in that release was replaced with this one (1.2.0) the same evening.
- The phone installer in Arabic: «مواقيت الصلاة في القاهرة» (it read «لـالقاهرة»), and the ticks on the last page stand clear of their
  words. In Indonesian the stage bars are level.
- Settings → Colours: with Eastern digits the small Home's clock no longer touches the date, and the prayers' names sit inside their
  cells.
- Indonesian: this fork's own features no longer show in English: the fasting reminders, the day in detail, the text size, turning
  the TV on for the adhan, updates and the clock that isn't set. The hadiths' meaning stays in English until it has a checked
  translation. The spoken reminder's row now names the words it says.
- The website's preview: in Eastern digits a version has the same separator throughout (0.11.2 read «٠٫١١.٢»).

### Documentation
- The README's Arabic list has every feature of the English one, and its permissions table the two for Wi-Fi. The documents say where
  to open an issue. The website tells of the days to Ramadan and of a second OK on Stop.
- The README says what still shows in English when Afnon is in Indonesian. Tested TVs has the TCL C06 after a restart.

## [0.12.0.1] - 2026-12-27

Built on egyjs's 0.12: everything under 0.12, 0.11.2, 0.11.1 and 0.11 below is in it. Much of that began in this fork. New to a TV
that has 0.10.0.2:

### Fixed
- Home no longer closes when Down is pressed while nothing is focused.
- Settings: a choice being changed (◀▶, before OK) is dropped when you leave with the Home key. It was still there when you came
  back, and the next OK saved it.
- Arranging the favourites keeps the saved apps that aren't installed just now.
- TCL remote buttons: Afnon changes only its own. It used to clear the ones that the TV or other apps had set.
- The phone installer in Arabic: the dots of a final «ي» and the tails under a line are no longer cut («في» read «فى»).
- The call to prayer: a double press on Stop no longer starts the adhan again. The first OK stops it and the remote moves to
  Dismiss, so a second OK closes the screen. The same when the adhan ends by itself. Up and OK still play it again.

### Added
- Home counts the days to Ramadan in Indonesian too, and the phone installer speaks Indonesian.
- A QR code for this fork's phone installer, on the README and on every page of the website.

### Changed
- Favourites as icons only: larger icons with rounded corners. With six, an icon that fills its square needs no tile.

### Documentation
- The README opens in Arabic, its links download this fork's files, and its pictures are drawn by the app's own
  code. The website, the tested TVs, the credits, the design system and the contributor guide follow this version too.

## [0.12] - 2026-12-25

### Fixed
- The adhan voices: the list opens in silence, and a voice plays when you move to it. It used to play the current adhan
  aloud as it opened, at any hour.
- Arabic: the titles of lists keep the marks above their letters (the hamza of «أذان الفجر», the shadda of «القرّاء»), and
  «الحقيقي» under the Qibla the dots of its ي. On a 720p TV three labels in Settings lost those dots too.
- Settings → Radio, in English and Indonesian: the help under Screen off while listening fits its line. It stopped in the
  middle of a word, before saying that any key brings the screen back. In Indonesian the row's long choices also wrapped
  its name and pushed the help out of the row; two of them are shorter.
- Screensaver: the widest times stay on one line, a little smaller. 10:00 م or 10:00 PM broke into two (13 minutes a day in
  Arabic with Western digits, 32 in English and Indonesian) and pushed the last line out of the arch.
- The adhan while Afnon's screensaver shows: closing it could put the TV to sleep instead of opening the call, on TVs
  that sleep once their idle time is over. Afnon now wakes the TV first.
- The call to prayer and Home's reminder: as either comes up, OK and Back do nothing for two and a half seconds and no
  button is lit. They were meant for what was on: an OK pressed just then stopped the adhan as it began, a Back closed
  its screen, and on Home the reminder closed unread.
- Today & Qibla: OK on a prayer opens its adhan's two choices, on the one it has now, so an extra OK changes nothing. One
  OK used to turn it off, and the screen opens on the next prayer: a double press on Home's button silenced that adhan
  until someone turned it on again. Sunrise, which has no adhan, no longer shows a bell.
- The Home key closes what is open over Home: the radio's card, its station list and the inputs. It did nothing while one
  of them was open.
- Settings: a list, or a choice being changed, closes when you leave with the Home key. It was still there when you came
  back, even hours later, and the next OK saved it: another calculation method, for one.
- TCL remote buttons: when a button was let go and taken again within a second, two delayed writes ran in turn: the
  first put the saved TCL entry back and deleted its copy, the second wrote Afnon's over it, and the saved entry was
  lost. A newer write now replaces the one still waiting. Found in the review of #41.

### Added
- Home: from 1 Rajab the second line of the arch counts the days to Ramadan («رمضان بعد 45 يومًا»), by the Hijri date above
  it with its adjustment. On a Friday it stands beside «سورة الكهف اليوم», and so does the suhoor on a Ramadan Friday, which
  Al-Kahf used to hide by day.
- Website pages for mosques, Ramadan 1448, and TCL / Xiaomi / Sony / Hisense TVs (Arabic and English).
- The phone installer now speaks Indonesian, like the launcher (it was Arabic and English only).

### Changed
- Favourites as icons only: larger icons with rounded corners. With six, an icon that fills its square needs no tile.
- Website and listings now lead with installing from your phone (the phone installer), with the APK as the
  developers' link, and say the current numbers: 245 cities in 45 countries, 16 adhan voices, 19 Quran radio
  stations and reciters, Arabic, English and Indonesian.

## [0.11.2] - 2026-12-24

### Fixed
- TCL remote buttons: Afnon emptied every entry in TCL's key remapping that it didn't map itself, including
  TCL's own and other apps', so those buttons stopped working. It now changes only its own entries, saves a TCL
  entry it takes over, and puts it back when it lets that button go. `tools/restore.sh` does the same instead of
  deleting the whole list. Reported by the Awan TV project (discussion #36).

## [0.11.1] - 2026-12-24

### Fixed
- Android 8: Home and Today & Qibla crashed as they opened. They called `TextView.setLineHeight`, which is Android 9's; now
  older versions get the same line spacing another way.
- Settings → Calculation method names only the prayers a method adds minutes to. Most add one to Dhuhr alone, but the
  line said Dhuhr, Asr and Maghrib. The times themselves were right.
- Inputs in night mode: the focused row's words and dot take the focus colour (`focus.text`), not lapis, which is nearly
  black on night mode's focus fill (1.5:1, now 6.5:1). By day nothing changes.
- Ramadan on Home: by day the arch says the suhoor it shows is tomorrow's, and shows none on the last day (it named a
  suhoor for Eid's morning). A Ramadan Friday keeps «سورة الكهف اليوم» until Maghrib. The Maghrib that begins the first
  night is no longer tagged «الإفطار», and the last day's keeps its tag in the evening.
- Arabic key hints put «OK» before what it does, as «رجوع» already was: a hint starting with Latin letters was laid out
  left to right. All apps' hold hint names OK, as in English. In Arabic lines the ° follows its number, and the room
  direction's keys use the chosen digits.
- Today & Qibla: with the room direction set, the big number is how far to turn from the TV, as the needle and the words
  under it already were. It stayed the bearing from north, so 157° could stand beside «القبلة أمامك».
- Arabic: the dots of a final «ي» and marks above a letter are no longer cut («الوضع الليلي» read «الليلى»). A single line's box
  stopped at the font's own height, and Arabic draws past it. Nothing moves.

## [0.11] - 2026-12-24

### Added
- Settings → Display → **Colours**: lapis (as before, the default), emerald, deep emerald, turquoise, burgundy,
  plum or kiswa black on every screen, each with a sample of its colours in the list. Only the ground, surfaces
  and grey-blue text change; gold, plaster text and the calligraphy stay. Each keeps the lightness of the lapis
  colour it replaces, so text keeps its contrast, and the star lattice is a little stronger where gold shows less
  on the ground, so it stands out as on lapis. Night mode keeps its own palette over any of them. The web preview
  has the same row.
- `afnon-mihrab/tokens.themes.json`: the schemes, as overrides of `tokens.json` like `tokens.night.json`.
  `npm run tokens` puts each into `Tokens.java` (`Tokens.use(theme, night)`, `Tokens.THEMES`) and the site's
  CSS (`.tv[data-theme]`).
- American English when the city in Location is in the United States: favorites and colors, and dates as
  "December 21, 2026". Elsewhere English stays British, as before. Settings switches as soon as the city changes.
- Settings → Display → **Screensaver**: the Quran's verses instead of the next prayer (which stays the default),
  one after another from the first surah to the last or in the order of revelation, round to the start at the end.
  Each order carries on from the last verse it showed, or starts from a surah picked from a list. Each verse is in
  Amiri as large as fits, with its reference and, in English, the Saheeh International translation, stays as long as
  it takes to read (20 s to 2 min) and has a spot of its own, so nothing burns in. **Time and next prayer under the
  verse** can be turned off.
- **Verse of the day** in the same list: one verse all day, the next one tomorrow, by the TV's date alone. It moves to
  a new spot every minute.
- The Quran text is Tanzil's (`assets/quran/quran-simple.txt`, CC BY 3.0, never edited), with its surah names and
  order of revelation in `Mushaf`. The translation isn't in the source (Tanzil: non-commercial use only):
  `tools/fetch-translation.sh` downloads it, from `install.sh` and the release steps in `gh.md`. Without it the
  verses show in Arabic only.
- Up to six favourites, all on Home at once. All apps' hold-OK menu has **Add to favourites** (while there are
  fewer than six) and, on a favourite when there are more than four, **Remove from favourites**. Home's row fits
  the number chosen: four look exactly as before, five or six share the same width with narrower tiles, and the
  header's buttons go down to (and come back up from) the row's second, next-to-last and last tile.
- Settings → Display: **Favourites as icons only**. Each favourite shows its icon alone, larger; the focused app's
  name is in the key hints, and every favourite tile has the app's name for TalkBack.
- Phone installer: **Your favourites** offers up to six on a TV with this release (four on older ones), and keeps
  the five or six already chosen on the TV.
- **Bahasa Indonesia.** Settings → Display & language → Language now offers Indonesia, and "TV" picks it when the
  TV's language is Indonesian. Every screen is translated (`TextId`), with Kemenag/KBBI spelling for the prayers
  (Subuh, Zuhur, Asar, Magrib, Isya) and the Hijri months, Indonesian dates and weekdays, and Indonesian country
  names in Location. Surah names follow Kemenag too. What's new, radio stations, adhan voices and the screensaver's
  verse translation stay in English. The phone installer's `SetupProvider` accepts `locale=id` (API 2).

### Fixed
- Today & Qibla: the next-prayer name and countdown in the arch, and the key hints, sit exactly where Home has
  them, so they no longer jump when you open the screen and go back.
- Home no longer crashes on D-pad Down when nothing has focus.
- Arranging favourites (All apps or the phone installer) keeps the saved apps that aren't installed just now, so a
  reinstall brings them back.
- Phone installer: Indonesian can be chosen, on a TV whose Afnon has it.
- The cleanup list no longer offers Android's VPN, certificate and hotel Wi-Fi sign-in packages.
- `tools/fetch-translation.sh` leaves no half download in assets; `tools/install.sh` is executable again.

### Changed
- `SetupProvider.API` 2: `apps` rows' `fav` is 0–5 and `favourites` takes up to six packages.

## [0.10.0.2] - 2026-12-25

### Changed
- Live (`afnon-live.apk`) stays on while you use Afnon. Its sound goes on in Settings, All apps and Today & Qibla, and its picture is
  back with Home; it used to stop whenever Home was left. Another app, the TV's own settings and standby still stop it.
- Live (`afnon-live.apk`): Back no longer stops it, its Stop button does. Down from its buttons folds the picture away and shows the
  apps, with the sound still on; the Live pill, which then names the mosque that is heard, or Back opens it again.
- Live (`afnon-live.apk`): after the adhan it connects again, as the radio does (Settings → Radio → After the adhan). The call to prayer
  used to end it.
- Live (`afnon-live.apk`) starts with the mosque watched last. It always started with Makkah.
- Live (`afnon-live.apk`): more room under the picture (24 px, was 14) and between the buttons (32, was 16), clear of the key hints.
- Settings → Display → Colours is a live view, as the text size is: each colour is on the whole screen, with Home in
  miniature beside the list, as soon as the remote reaches it. OK keeps it, Back returns to the saved one. Before, a list
  covered the screen, and each colour had to be saved and looked at on Home. While night mode is on it says that night mode
  has colours of its own.
- Home's arch: on a Friday Al-Kahf and the days to Ramadan show together, and in Ramadan Al-Kahf and the suhoor. One used to
  hide the other.
- Radio stations are quicker to try. Station opens on the list that has the current one, with the other list beside it (◀▶).
  While the radio plays, OK plays a station and the list stays open for the next one; OK on the one that plays, or Back, closes
  it. Each try took three steps and closed the list.
- ◀▶ move a list longer than eight rows by eight: the surahs, the adhan voices, the methods, the cities.
- Settings: Open Afnon when the TV turns on is in Device settings. It was the tenth row of Display & language, and at the
  largest text the labels there touched the edges of their rows.

### Fixed
- The call to prayer: as its screen comes up, OK and Back do nothing for two and a half seconds, and no button is lit. They were
  meant for the app that was on, and an OK pressed there just then stopped the adhan as it began. Then Stop is lit, as before.
- The reminder before a prayer on Home: as it comes up, OK and Back do nothing for two and a half seconds, as on the call to
  prayer. An OK pressed just then, meant for an app, closed it unread.
- The adhan voices: the list opens in silence, and a voice plays when the remote moves to it. It used to play the current adhan
  aloud as it opened, at any hour. The hints say that moving plays them.
- Today & Qibla: OK on a prayer opens its adhan's two choices, on the one it has now, so an extra OK never turns an adhan off.
  One OK used to, without a word, and the screen opens on the next prayer: a double press on Home's button cost its adhan.
  Sunrise, which has no adhan, no longer shows a bell to switch.
- Live (`afnon-live.apk`): the screensaver no longer starts over the picture after the TV's idle time and ends it. With the picture
  folded away it may, and it names the mosque that is heard, as it does the radio's station.
- Live (`afnon-live.apk`): when the stream dropped or couldn't play, its message ran into the buttons, and in full screen there was
  only a black picture. The words have the room now, and full screen says it is connecting again.
- Live (`afnon-live.apk`): a prayer's reminder over a full-screen video gives the full screen back when it closes. With the quality bar
  open, the video came back over the card and hid it.
- Live (`afnon-live.apk`): at 1080p, where the TV draws video over everything, the picture steps aside while a card is open over it.
- A fasting reminder opened from Home's chip closes as soon as the remote moves on, as well as with OK, Back and Home, and
  the card says how to close it. It stayed over Home while the remote moved under it, and the next OK only closed it.
- A focused row or tile is drawn over its neighbours. The next one covered the lower edge of its ring.
- Arabic: the titles of lists keep the marks above their letters, which the card cut off («القرّاء» had no shadda, «الأذان» no
  hamza), and the two arrows in the key hints point outward.
- Live (`afnon-live.apk`) speaks Indonesian when Afnon does. Its words were in English.
- On a 720p TV: with six favourites "Prime Video" and "Downloader" are whole, and at the normal text size so are the dots of a
  final ي in Settings. Both missed by a pixel or two.
- Indonesian at the largest text: the Asr time under Settings' sections is whole (its label took two lines and pushed it out), and
  so is the name under Home's night button.
- The Home key closes what was opened over Home: the radio's card and its station list, the inputs and an update's card.
- After a reminder's or an update's card closes, the remote is back on the tile it was on, not on the arch.
- The adhan while Afnon's screensaver shows: once the TV's idle time was over, closing the screensaver could put the TV to
  sleep instead of opening the call. Afnon now wakes the TV first. Found and fixed by aazad01, in a PR to egyjs.

## [0.10.0.1] - 2026-12-23

Only in this fork's TCL build (`tcl-features`, and `tcl-live` with the live player); everything else is in 0.10 or
egyjs's main after it (last part).
The fasting reminders and what came with them were in 0.9.0.1.

### Faster and lighter (measured on the TCL C06; nothing looks or works differently)
- Releases are no longer debuggable, so Android compiles Afnon instead of interpreting it, and R8 drops unused code. Home
  opens from nothing in 0.6 s instead of 2.0 s. Same signing key: TVs update as before.
- Home draws its countdown only when it changes, once a minute, not every second. The same for All apps' and the
  prayer day's times.
- Home fills itself in once as it opens, not twice; Hijri dates are remembered; the language's names load on a spare core.
- The spoken lines are packed as FLAC in releases, the same samples in 58% of the room (`tools/pack-sounds.py`), and the
  adhan recordings lose their tags and cover picture.
- Setup compiles Afnon at once instead of waiting for Android to do it while the TV is idle.
- `SetupProvider` API 5: `prefs` (every setting, read-only), `key_filter` and `redirects`, which needed `run-as`.

### Fixed
- Screensaver: the widest times (10:00 م, 10:49 PM) stay on one line. They took two, which cut off the last line, when the
  coming fast's suhoor ends.
- Home's update card, from the first real update on the TV: a test build's title stays on one line, and the card shows only
  as many of the release's notes as fit it whole (four lines), with room between them.
- Settings → Device: after a check finds a version, the hint says what OK does next («تحديث إلى …»), not «تحقّق».
- «أوشك وقت صلاة … على الانتهاء» for Dhuhr, Asr, Maghrib and Isha is heard: such a prayer ends as the next begins, so the
  next one's spoken reminder came in the same check and cut it off. Now the reminder follows it. (Fajr, which ends at
  sunrise, was heard.)

### Fixed (design review of every screen, state, language and colour scheme)
- Settings → Calculation method names only the prayers a method changes: most add a minute to Dhuhr alone, but the line
  said Dhuhr, Asr and Maghrib. The times themselves were right.
- Afnon updates' help says it checks once a day; it said it contacts GitHub only on OK.
- Ramadan: by day the arch says tomorrow's suhoor (none on the last day), Friday keeps Al-Kahf until Maghrib, and the
  evening before Ramadan no longer calls that Maghrib an iftar.
- After Maghrib the fast's chip and screensaver line drop the weekday that the date beside them already shows.
- With the room direction set, the Qibla's number is how far to turn from the TV, as its needle and words.
- Time left without seconds rounds up everywhere, as on Home.
- Night mode: the focused row in Inputs is readable, switches no longer outshine the focused row, the current window on
  the day screens has an edge, and the screensaver's small text is a little brighter.
- An "off" switch has an outline. Arabic hints put OK first, and ° and + stay on their own side of the number.
- Lists longer than eight rows show the position, and their hints sit above the dimmed background.
- The live panel's buttons are full height; the radio card dims Home behind it; menu rings no longer touch.
- Text cut or touching: the countdown's last digit, marks above Arabic letters, long names, help lines, banner titles.

### Added
- Settings → Reminders → Fasting reminders, for the White Days (13, 14, 15), 1 to 8 Dhul-Hijjah, Arafah, Tasu'a,
  Ashura, the start of Six of Shawwal, and Mondays and Thursdays (off by default). Never for Eid, the Days of Tashriq,
  Ramadan or the day of doubt (`Fasts`), so in Dhul-Hijjah the White Days are the 14th and 15th. It uses the Hijri date
  with its adjustment. A banner comes 10 minutes after each of the five prayers before the fast's suhoor: Fajr, Dhuhr
  and Asr of the day before, then Maghrib and Isha of its evening, when the Hijri day is already the fast's; so the
  second White Day's start after Fajr of the first. Mondays and Thursdays: one quiet banner, after Maghrib. The banner
  says which day (first, second or last White Day; the day of Dhul-Hijjah), and its last row the fast's weekday and
  Hijri date with suhoor's end. A fast on a Monday or Thursday adds «يوافق يوم الاثنين، فاجمع فيه بين النيتين» and Ibn
  Baz's «وافق خيرًا على خير» (Fatawa Nur ala al-Darb 16/434-435, checked in Shamela), whatever the Monday and Thursday
  switch says. `--es test fast:N[:en][:both][:pinned]` shows a banner; `--es test fast-at:<epoch ms>` runs the real
  check as of that moment.
- Home: a chip under the header's end for the coming fast («غدًا الاثنين: ثاني الأيام البيض»), from its first reminder
  until its Fajr, in place of the gold note after the date. A gold dot until it is opened; OK shows the fast's banner
  again, until Back (2 minutes at most). The screensaver's line says which day too.
- Afnon updates from this fork's releases (`Updates.REPO`), never egyjs's: once a day, with the screen on, Afnon reads
  the latest release from GitHub's API; a newer one gets one banner and a chip on Home («تحديث 0.9.0.2», gold dot until
  opened). Its card shows the release's notes with Update now and Later (Later hides it until a newer one). Nothing
  installs without OK. Settings → Device → Afnon updates is back, and OK on the Device section enters its rows. Each
  build downloads its own file: `afnon.apk` (`tcl-features`) or `afnon-live.apk` (`tcl-live`). Setup step "Afnon can
  install its updates" is back.
- Settings → Display → Open Afnon when the TV turns on (on by default): the TCL goes back to the last app when it
  leaves standby; Home now comes to the front 2.5 s later instead, as cleanyourtv's Open on wake add-on does. Run by
  the remote buttons service (`HomeOnWake`, a SCREEN_ON receiver and its Home action); never over the call to
  prayer, not twice within 5 s, nothing if the screen went off again.
- Home's Wi-Fi pill shows the network's name with Location off. Android gives apps the name only with Location on
  for the whole TV; setup now reads it in the shell (`cmd wifi status`) and hands it to Afnon (SetupProvider setting
  `wifi_name`, API 2), which keeps it with the network's gateway and DNS servers (new `ACCESS_NETWORK_STATE`) and
  shows it on that network only. A step in `tools/setup-steps.txt`.
- «أوشك وقت صلاة … على الانتهاء»: a spoken warning that the current prayer's time is ending, as long before its end as
  the reminder comes before a prayer (15 minutes by default), with the spoken reminder on. Fajr ends at sunrise;
  Dhuhr, Asr and Maghrib at the next prayer; Isha at Fajr. Clips `announce/end_<prayer>` (on the TCL, recorded by
  Lutfi Khamis); test with `--es test say --ei prayer N --ez end true`.
- Settings → Reminders → Turn the TV on for the adhan: the prayers picked in its list (Fajr, Dhuhr/Jumu'ah, Asr,
  Maghrib, Isha; none, so off, by default) wake the TV from standby for their call. One alarm is armed at a time,
  for the next picked prayer (`setAlarmClock`), and armed again after it rings, on boot, and when the picks, the
  adhan, a bell, the city, the method or the Asr school change; with nothing picked nothing is armed. The call
  opens as usual and only once, and the adhan switch and each prayer's bell still decide. If Afnon turned the TV
  on, closing the call screen (by itself, Back or Dismiss) asks Android for standby again through the remote
  buttons service; leaving it for another app keeps the TV on. Needs the exact-alarm permission
  (`SCHEDULE_EXACT_ALARM`, granted at install on Android 12; `USE_EXACT_ALARM` from 13). `--es test wake --ei
  seconds 120` picks the coming prayer and rings its alarm that many seconds later; `--es test standby` tries
  the way back.

### Changed
- Live (`afnon-live.apk`), reconnecting: an error, the stream ending, no picture within 20 s of connecting, or buffering
  for 15 s while playing now connects again from a fresh address after 2, 5 and 10 s («انقطع البث، جارٍ إعادة
  الاتصال…»), instead of stopping at the first problem; only after the third does it say «تعذّر تشغيل البث», and OK on
  the panel then tries again (before, it did nothing). The quality bar waits 10 s for a key (was 5 s, then full screen
  came back by itself); full screen's hint is at the top, clear of the channels' captions; Down from «مباشر» goes
  straight to the panel; closing the panel no longer brings back Home's empty tiles.
- Live (`afnon-live.apk`): under the small panel, as on LG, Full screen, the other mosque and a round Stop. The live
  card is gone: the header's «مباشر» plays Makkah when nothing is on, and otherwise goes down to those buttons;
  OK on the panel fills the screen.
- Home, from a design review (DESIGN.md, "The Lit Mihrab"): tiles only for real apps (an empty favourite slot is not
  drawn, More shows only its apps and All apps comes right after them, so focus never stops on an empty box); the arch's
  countdown is h:mm, rounded up, until the last 15 minutes, then m:ss (Prayer day keeps its seconds); when the next
  prayer's adhan is off, the line under it says «الأذان متوقف» instead of «الأذان 4:53»; the Inputs icon is a screen with
  an arrow coming in from the side and the Night icon an outlined crescent with its star; night Mist is #847E73 (4.9:1
  on the night ground, was 3.4:1).
- The screensaver is drawn a fifth larger (the whole group scaled, so the arch and its drift keep their shape).

### Fixed
- Open Afnon when the TV turns on no longer sends the TV Home while the screensaver shows. On a TV that reports the
  screen on as its screensaver starts, Home ended it and it came back at the next idle timeout, over and over.
- Live's quality bar can be seen at 1080p. At that quality the TCL puts the video on a hardware plane above the app's
  drawing, so the bar over full screen opened but stayed hidden, and 1080p could not be changed back. The bar now
  sits under the panel: asked for in full screen, the video steps back to the panel while it is open and fills the
  screen again when it closes.
- A list left open (a calculation method, a station…) closes when its screen goes behind Home or another app.
  Coming back later used to show the old list, where the next OK would pick from it.
- Settings → Reminders → Spoken reminder says it plays «حان الآن موعد صلاة …», as it does in this build.
- Lists (method, station, adhan voice, city…) show one highlighted row: the focused one. The current choice had a filled
  row of its own as well, so two rows looked selected; it is now gold words and a check at the end. MWL's help says
  «+1 دقيقة», not «+1 دقائق».
- The spoken reminder before a prayer says «حان الآن موعد صلاة …» (the recorded `now_` line): there is no recording of
  «اقترب…», so it had been silent. On Friday every spoken line falls back to Dhuhr's recording while there is no
  Jumu'ah one (they had all been silent on Fridays). Changing the reminder minutes brings back a reminder or «أوشك»
  that isn't due with the new minutes (10 → 5 at 8 minutes left: once more at 5); before, it never came again.
  `--es test say` takes `--ez friday true`.
- The spoken lines can be .wav recordings too (a person's own voice instead of the recorded TTS): Announce tries
  `announce/<name>.mp3`, then `.wav`, and the build keeps .wav assets uncompressed so they open. They had been
  silent on the TCL: its build carried old .wav TTS clips while Announce only looked for .mp3. Test hook:
  `--es test say --ei prayer 0..5 [--ez before true]`.
- Live's quality bar (and the full-screen hint) closed as soon as it opened when the TV's animations are off
  (animator duration scale 0): its 5 s wait was the fade's start delay, which that skips. The wait is a post now.
- Every screen reviewed in the seven colour schemes and night mode, in Arabic and English at the largest text size:
  - Settings no longer cuts the dots of a final «ي» («الوضع الليلي»), nor the end of a help line without a mark.
  - Ramadan on Home: the SUHOOR tag, the long date and «Suhoor ends» above the arch's button keep their places. Prayer
    times fit their cells with AM/PM.
  - App names sit under their icons in either script, and a long one shrinks before it is cut.
  - The Radio card's «إطفاء الشاشة» fits its button; the focused button of a plaster card has a ring you can see; the
    call's and Today's buttons no longer touch when focused.
  - Night mode: small gold text and the reminder card's words are a little lighter (at least 4.5:1, were 2.9 to 3.8);
    emerald's secondary text too, on raised cards.
  - With the Quran's verses as screensaver, a coming fast shows under the time, as it does under the next prayer.
- From a code review:
  - The screen-size setup no longer crashes Afnon the first time it opens after an install or update.
  - While the TV's clock is not set, the TV no longer wakes for an adhan, the screensaver says so instead of showing
    prayer times, and Home's message stays after the screen is rebuilt.
  - Day in detail: on short summer nights (Zurich in June), when Isha comes after the middle of the night, it shows
    only its necessity time, and the day band's evening labels keep apart.
  - The phone installer installs the other build (with or without live) over the same version.
  - Changing the update channel during a check drops that check's answer.
  - The Hijri date is always worked out in the TV's own time zone.
- `SetupProvider.API` 4: this fork's 2 (`wifi_name`) and 3 (`update_channel`) together with egyjs's 2 (six favourites,
  `locale=id`).

From egyjs's main, after 0.10: what is under 0.11 above, before its last fixes.

## [0.10] - 2026-12-11

### Added
- All apps: hold OK on an app you installed and choose **Uninstall**; Android asks to confirm. System apps
  are not offered (for an updated one it removes the updates), nor is Afnon itself.

## [0.9] - 2026-11-15

In this fork, Afnon updates reads this fork's releases instead (see 0.10.0.1 above; since 0.9.0.1).

### Added
- Settings → Device → **Afnon updates**: OK checks GitHub for the latest release, and OK again downloads and
  installs it, with the progress on the row. Android 12+ installs it without a dialog; Android 10/11 show
  Android's confirm. Afnon contacts GitHub only when that row is pressed, never on its own (README, Privacy).
- Setup step "Afnon can install its updates" (`appops set tv.afnon.home REQUEST_INSTALL_PACKAGES allow`), in
  `tools/setup-steps.txt` and the phone installer's fallback. Until it has run, the row says to run setup again.
- `docs/tested-tvs.md`: the TVs Afnon has run on (TCL, Super General, Xiaomi, a Toptech/HiSilicon set from #35,
  and the ones a fork reported), and what works on each. README's Xiaomi note on the Input button is brought up to date.

### Changed
- Settings → Device: OK on the section now goes into its rows (TV settings, Afnon updates) instead of opening the
  TV's settings at once.

### Fixed
- No blue screen before Settings, Prayer day and All apps. Android showed a starting window in Theme.Afnon's ground
  (day lapis, also in night mode) while the screen drew: on the TCL 55P7K a `Splash Screen tv.afnon.home` layer
  appears each time Settings opens. Theme.Afnon sets `windowDisablePreview` and Afnon's own screens open and close
  with no transition, so the screen in front stays until the next one has drawn.

## [0.8.2] - 2026-11-03

### Fixed
- Inputs panel (Home's Inputs button, and the remote's Input button on the Xiaomi MiTV): it listed only HDMI and
  AV, so someone looking for the channels picked AV, and Live TV, which reopens on the last input, then showed
  "No signal" with no way back from the panel. It now starts with **TV channels**, the built-in receiver (opened
  on its channel list), and leaves AV out. HDMI ports with a device plugged in come first.

## [0.8.1] - 2026-11-03

### Changed
- Arabic with Western digits: the big numbers are in Marcellus, English's display font, instead of Amiri. That
  is Home's clock, the arch countdown (Home and Prayer day), the call screen's time, the screensaver clock,
  Prayer day's prayer times and the Qibla degrees. Their ص/م and every Arabic word stay in Amiri. With Eastern
  digits, which Marcellus doesn't have, they stay in Amiri, and so they do before Android 9 (the mixed fonts
  need its `TypefaceSpan`).
- The arch countdown holds still. Marcellus's digits differ in width (a 0 is nearly three 1s) and it has no
  tabular figures, so the centred countdown slid sideways every second, in English too. It now starts at a
  fixed point, centred for average seconds and set again only when the minutes change, so a digit that isn't
  changing never moves. The view also no longer asks for a new layout every second.

### Fixed
- The arch countdown stays on one line: a wide count (10:00:00 in Marcellus) was wider than the arch and wrapped.
  It gets a little smaller until it fits, measured as if every digit were a 0 (the widest), so its size changes
  only with the count's shape (h:mm:ss to hh:mm:ss), never from one second to the next.
- Xiaomi MiTV: the remote's Input button did nothing. It sends Source (178), and the firmware opens the stock
  launcher's inputs panel, which setup disables. Where the TV has no inputs screen of its own, Source and TV now
  open Afnon's Inputs panel (Home's), as the Inputs button on Home does. TCL and CVTE are unchanged.

## [0.8] - 2026-10-31

### Added
- Night mode: a dimmer, warmer palette for watching at night on every screen (Home, Prayer day, Settings, All
  apps, the call, the reminder banner, the screensaver and screen-off), from the LG version's night colours.
  Near-black and a little warm; text, gold and lines at about half brightness; the reminder card and the current
  prayer dark instead of plaster; focus a dim amber fill with light text and a clear ring. A round button beside
  Home's Settings gear switches it at once (a full moon with a star while off, a sun while on; focus stays on
  it), and so does Settings → Display → Night mode. Off by default.
  - The colours are tokens: `afnon-mihrab/tokens.night.json` overrides `tokens.json` by the same paths, and
    `npm run tokens` generates both palettes into `Tokens.java` (colour fields that `Tokens.use(night)` switches)
    and `colors.xml` (`night_*`). Nothing is overlaid, filtered or layered; screens are built in the palette.
  - New tokens `color.current.*` (the current prayer, a chosen segment) and `color.card.*` (the reminder card),
    and the focused-text colour is now `focus.text` everywhere. By day every colour is unchanged.
- Night mode dims other apps' icons too, on Home's favourites and in All apps: a little warm and about 60% as
  bright, so a red YouTube logo doesn't glare. Each icon takes one colour filter that multiplies it by the new
  token `color.app-icon-tint` (no extra view or layer); by day there is no filter.
- Home's radio card has a Station button («المحطة», with the radio-waves icon) between Play and Screen off, as in
  the LG version. It opens the same list as Settings → Radio → Station, over Home: the Quran radio stations or
  the reciters, then one of them. Playing radio moves to the pick at once and the card shows it; Back steps back
  through the list, and focus returns to Station. ◀▶ move along the three buttons (mirrored in Arabic).
- Two Quran radio stations from the Saudi Broadcasting Authority, its own audio streams as Saudi Radio+ plays
  them (`live.kwikmotion.com`, HLS, AAC): إذاعة القرآن الكريم · السعودية and إذاعة نداء الإسلام, with the
  Quran radios in both Station lists (Settings and the radio card).
- Settings → What's new («ما الجديد», the last section): the latest releases, newest first, each a few short
  lines in Arabic (or English) under its version, read-only and built only while it is open. OK or toward the
  end goes into it, ▲▼ scroll it, Back or toward the start returns to the sections. It goes back to 0.5; the
  lines are `Text.news()`, and each release adds its own on top.
- Settings → Adjust the times («تعديل المواقيت», its own section), as in meypod/al-azan and the LG launcher:
  Fajr, Sunrise, Dhuhr, Asr, Maghrib and Isha each a stepper of minutes («+2», «0», «-3»), up to 30 earlier or
  later, with today's adjusted time under the name. Home, Prayer day, the reminders and the adhan all
  use the adjusted times.
- Two more adhan voices: «المسجد النبوي» and «راغب مصطفى غلوش», the recordings meypod/al-azan uses
  (`tools/fetch-adhans.sh` downloads them from meypod/audio_files).
- Inputs on Home (#20): a round button between Wi-Fi and the night button, for remotes without a Source button. It opens
  what Source opens, the TV's own inputs screen (TCL's input bar on the 55P7K). Where the firmware has none, it
  opens Afnon's Inputs panel (design/Inputs.dc.html): the TV's passthrough sources from the TV Input Framework,
  HDMI first, and OK switches to one through the TV's own player. Whether something is plugged in shows only
  where the TV reports it. A TV with neither gets no button. `--es test inputs` presses the button and
  `--es test inputs-panel` opens Afnon's panel.
- Oman's Holy Quran Radio (إذاعة القرآن الكريم، سلطنة عُمان, ayn.om/live/164) in Settings → Radio: its public HLS
  stream on the Mangomolo CDN, which plays without a token. It adds the host `partwota.cdn.mgmlcdn.com` to the
  README's Privacy list.
- Canada: Montreal, Calgary, Ottawa, Edmonton, Winnipeg, Mississauga, Vancouver and Halifax (#25), on ISNA like
  Toronto. Denmark: Copenhagen (#23), on MWL. Now 245 cities in 45 countries.
- Morocco: calculation method «وزارة الأوقاف والشؤون الإسلامية، المملكة المغربية» (Ministry of Habous) and 44 cities,
  capital first then by size (Rabat, Casablanca, Fes, Tangier, Marrakech … Ifrane, Zagora). The
  ministry publishes times, not its method, so the rules were recovered from its tables (habous.gov.ma, October 2026
  for 44 cities, and Tetouan's whole 2019 year from the Internet Archive): Fajr 19° with seconds dropped, Isha 17°,
  Dhuhr transit + 5 min, Asr with the sun's declination at Asr itself, sunrise and Maghrib at each city's own
  horizon (lower in the Atlas than on the coast), the rest rounded. `Habous.java` computes them on adhan-java's
  solar positions, since its parameters can't round, take seconds or set a horizon. Against the October 2026 table
  98.8% of the 8184 times are on the minute and the rest a minute off; Tetouan's 2019 year, not fitted to, is 90.8%
  on the minute and within one throughout. Each city sits at the point the table matches, within 7 km of its centre.
  Morocco keeps legal time on GMT since 20 September 2026 (decree 2.26.530): TVs whose time-zone data predates it
  show Africa/Casablanca an hour ahead, so set such a TV to a GMT+0 zone until its firmware updates.

### Changed
- Web preview (`site/`): night mode (Home's button and Settings → Display), the radio card's Station button, Settings →
  Adjust the times and What's new, and the prayer rules above (adjusted times, the Hijri day from Maghrib,
  Jumu'ah until Maghrib, Umm al-Qura's Ramadan Isha, above 48°).
- The Hijri date turns at Maghrib, as the Islamic day does: from Maghrib to midnight it shows the next day's date,
  and its weekday with it (Friday evening reads السبت). The weekday moved from the Gregorian line to the Hijri one
  (Home, Prayer day, the screensaver). Ramadan follows the Hijri day, so its first night shows the suhoor and the
  night of Eid doesn't; «سورة الكهف اليوم» shows from Thursday's Maghrib to Friday's. Jumu'ah replaces Dhuhr on
  Friday until its Maghrib, then the strip says الظهر again.
- Umm al-Qura (the Saudi cities): Isha is 2 hours after Maghrib in Ramadan instead of 1½, from the first night of
  Ramadan to the last (moved by the Hijri offset with the date shown), as Saudi Arabia's calendar and
  meypod/al-azan have it. Settings shows it under the method.
- Cities beyond 48°, north or south (London, Paris, Berlin, Amsterdam, Copenhagen, Edmonton…): Fajr is no earlier
  than a seventh of the night before sunrise and Isha no later than a seventh after Maghrib, as al-azan has it.
  On summer nights, when the sun never reaches their angles, both were near 1 a.m.; the limit also moves them by
  some minutes from about spring to autumn.

### Fixed
- Afnon remote buttons (and the call to prayer) now also come back after a force-stop when Android marked the
  service crashed: it stays listed as on but is never started again until it leaves the list. `ensureOn` takes it
  out and puts it back a second later when it is listed but nothing runs, and looks again 3 s after listing a
  missing one. On the TCL 55P7K, a force-stop and one press of Home left it off two times in three; now none.
- Lists over the screen (Settings' lists and the radio card's Station) no longer cut off the last item: its focus
  ring and the bottom of its tile were clipped, plainly with only two groups. The list is now as tall as its
  whole tiles, rings included, and moves a whole item at a time when it scrolls.
- Home's More row no longer repeats the favourites. It left out only the saved favourites, so when one of them
  wasn't installed and another app filled its slot, that app showed in both rows. It now leaves out what the
  favourites row shows.
- TCL's remote pairing service (`com.tcl.tcl_bt_rcu_service`, "TCL_BT_RCU_Service") is no longer listed as an app:
  its launcher entry is only a test screen.
- TCL: the remote's Source button opened the input bar and closed it again at once, so nothing seemed to happen.
  TCL's window manager opens that bar (com.tcl.suspension) on Source itself, and a second start from Afnon's
  remapping toggled it shut; Source and TV are left to the firmware there now.

## [0.7] - 2026-10-28

### Added
- Calculation method «وزارة الأوقاف والشؤون الدينية، سلطنة عُمان» (Oman Ministry of Awqaf): Fajr and Isha at 18°, Asr
  by the standard shadow, +5 minutes on Dhuhr, Asr and Maghrib. The ministry publishes no parameters, so they were
  fitted to its own timetable (mara.gov.om/arabic/calendar_page1.asp): across 15 Omani cities and 2026 every prayer
  is within 1 minute of it (2 in one case), offline as before.
- Eleven Omani cities (Barka, Rustaq, Sur, Ibri, Al Buraimi, Khasab, Duqm, Bahla, Ibra, Samail, Adam); all Omani
  cities start on the Awqaf method. Muscat is placed at the point the ministry's Muscat timetable matches (58.28°E).
- Albany, NY in the location list (ISNA method), now 137 cities. New York's times are up to 15 minutes off in
  Albany, NY over the year (Maghrib and Isha early in summer).
- Indonesia: 44 more cities, 48 in all, largest first: the province capitals (for South and North Kalimantan and
  North Maluku, their largest city: Banjarmasin, Tarakan, Ternate) and the other big cities, Bekasi, Depok and
  Tangerang among them. Now 181 cities.

### Fixed
- The call to prayer no longer stays off after Afnon is force-stopped. Android drops a force-stopped app's
  accessibility service from the enabled list, and TV cleaners force-stop apps (Xiaomi's TV Manager), so the
  remote buttons service and the adhan were found off on a Xiaomi MiTV-MOOQ0 and on the TCL 55P7K. Home now turns
  it back on (with setup's WRITE_SECURE_SETTINGS grant), unless it was turned off in Settings.
- The app list no longer shows a TV's built-in phone-only entries: on a Xiaomi MiTV-MOOQ0, Clock, MediaTek's
  Netflix watcher ("com.mediatek.tv.serv…") and a vendor disclaimer screen were on Home's More row. A preinstalled,
  never-updated system app with no TV entry is left out unless Afnon names it or it is a favourite; sideloaded
  phone apps still show. Nothing changes on the TCL, where every app has a TV entry.

### Changed
- Calculation methods are `Method` objects (`Method.java`) instead of adhan-java's enum, so Afnon can define its own;
  the saved ids are unchanged. The web preview mirrors the new method.

## [0.6.1] - 2026-10-25

### Fixed
- Home no longer crashes on start on a TV with fewer than four apps besides Afnon (found on a stock Android TV
  9 emulator); the missing favourites show as empty tiles.
- The installer (and `tools/install.sh`) can make Afnon Home on stock Android TV and Google TV. There
  `set-home-activity` says "Success" but Home keeps opening the stock launcher, whose filter outranks any app,
  so the step showed "Afnon is not set". The home step now turns the stock launcher off (plus Google's setup app
  on Google TV) behind a safety switch on the TV that turns it back on after 5 minutes unless Afnon came up and
  stayed up, puts it back at once if Afnon didn't, and notes it for the cleanup's undo. Installers already out
  get this from the release's `tools/setup-steps.txt`.
- When a required setup step fails, the installer stays on the step list with Try again and Continue, instead of
  moving on to the city after a second and showing the red step only at the very end.

## [0.6] - 2026-10-25

### Added
- Afnon Installer (`installer/`): an Android phone app that installs Afnon on a TV with no computer. It guides
  the user through Developer options, finds the TV on the Wi-Fi (mDNS for classic network debugging, Wireless
  debugging's random port and the pairing port, plus a sweep for port 5555, or an address typed by hand with a
  port scan), connects with "Allow debugging?" or a pairing code, downloads the latest release and runs the
  same setup as `tools/install.sh`. Arabic (for Arabic phones) and English. Built by `.github/workflows/installer.yml`.
  After the install it sets Afnon up: the city, language, adhan and spoken reminder; the four favourites; and a
  cleanup that turns off ads, tracking and preloaded apps, with an undo. TV menu names on the screens that send
  the user into the TV are shown in Arabic and English, since the TV's language isn't known yet.
- `SetupProvider`: what the phone installer reads and sets over ADB (cities, regions, apps and their icons, the
  button table, the settings above), guarded by the DUMP permission so only the shell reaches it.
- Remote buttons are a setting now (pref `keys`, `KEY=package` pairs), defaulting to the old table; a new table
  applies at once, through TCL's remapping as before.
- `tools/setup-steps.txt`: the setup after `adb install`, in one file that `tools/install.sh` runs and the phone
  installer reads from the release's tag. Each step has a check (`?|` line) that both run before and after it.
- The installer tracks what can be undone after setup in three states: not set, set, and checked on the TV.
  Setup steps already in place are left alone; cleaned apps are confirmed off, and ones a firmware update turned
  back on are offered again.
- `tools/clean-catalog.tsv`, from cleanyourtv's per-TV debloat lists (MIT) by `tools/gen-clean-catalog.py`, and
  refreshed weekly by `.github/workflows/clean-catalog.yml`.

### Changed
- `tools/install.sh` and the release steps build `:app` only, now that the repo has a second module.

### Fixed
- Installer: no longer hangs on "Installing Afnon". libadb 3.1.1 loses the TV's close of a stream that still
  has data queued, so a quick command (the first one, `getprop`) waited for ever; the installer now notices
  the close itself.
- Installer: Continue on prayer times took about 10 s with nothing on screen. Its settings now go to the TV in
  one ADB shell instead of one each, and the button says it is saving and takes no second tap.
- Home rebuilds when the language, city or another setting changed while it was away and the Home key brings it
  back. It used to reload the words but keep the old layout: half English, half Arabic, after the phone
  installer or Afnon Settings changed the language.

## [0.5] - 2026-10-22

### Added
- Settings → Reminders → Close the call screen: when the adhan ends, or 1, 5 or 10 minutes after it appears (10,
  as before, by default). Then it's back to what was playing. With no adhan playing (turned off, or stopped with
  the button), "when the adhan ends" closes it after a minute. The call screen's hint says which.
- Spoken reminder: «اقترب موعد صلاة …» with the reminder card or banner (Settings → Reminders, on by default).
- Announce the time: «حان الآن موعد صلاة …» when a prayer's time begins with its adhan off, either for all prayers
  or by that prayer's bell (on by default). Friday says الجمعة. Both lower whatever is playing for a moment
  instead of pausing it, and each is said once per prayer, also across a restart of the remote buttons service.
  The 12 clips are not in the repo: `tools/fetch-announce.sh` (run by `install.sh` the first time) records
  them with a Microsoft neural Arabic voice through edge-tts into `app/src/main/assets/announce/`; without them
  both stay silent. Release APKs include them. `--es test announce` tries it; `--es test banner` and
  `--es test reminder` now say the reminder too.

### Changed
- The reminder can come 5, 10, 15, 20 or 30 minutes before each prayer (or not at all). Settings → Reminders →
  Remind me before prayer is now a list, like the adhan voices; 15 is still the default.
- The Hijri date comes first: on Home it is the line under the clock (with the city) and the Gregorian date is
  the smaller line below it; on Prayer day the date line starts with it.
- The verse reference under the arch («النساء 103») follows the digits setting like every other number; it was
  always Eastern Arabic (١٠٣), even with Western digits chosen. It is the only surah:ayah reference on screen:
  Friday, Ramadan, the call screen and the screensaver show none.

## [0.4] - 2026-10-22

### Added
- 59 more cities, now 136 in 43 countries: India, Pakistan, Bangladesh, Sri Lanka, Maldives, Indonesia, Malaysia,
  Singapore, Brunei, Thailand, Japan, South Korea, Turkey, the United Kingdom, France, Germany, the Netherlands,
  Belgium, Austria, Switzerland, Italy, Spain, Bosnia and Herzegovina, Canada, Kenya, Nigeria, South Africa,
  Australia and New Zealand, plus Houston and Los Angeles. Each starts on its mosques' calculation method. Thanks,
  @mohammed-althaf-h (#4).

### Changed
- Location is picked by region first (Arab world, Asia, Europe, Americas, Africa, Oceania), then country (A to Z),
  then city, so no list is longer than 16.
- Picking a city also sets its usual Asr school: Hanafi for Pakistan, Bangladesh and most Indian cities (Kerala and
  Chennai stay Shafi'i). The Asr row can still change it.

### Fixed
- In Settings, list chooser items no longer draw over the chooser's title when scrolled (#8, thanks
  @mohammed-althaf-h in #9).

## [0.3.1] - 2026-10-22

### Changed
- Settings keys are the same on every row: the arrows only move (toward the start side goes back to the
  sections), and OK is the only key that changes anything. OK on a choice or the Hijri offset starts editing it
  (a ring shows round the control): ◀▶ move the choice, OK saves, Back cancels. OK flips a switch and opens a
  list as before. Every save shows "✓ Saved" at the end of the hint line for 2 s. Reported in #5 (thanks,
  @mohammed-althaf-h).

## [0.3] - 2026-10-22

### Added
- United States in the location list, with New York, Chicago and Dallas (ISNA method).
  The Hijri date and Ramadan mode still use Umm al-Qura, so US users who follow local moon sighting set the Hijri
  offset.
- A web preview of the launcher in `site/` (Astro, deployed to GitHub Pages by `.github/workflows/site.yml`): every
  screen in Arabic and English, driven by the arrow keys like the remote, with live prayer times for the visitor's
  chosen city. It reads the app's own strings (`Text.java`), cities, methods, stations and fonts at build time, so
  it never keeps a second copy. One page per screen and mode, with titles, descriptions, `hreflang`, a sitemap and
  structured data for search engines.
- `CODE_OF_CONDUCT.md`, `SECURITY.md`, issue templates (bug, prayer times or city, TV report, idea) and a pull
  request template. `THIRD_PARTY.md` now lists every radio station and the reciter channels.

### Changed
- `afnon-mihrab/tokens.json` is the single source of the design tokens. `Tokens.java` and `colors.xml` are now
  generated from it (`npm run tokens` in `site/`, Style Dictionary), as is the site's CSS; CI fails if they drift.
  The 15 colours that were hard-coded in the app (screensaver, menus, the reminder card, Qibla rings, the banner
  track, the Settings sidebar) are tokens now. Every value is unchanged.

## [0.2.1] - 2026-10-22

### Fixed
- A prayer's reminder and the call to prayer no longer come back after you close them. Each check computed the
  prayer's time with a few different milliseconds, so it never matched the one already shown; the reminder
  returned within 15 s and the call screen during its first two minutes. What was shown is also saved, so a
  restart of the remote buttons service (low memory, TCL's background manager) doesn't show it again.

## [0.2] - 2026-10-21

### Added
- Radio stations: Settings → Radio → Station picks broadcast Quran radios (Cairo, Nablus, Shabab FM Quran, Qatar 1
  and 2, Jordan) or one of 10 reciters' 24/7 channels from mp3quran.net. Each URL is the station's own stream;
  the same single player plays them. Home's card, the screensaver and the screen-off view show the station.
  `--es station <id>` picks one from adb.
- 57 cities, for 74 in 13 countries. Coordinates and Arabic names from Wikipedia/Wikidata.
  - Palestine, the seat of every governorate: Jerusalem, Ramallah, Nablus, Hebron, Bethlehem, Jenin, Tulkarm,
    Qalqilya, Salfit, Tubas, Jericho, Gaza, Jabalia, Deir al-Balah, Khan Yunis and Rafah.
  - Lebanon (Beirut, Tripoli, Sidon, Tyre, Baalbek), Syria (Damascus, Aleppo, Homs, Hama, Latakia, Deir ez-Zor),
    Iraq (Baghdad, Basra, Mosul, Erbil, Najaf, Karbala, Kirkuk, Sulaymaniyah), Bahrain (Manama, Muharraq),
    Oman (Muscat, Salalah, Sohar, Nizwa) and Yemen (Sanaa, Aden, Taiz, Hodeidah, Mukalla).
  - More cities where there was one: Saudi Arabia (Jeddah, Dammam, Taif, Tabuk, Abha) with Umm al-Qura,
    UAE (Abu Dhabi, Sharjah, Al Ain) with the Dubai method, Jordan (Irbid, Zarqa, Aqaba).
  - The new countries use the Muslim World League method, like Amman; the method row can still change it.
- A `redirects` preference (`from=to` package pairs) that opens another app whenever one app's screen comes up,
  for remote buttons the firmware hard-wires to an app that can't be replaced (`Redirects.java`). Empty by default.
- A `key_filter` preference (`auto`, `on`, `off`) to force key filtering on or off on a TV the guess gets wrong.

### Changed
- Location picks a country first, then one of its cities, so the remote never scrolls through all 74. A country
  with a single city is picked at once.

### Fixed
- On TVs whose firmware answers the remote's buttons itself (CVTE boards, e.g. Super General), holding Volume
  works continuously and the Source button opens the TV's own source menu again. The remote buttons service no
  longer filters keys there (`FirmwareKeys.java`, detected by CVTE's `android.intent.action.HOTKEYSERVICE`).
  CVTE's firmware leaves Source to the app in front, so Home now opens the TV's source menu itself.
- `tools/install.sh` grants location, so Home shows the Wi-Fi name on a fresh install (Android 9+ hides it otherwise).
- Where the service still filters keys, a button whose target is missing (an app that isn't installed, or no
  Android TV inputs screen) now passes through to the TV instead of doing nothing.
- Settings no longer stops answering OK after you leave it with a list open (city, method, adhan) and change
  something elsewhere, such as the room direction: coming back rebuilt the screen without the list but kept it
  marked as open.
- In the settings lists (cities, methods, adhan voices), items scrolled up no longer draw over the list's title.
- Settings → Room direction stays open. Settings acts on OK's press and the picker on its release, so the same
  press closed the picker at once and saved 0°.
- Screen off while listening uses TCL's Audio Only on Android TV 11 TCL sets too (tested on a C06_2K_GB set),
  where TCL Settings hosts it in `com.tcl.settings` instead of `com.android.tv.settings`.

## [0.1.1] - 2026-10-21

### Fixed
- Holding Volume Up or Down on the remote changes the volume continuously again, instead of one step per hold.
  The remote buttons service no longer filters keys on TCL TVs, which had stopped held keys from repeating.

### Changed
- On TCL TVs, the remote's app, Settings, Input and All apps buttons are now handed to TCL's own button
  remapping (`TclKeys.java`). Other TVs keep the previous behaviour.
- `tools/install.sh` and the other tools find adb by themselves (PATH, the Android SDK in `local.properties`,
  `ANDROID_HOME`, or the default SDK folder). `ADB_BIN` still overrides.
- `tools/restore.sh` also removes the TCL button mappings.

## [0.1] - 2026-10-21

First public release.

### Added
- Home with the next prayer and a live countdown in a mihrab arch, the day's six times, favourites and more apps.
- Today's prayers with an adhan on/off bell per prayer, the Qibla dial and room direction.
- Reminders before each prayer, and the call screen with the adhan at prayer time.
- 14 adhan voices plus a separate Fajr adhan.
- Friday (Jumu'ah, Surat al-Kahf) and Ramadan (iftar and suhoor) modes.
- Quran Radio Cairo 98.2 FM with live level bars; pauses for the adhan; screen off while listening (TCL Audio Only).
- Screensaver, on-TV settings and remote button mapping.
- Arabic (RTL) first, with English.

[Unreleased]: https://github.com/alequab/afnon-android-tv-launcher/compare/v0.12.0.1...tcl-live
[0.12.0.1]: https://github.com/alequab/afnon-android-tv-launcher/compare/v0.10.0.2...v0.12.0.1
[0.12]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.11.2...v0.12
[0.11.2]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.11.1...v0.11.2
[0.11.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.11...v0.11.1
[0.11]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.10...v0.11
[0.10.0.2]: https://github.com/alequab/afnon-android-tv-launcher/compare/v0.10.0.1...v0.10.0.2
[0.10.0.1]: https://github.com/alequab/afnon-android-tv-launcher/compare/v0.9.0.1...v0.10.0.1
[0.10]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.9...v0.10
[0.9]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.8.2...v0.9
[0.8.2]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.8.1...v0.8.2
[0.8.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.8...v0.8.1
[0.8]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.7...v0.8
[0.7]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.6.1...v0.7
[0.6.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.6...v0.6.1
[0.6]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.5...v0.6
[0.5]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.4...v0.5
[0.4]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.3.1...v0.4
[0.3.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.3...v0.3.1
[0.3]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.2.1...v0.3
[0.2.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.2...v0.2.1
[0.2]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.1.1...v0.2
[0.1.1]: https://github.com/egyjs/afnon-android-tv-launcher/compare/v0.1...v0.1.1
[0.1]: https://github.com/egyjs/afnon-android-tv-launcher/releases/tag/v0.1
