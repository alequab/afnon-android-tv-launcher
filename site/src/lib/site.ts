// Every page of the preview: one per TV screen or mode, in Arabic (default, at the root) and English (/en/).
import type { Lang } from './text';

// This fork (alequab): its releases carry afnon-live.apk (with the live Makkah and Madinah player), afnon.apk
// (without it) and afnon-installer.apk (the phone installer). egyjs's own site links to his releases.
export const REPO = 'https://github.com/alequab/afnon-android-tv-launcher';
/** Where this fork's code and its README are: its default branch still shows egyjs's. */
export const SOURCE = `${REPO}/tree/tcl-live`;
export const UPSTREAM = 'https://github.com/egyjs/afnon-android-tv-launcher';
/** Afnon for LG TVs: an app for any of them, and the Home screen of a rooted one. */
export const LG_LITE = 'https://github.com/alequab/afnon-webos', LG = 'https://github.com/alequab/afnon-lg';
export const RELEASES = `${REPO}/releases`;
export const APK = `${REPO}/releases/latest/download/afnon-live.apk`;
export const APK_PLAIN = `${REPO}/releases/latest/download/afnon.apk`;
export const INSTALLER = `${REPO}/releases/latest/download/afnon-installer.apk`;

type L = Record<Lang, string>;
/** A titled part of a page's text: paragraphs and an optional list. */
/** A link under a section; 'page:<slug>' is a page of this site. The primary one is the section's button. */
export type SectionLink = { label: string; href: string; primary?: boolean };
/** A titled part of a page's text: paragraphs, a list (numbered when ordered) and links. */
export type Section = { h: string; p?: string[]; items?: string[]; ordered?: boolean; links?: SectionLink[] };
export type Page = {
  slug: string; // '' is Home
  screen: 'home' | 'prayer-day' | 'apps' | 'settings' | 'call' | 'screensaver';
  mode?: 'friday' | 'ramadan' | 'reminder' | 'call';
  nav: L;
  title: L;
  description: L;
  body: Record<Lang, string[]>;
  sections?: Record<Lang, Section[]>;
  /** Text-led pages: the page's own text comes before the TV preview. */
  textFirst?: boolean;
};

export const PAGES: Page[] = [
  {
    slug: '', screen: 'home',
    nav: { ar: 'الرئيسية', en: 'Home' },
    title: { ar: 'أفنون · شاشة رئيسية لتلفاز أندرويد حول يوم الصلاة', en: 'Afnon · An Android TV home screen built around the prayer day' },
    description: {
      ar: 'أفنون شاشة رئيسية مجانية ومفتوحة المصدر لتلفاز أندرويد، تدور حول يوم الصلاة: مواقيت دون إنترنت لـ 245 مدينة في 45 دولة، القبلة، الأذان بـ 16 صوتًا، وضعا رمضان والجمعة، و19 محطة إذاعة قرآن. بالعربية والإنجليزية والإندونيسية، والتثبيت من الهاتف بلا حاسوب.',
      en: 'Afnon is a free, open-source Android TV launcher built around the prayer day: offline prayer times for 245 cities in 45 countries, Qibla, adhan (16 voices), Ramadan and Friday modes, 19 Quran radio stations. Arabic, English and Indonesian. Install from your phone, no computer needed.',
    },
    body: {
      ar: [
        'أفنون يستبدل الشاشة الرئيسية لتلفاز أندرويد بشاشة واحدة هادئة. الصلاة القادمة وعدّها التنازلي داخل محراب، ومواقيت اليوم الستة في الأعلى، وتطبيقاتك المفضلة تحتها، والأذان يأتي إلى التلفاز وحده في وقته.',
        'المواقيت تُحسب على التلفاز نفسه دون إنترنت، لـ 245 مدينة في 45 دولة، مع اختيار طريقة الحساب ومذهب العصر وتعديل التاريخ الهجري.',
        'هذه معاينة تفاعلية للشاشة: استخدم الأسهم ومفتاح Enter كأنها أزرار جهاز التحكم، أو اضغط بالفأرة. المواقيت محسوبة لمدينتك المختارة الآن.',
      ],
      en: [
        'Afnon replaces the stock launcher on an Android TV with one quiet screen. The next prayer and a live countdown sit inside a mihrab arch, the day’s six times run across the top, your favourite apps sit below, and the call to prayer comes to the TV by itself.',
        'Times are calculated on the TV, fully offline, for 245 cities in 45 countries, with your choice of calculation method, Asr school and Hijri date offset.',
        'This is a live preview of the screen: use the arrow keys and Enter like the remote, or click. The times are calculated for your chosen city right now.',
      ],
    },
    sections: {
      ar: [{ h: 'هذا الاشتقاق', p: ['هذه نسخة alequab من أفنون على GitHub، وفيها زيادات ليست في الأصل: تذكير الصيام، وتفاصيل اليوم، والتحديث من إصداراتها.'],
        links: [{ label: 'زيادات هذا الاشتقاق', href: 'page:fork' }, { label: 'التثبيت', href: 'page:install', primary: true }] }],
      en: [{ h: 'This fork', p: ["This is alequab's copy of Afnon on GitHub, with additions the original doesn't have: fasting reminders, the day in detail, and updates from its own releases."],
        links: [{ label: "This fork's additions", href: 'page:fork' }, { label: 'Install', href: 'page:install', primary: true }] }],
    },
  },
  {
    slug: 'fork', screen: 'home', textFirst: true,
    nav: { ar: 'زيادات هذا الاشتقاق', en: "This fork's additions" },
    title: { ar: 'زيادات هذا الاشتقاق · أفنون', en: "This fork's additions · Afnon" },
    description: {
      ar: 'هذا اشتقاق من أفنون: نسخة منه في حساب alequab على GitHub، مبنية على أفنون \u20660.12\u2069 من egyjs، ومزيدة. فيه تذكير الصيام بعد كل صلاة، وتفاصيل اليوم بأحاديثها، والتحديث من إصداراته، وقناة تجريبية لنسخ الاختبار.',
      en: "This is a fork of Afnon: a copy in alequab's GitHub account, built on egyjs's 0.12 with additions. It has fasting reminders after each prayer, the day in detail with its hadiths, updates from its own releases, and a dev channel for test builds.",
    },
    body: {
      ar: ['الاشتقاق نسخة من مشروع في حساب آخر على GitHub، تُبنى عليها زيادات. وهذه الزيادات في هذا الاشتقاق وحده، وجُرّبت على تلفاز TCL. والمعاينة تحتها هي الرئيسية نفسها.',
        'تفاصيل اليوم، وحجم الخط المناسب، وقناتا التحديث: في الإصدار \u20660.10.0.1\u2069 وما بعده. وتجربة المحطات، ومعاينة الألوان، واستمرار البث المباشر: من \u20660.10.0.2\u2069.'],
      en: ['A fork is a copy of a project in another GitHub account, with additions built on it. These additions are in this fork only, tried on a TCL TV. The preview below is Home itself.',
        'The day in detail, the suggested text size and the two update channels are in 0.10.0.1 and later. Trying stations, seeing colours first and live that goes on are in 0.10.0.2 and later.'],
    },
    sections: {
      ar: [
        { h: 'تذكير الصيام', items: [
          'تذكير بعد كل صلاة من الصلوات الخمس التي تسبق سحور يوم الصيام: فجر اليوم السابق وظهره وعصره، ثم مغربه وعشاؤه.',
          'يذكر أيّ يوم هو (أول الأيام البيض وثانيها وآخرها، واليوم من ذي الحجة)، واسم يومه من الأسبوع، ووقت انتهاء السحور.',
          'لكل صيام حديثه ومصدره. والاثنين والخميس تذكير هادئ واحد بعد المغرب، ومعه حديثه.',
          'إذا وافق الصيام يوم الاثنين أو الخميس ظهر سطر بالجمع بين النيتين، مع قول ابن باز «وافق خيرًا على خير».',
          'زر تذكير الصيام بجانب التاريخ في الرئيسية، لمن فاته التذكير.',
        ] },
        { h: 'تفاصيل اليوم', items: [
          'أوقات النهي، ووقت الاختيار ووقت الضرورة للعصر والعشاء، والضحى، والثلث الآخر من الليل.',
          'ثلاثة أشكال: نصف دائرة، وصلاة بصلاة، وشريط اليوم.',
          'لكل وقت حديثه بنصّه ومصدره، بعد مطابقته حرفًا بحرف.',
        ] },
        { h: 'حجم الخط وساعة التلفاز', items: [
          'حجم الخط يناسب حجم الشاشة وبُعد مكان الجلوس، مع معاينة للرئيسية قبل الحفظ.',
          'إذا كانت ساعة التلفاز غير مضبوطة بعد انقطاع الكهرباء، توقفت المواقيت والأذان حتى تُضبط، بدل أن تظهر مواقيت خاطئة.',
        ] },
        { h: 'الإذاعة والألوان', items: [
          'قائمة محطات الإذاعة تبقى مفتوحة ما دامت الإذاعة تعمل، والقرّاء بجانبها، فتُجرَّب محطة بعد أخرى.',
          'يظهر كل لون على الشاشة كلها قبل حفظه.',
        ] },
        { h: 'البث المباشر من مكة والمدينة', items: [
          'في الملف \u2066afnon-live.apk\u2069 وحده: على الرئيسية أو بملء الشاشة.',
          'يستمر صوته في شاشات أفنون الأخرى، ويعود بعد الأذان، ويبدأ بالمسجد الذي شُوهد آخر مرة.',
        ] },
        { h: 'التحديث', items: [
          'يسأل أفنون GitHub مرة في اليوم عن إصدار أحدث من إصدارات هذا الاشتقاق وحده، ولا يثبّت إصدارات egyjs فوقه.',
          'لا يُثبَّت شيء إلا بعد «تحديث الآن» في الرئيسية، أو من الإعدادات ← الجهاز ← تحديث أفنون.',
          'قناتان: الثابتة للإصدارات المكتملة، والتجريبية لنسخ الاختبار قبل صدورها.',
        ] },
        { h: 'زيادات سابقة', items: [
          'تشغيل التلفاز للأذان في الصلوات المختارة.',
          '«أوشك وقت الصلاة على الانتهاء» بصوت لطفي خميس.',
          'المحراب والوقت في شاشة التوقف أكبر بالخُمس.',
          'اسم شبكة الواي فاي دون تشغيل خدمة الموقع.',
        ], links: [{ label: 'التثبيت', href: 'page:install', primary: true }] },
      ],
      en: [
        { h: 'Fasting reminders', items: [
          "A reminder after each of the five prayers before a fast's suhoor: Fajr, Dhuhr and Asr of the day before, then its Maghrib and Isha.",
          'Each says which day it is (first, second or last White Day, the day of Dhul-Hijjah), its weekday and when suhoor ends.',
          'Every fast has its hadith and source. Mondays and Thursdays get one quiet reminder after Maghrib, with its hadith.',
          'A fast that falls on a Monday or Thursday shows a line on joining both intentions, with Ibn Baz’s «وافق خيرًا على خير» (“good has met good”).',
          'A fasting chip beside the date on Home, for a reminder you missed.',
        ] },
        { h: 'The day in detail', items: [
          'The forbidden times, the chosen and necessity times for Asr and Isha, Duha, and the last third of the night.',
          'Three looks: a half circle, one prayer at a time, and the day band.',
          'Every window shows its hadith and source, matched word for word.',
        ] },
        { h: 'Text size and the TV’s clock', items: [
          'Text size suits the screen size and how far away you sit, with a preview of Home before saving.',
          'If the TV’s clock is wrong after a power cut, prayer times and the adhan pause until it is set, instead of showing wrong times.',
        ] },
        { h: 'The radio and colours', items: [
          'The list of radio stations stays open while the radio plays, with the reciters beside it, to try one after another.',
          'Every colour is shown on the whole screen before it is saved.',
        ] },
        { h: 'Live from Makkah and Madinah', items: [
          'In afnon-live.apk only: on Home or full screen.',
          'Its sound goes on in Afnon’s other screens, it comes back after the adhan, and it starts with the mosque watched last.',
        ] },
        { h: 'Updates', items: [
          "Once a day Afnon asks GitHub for a newer release of this fork only, so egyjs's releases never install over it.",
          'Nothing installs until Update now on Home, or Settings → Device → Afnon updates.',
          'Two channels: Stable for finished releases, Dev for test builds before they come out.',
        ] },
        { h: 'Earlier additions', items: [
          'Turning the TV on for the adhan, for the prayers picked.',
          'The spoken «أوشك» (“nearly over”) before a prayer’s time ends, in Lutfi Khamis’s voice.',
          'The screensaver’s arch and clock a fifth larger.',
          'The Wi-Fi name without turning on Location.',
        ], links: [{ label: 'Install', href: 'page:install', primary: true }] },
      ],
    },
  },
  {
    slug: 'install', screen: 'settings', textFirst: true,
    nav: { ar: 'التثبيت', en: 'Install' },
    title: { ar: 'التثبيت: من الهاتف أو بالملف، ثابتًا أو تجريبيًا · أفنون', en: 'Install: from a phone or the APK, stable or dev · Afnon' },
    description: {
      ar: 'في إصدارات هذا الاشتقاق، من \u20660.10.0.1\u2069 فما بعده، ثلاثة ملفات: \u2066afnon-installer.apk\u2069 للتثبيت من الهاتف، والملف \u2066afnon-live.apk\u2069 مع البث المباشر، والملف \u2066afnon.apk\u2069 من دونه.',
      en: "From 0.10.0.1 on, each of this fork's releases has three files: afnon-installer.apk to install from a phone, afnon-live.apk with the live player, and afnon.apk without it.",
    },
    body: {
      ar: ['المعاينة تحت الخطوات هي الإعدادات. وفي التلفاز تُغيَّر القناة من الإعدادات ← الجهاز ← قناة التحديث.'],
      en: ['The preview under the steps is Settings. On the TV, the channel is in Settings → Device → Update channel.'],
    },
    sections: {
      ar: [
        { h: 'أيّ أفنون لتلفازك', items: [
          'تلفاز أندرويد أو Google TV: هذا الاشتقاق، أو أفنون الأصلي من egyjs الذي بُني عليه.',
          'تلفاز LG عادي بنظام \u2066webOS 5\u2069 أو أحدث: أفنون LG لايت، وهو تطبيق يُفتح على التلفاز.',
          'تلفاز LG بعد الروت بنظام \u2066webOS 5\u2069 أو أحدث: أفنون LG، وهو الشاشة الرئيسية للتلفاز.',
          'يسأل مثبّت الهاتف أولًا عن نوع التلفاز، ثم يعرض الخطوات الخاصة به.',
        ], links: [{ label: 'هذا الاشتقاق', href: SOURCE }, { label: 'أفنون الأصلي من egyjs', href: UPSTREAM }, { label: 'أفنون LG لايت', href: LG_LITE }, { label: 'أفنون LG', href: LG }] },
        { h: 'التثبيت من الهاتف', p: ['أسهل طريقة، بلا حاسوب. مثبّت الهاتف بالعربية والإنجليزية والإندونيسية، ويُثبَّت على هاتف أندرويد (\u20668\u2069 أو أحدث) على شبكة الواي فاي نفسها التي عليها التلفاز، ثم تُتّبع شاشاته:'], ordered: true, items: [
          'التحضير: تشغيل خيارات المطوّر في التلفاز (الإعدادات ← تفضيلات الجهاز ← حول، ثم الضغط على «الإصدار» سبع مرات)، ثم تشغيل تصحيح USB أو التصحيح اللاسلكي من خيارات المطوّر.',
          'اختيار النسخة: هذا الاشتقاق، مع البث المباشر أو بدونه، والقناة الثابتة أو التجريبية؛ أو أفنون الأصلي من egyjs.',
          'الاتصال: يظهر التلفاز وحده، ثم الموافقة على «السماح بتصحيح USB» فيه.',
          'التثبيت والإعداد: الملف وخطوات الإعداد، ثم المدينة والمفضلة وتنظيف التطبيقات المثبتة مسبقًا.',
        ], links: [{ label: 'تنزيل مثبّت الهاتف', href: INSTALLER, primary: true }] },
        { h: 'إذا لم يظهر التلفاز', items: [
          'التأكد من أن الهاتف والتلفاز على شبكة الواي فاي نفسها.',
          'كتابة عنوان التلفاز يدويًا: يظهر في إعدادات الشبكة فيه.',
          'إذا لم تظهر رسالة «السماح بتصحيح USB»، فقد تكون خلف تطبيق آخر: الضغط على زر الرئيسية في التلفاز ثم المحاولة مرة أخرى.',
          'إذا حذّر Play Protect من تطبيق غير معروف، فذلك لأن المثبّت لا يأتي من المتجر؛ ويمكن عرض تفاصيله ثم التثبيت.',
        ] },
        { h: 'تنزيل الملف بأداة adb', p: ['لمن عنده حاسوب وأداة adb: الملف \u2066afnon-live.apk\u2069 أو \u2066afnon.apk\u2069 من آخر إصدار، ثم خطوات الإعداد في الملف التمهيدي على GitHub.'],
          links: [{ label: 'مع البث المباشر', href: APK }, { label: 'دون البث المباشر', href: APK_PLAIN }, { label: 'الملف التمهيدي', href: SOURCE + '#readme' }] },
        { h: 'القناة التجريبية', items: [
          'الثابتة: الإصدارات المكتملة وحدها، ورابط «آخر إصدار» على GitHub لا يرى نسخ الاختبار أبدًا.',
          'التجريبية: نسخ الاختبار أيضًا، مثل \u20660.12.0.2-dev.1\u2069، ويظهر رقمها في زر التحديث: «تحديث \u20660.12.0.2\u2069 تجريبي 1».',
          'تُغيَّر القناة في التلفاز من الإعدادات ← الجهاز ← قناة التحديث، أو من بطاقة «أيّ أفنون» في مثبّت الهاتف.',
          'العودة إلى الثابتة: لا يرجع أندرويد إلى رقم إصدار أقدم، فتبقى نسخة الاختبار حتى يصدر الإصدار الثابت التالي، فيعرضه أفنون عليك ليحل محلها.',
        ] },
      ],
      en: [
        { h: 'Which Afnon for your TV', items: [
          "Android TV or Google TV: this fork, or egyjs's original Afnon, which it is built on.",
          'An ordinary LG TV with webOS 5 or newer: Afnon LG Lite, an app you open on the TV.',
          "A rooted LG TV with webOS 5 or newer: Afnon LG, the TV's home screen.",
          'The phone installer asks first which TV you have, then shows its steps.',
        ], links: [{ label: 'This fork', href: SOURCE }, { label: "egyjs's original", href: UPSTREAM }, { label: 'Afnon LG Lite', href: LG_LITE }, { label: 'Afnon LG', href: LG }] },
        { h: 'From your phone', p: ['The easiest way, no computer. The phone installer is in Arabic, English and Indonesian. Install it on an Android phone (8 or later) on the same Wi-Fi as the TV, then follow its screens:'], ordered: true, items: [
          'Prepare: turn on Developer options on the TV (Settings → Device Preferences → About, then press Build seven times), then USB debugging or Wireless debugging in Developer options.',
          "Which Afnon: this fork's, with or without the live player, the Stable or Dev channel; or egyjs's original.",
          'Connect: the TV shows up by itself; accept “Allow USB debugging?” on it.',
          'Install and set up: the APK and the setup steps, then the city, favourites and a cleanup of preloaded apps.',
        ], links: [{ label: 'Download the phone installer', href: INSTALLER, primary: true }] },
        { h: 'If the TV doesn’t show up', items: [
          'Check that the phone and the TV are on the same Wi-Fi.',
          'Type the TV’s address by hand: it is in the TV’s network settings.',
          'If “Allow USB debugging?” never appears, it may be behind another app: press Home on the TV and try again.',
          'If Play Protect warns about an unknown app, that is because the installer is not from the store; open its details and install.',
        ] },
        { h: 'The APK with adb', p: ['With a computer and adb: afnon-live.apk or afnon.apk from the latest release, then the setup steps in the README on GitHub.'],
          links: [{ label: 'With live', href: APK }, { label: 'Without live', href: APK_PLAIN }, { label: 'README', href: SOURCE + '#readme' }] },
        { h: 'The dev channel', items: [
          'Stable: finished releases only. GitHub’s “latest release” link never sees a test build.',
          'Dev: test builds too, such as 0.12.0.2-dev.1; the update chip shows it as “Update 0.12.0.2 dev 1”.',
          'Change it on the TV in Settings → Device → Update channel, or on the phone installer’s Which Afnon card.',
          'Back to Stable: Android won’t go back to a lower version, so a test build stays until the next stable release, which Afnon then offers in its place.',
        ] },
      ],
    },
  },
  {
    slug: 'prayer-day', screen: 'prayer-day',
    nav: { ar: 'مواقيت اليوم والقبلة', en: 'Today & Qibla' },
    title: { ar: 'مواقيت الصلاة اليوم والقبلة على التلفاز · أفنون', en: 'Today’s prayer times and Qibla on your TV · Afnon' },
    description: {
      ar: 'كل مواقيت اليوم مع الوقت المتبقي لكل صلاة، وجرس أذان لكل صلاة، واتجاه القبلة من مدينتك ومن مكان جلوسك أمام التلفاز.',
      en: 'Every prayer time today with its countdown, an adhan bell per prayer, and the Qibla from your city and from where you sit facing the TV.',
    },
    body: {
      ar: [
        'شاشة «مواقيت اليوم» تعرض الصلوات الست مع الوقت المتبقي لكل منها، وجرسًا يشغّل الأذان أو يوقفه لكل صلاة على حدة.',
        'البوصلة تعرض اتجاه القبلة من مدينتك. وبعد ضبط اتجاه الغرفة مرة واحدة، تقول لك الشاشة أين القبلة منك: أمامك أو خلفك أو عن يمينك.',
      ],
      en: [
        'Today’s prayers shows all six times with the time left to each, and a bell that turns the adhan on or off for each prayer.',
        'The compass shows the Qibla bearing from your city. Set which way the TV faces once, and the screen tells you where the Qibla is from your seat: ahead, behind or to one side.',
      ],
    },
  },
  {
    slug: 'reminder', screen: 'home', mode: 'reminder',
    nav: { ar: 'تذكير قبل الصلاة', en: 'Reminder' },
    title: { ar: 'تذكير قبل الصلاة على التلفاز · أفنون', en: 'A reminder before each prayer on your TV · Afnon' },
    description: {
      ar: 'قبل كل صلاة بدقائق تظهر بطاقة على الشاشة الرئيسية، أو شريط فوق أي تطبيق مفتوح، فلا تفوتك الصلاة وأنت تشاهد.',
      en: 'Minutes before each prayer a card appears on Home, or a banner over whatever app is open, so you never miss a prayer while watching.',
    },
    body: {
      ar: ['تختار في الإعدادات متى يظهر التذكير: من 5 دقائق إلى 30 دقيقة قبل الصلاة، أو إيقافه. ويتحوّل إطار المحراب إلى الذهبي الفاتح في آخر ربع ساعة.'],
      en: ['Settings picks when the reminder comes: 5 to 30 minutes before the prayer, or off. The arch outline turns light gold in the last quarter hour.'],
    },
  },
  {
    slug: 'call', screen: 'call', mode: 'call',
    nav: { ar: 'الأذان', en: 'The call' },
    title: { ar: 'الأذان على التلفاز في وقته · أفنون', en: 'The adhan on your TV, on time · Afnon' },
    description: {
      ar: 'في وقت الصلاة تظهر شاشة الأذان فوق أي شيء يُعرض، حتى شاشة التوقف، ويُرفع الأذان وحده، بـ 16 صوتًا وأذان خاص للفجر.',
      en: 'At prayer time the call comes up over whatever is on the screen, the screensaver too, and the adhan plays by itself, with 16 voices and a separate Fajr adhan.',
    },
    body: {
      ar: ['إذا كان التلفاز صامتًا أو صوته صفرًا يرتفع الصوت للأذان ثم يعود كما كان. وزر OK يوقف الأذان، والضغطة الثانية عليه تغلق الشاشة. وتُغلق أيضًا بزر الرجوع، أو وحدها بعد 10 دقائق. (المعاينة على الويب لا تشغّل صوت الأذان.)'],
      en: ['If the TV is muted or at zero, the volume comes up for the adhan and goes back afterwards. OK stops the adhan, and a second OK closes the screen. Back closes it too, or it closes by itself after 10 minutes. (The web preview does not play the adhan audio.)'],
    },
  },
  {
    slug: 'friday', screen: 'home', mode: 'friday',
    nav: { ar: 'الجمعة', en: 'Friday' },
    title: { ar: 'وضع الجمعة: صلاة الجمعة وسورة الكهف · أفنون', en: 'Friday mode: Jumu’ah and Surat Al-Kahf · Afnon' },
    description: {
      ar: 'يوم الجمعة تحلّ صلاة الجمعة محل الظهر في المحراب وفي المواقيت، مع تذكير بقراءة سورة الكهف.',
      en: 'On Fridays Jumu’ah replaces Dhuhr in the arch and the times, with a reminder to read Surat Al-Kahf.',
    },
    body: {
      ar: ['يعمل وضع الجمعة وحده من التاريخ، دون أي إعداد.'],
      en: ['Friday mode switches itself on from the date, with nothing to set.'],
    },
  },
  {
    slug: 'ramadan', screen: 'home', mode: 'ramadan',
    nav: { ar: 'رمضان', en: 'Ramadan' },
    title: { ar: 'وضع رمضان: العد التنازلي للإفطار والسحور · أفنون', en: 'Ramadan mode: countdown to iftar and suhoor · Afnon' },
    description: {
      ar: 'في رمضان يعدّ المحراب تنازليًا إلى الإفطار، ويعرض موعد انتهاء السحور.',
      en: 'In Ramadan the arch counts down to iftar and shows when suhoor ends.',
    },
    body: {
      ar: ['من أول رجب تعدّ الرئيسية الأيام إلى رمضان. ثم يبدأ وضع رمضان وحده من التاريخ الهجري (أم القرى)، ويمكن تعديل التاريخ يومًا أو يومين في الإعدادات حسب رؤية الهلال في بلدك.'],
      en: ['From 1 Rajab, Home counts the days to Ramadan. Ramadan mode then starts by itself from the Hijri date (Umm al-Qura), which Settings can shift a day or two to match the moon sighting where you live.'],
    },
  },
  {
    slug: 'apps', screen: 'apps',
    nav: { ar: 'كل التطبيقات', en: 'All apps' },
    title: { ar: 'كل التطبيقات · أفنون', en: 'All apps · Afnon' },
    description: {
      ar: 'كل التطبيقات المثبتة على التلفاز في شبكة واحدة، مع الصلاة القادمة في الأعلى. الضغط المطوّل على OK يضع تطبيقًا في المفضلة أو يلغي تثبيته.',
      en: 'Every app on the TV in one grid, with the next prayer at the top. Hold OK to put an app in favourites or uninstall it.',
    },
    body: {
      ar: ['المعاينة تعرض أسماء تطبيقات للتوضيح؛ على التلفاز تظهر تطبيقاتك أنت.'],
      en: ['The preview shows example apps; on the TV you see your own.'],
    },
  },
  {
    slug: 'settings', screen: 'settings',
    nav: { ar: 'الإعدادات', en: 'Settings' },
    title: { ar: 'إعدادات أفنون: المدينة وطريقة الحساب والأذان والإذاعة', en: 'Afnon settings: city, method, adhan and radio' },
    description: {
      ar: 'اختر مدينتك وطريقة حساب المواقيت ومذهب العصر والتذكير وصوت الأذان ومحطة إذاعة القرآن الكريم واللغة والأرقام.',
      en: 'Choose your city, calculation method, Asr school, reminders, adhan voice, Quran radio station, language and digits.',
    },
    body: {
      ar: ['الإعدادات في المعاينة تعمل فعلًا: غيّر المدينة أو طريقة الحساب وارجع إلى الرئيسية لترى مواقيتك. تُحفظ في هذا المتصفح فقط.'],
      en: ['The settings in this preview work: change the city or method and go back Home to see your own times. They are saved in this browser only.'],
    },
  },
  {
    slug: 'screensaver', screen: 'screensaver',
    nav: { ar: 'شاشة التوقف', en: 'Screensaver' },
    title: { ar: 'شاشة التوقف: محراب خافت والصلاة القادمة · أفنون', en: 'Screensaver: a dim arch and the next prayer · Afnon' },
    description: {
      ar: 'شاشة توقف خافتة: محراب ينتقل ببطء مع الساعة والصلاة القادمة، والإذاعة إن كانت تعمل.',
      en: 'A dim screensaver: a slowly drifting arch with the clock and the next prayer, plus the radio when it plays.',
    },
    body: {
      ar: ['تتحرك كل دقيقة لتحمي الشاشة، وتبقى خافتة لتناسب الغرفة ليلًا. ويمكن من الإعدادات أن تعرض آيات القرآن بدل الصلاة القادمة.'],
      en: ['It moves every minute to protect the panel and stays dim for a dark room. In Settings it can show the Quran’s verses instead of the next prayer.'],
    },
  },
];

export const BASE = import.meta.env.BASE_URL.replace(/\/?$/, '/');
/** Site-relative URL of a page in a language: Arabic at the root, English under /en/. */
export const href = (slug: string, lang: Lang) => BASE + (lang === 'en' ? 'en/' : '') + (slug ? slug + '/' : '');
export const pageOf = (slug: string) => PAGES.find((p) => p.slug === slug)!;
