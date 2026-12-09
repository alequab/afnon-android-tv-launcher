// Every page of the preview: one per TV screen or mode, in Arabic (default, at the root) and English (/en/).
import type { Lang } from './text';

// This fork (alequab): its releases carry afnon-live.apk (with the live Makkah and Madinah player), afnon.apk
// (without it) and afnon-installer.apk (the phone installer). egyjs's own site links to his releases.
export const REPO = 'https://github.com/alequab/afnon-android-tv-launcher';
export const UPSTREAM = 'https://github.com/egyjs/afnon-android-tv-launcher';
export const RELEASES = `${REPO}/releases`;
export const APK = `${REPO}/releases/latest/download/afnon-live.apk`;
export const APK_PLAIN = `${REPO}/releases/latest/download/afnon.apk`;
export const INSTALLER = `${REPO}/releases/latest/download/afnon-installer.apk`;

type L = Record<Lang, string>;
/** A titled part of a page's text: paragraphs and an optional list. */
export type Section = { h: string; p?: string[]; items?: string[] };
export type Page = {
  slug: string; // '' is Home
  screen: 'home' | 'prayer-day' | 'apps' | 'settings' | 'call' | 'screensaver';
  mode?: 'friday' | 'ramadan' | 'reminder' | 'call';
  nav: L;
  title: L;
  description: L;
  body: Record<Lang, string[]>;
  sections?: Record<Lang, Section[]>;
};

export const PAGES: Page[] = [
  {
    slug: '', screen: 'home',
    nav: { ar: 'الرئيسية', en: 'Home' },
    title: { ar: 'أفنون · شاشة رئيسية لتلفاز أندرويد حول يوم الصلاة', en: 'Afnon · An Android TV home screen built around the prayer day' },
    description: {
      ar: 'أفنون شاشة رئيسية مجانية ومفتوحة المصدر لتلفاز أندرويد: مواقيت الصلاة دون إنترنت، عدّ تنازلي للصلاة القادمة داخل محراب، القبلة، الأذان في وقته، وإذاعة القرآن الكريم.',
      en: 'Afnon is a free, open-source Android TV launcher: offline prayer times, a countdown to the next prayer inside a mihrab arch, Qibla, the adhan on time and Quran radio.',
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
  },
  {
    slug: 'fork', screen: 'home',
    nav: { ar: 'زيادات هذا الاشتقاق', en: "This fork's additions" },
    title: { ar: 'زيادات هذا الاشتقاق · أفنون', en: "This fork's additions · Afnon" },
    description: {
      ar: 'اشتقاق alequab من أفنون، مبنيّ على إصدار egyjs‏ 0.9: تذكير الصيام بعد كل صلاة، وتفاصيل اليوم بأحاديثها، والتحديث من إصداراته، وقناة تجريبية لنسخ الاختبار.',
      en: "alequab's fork of Afnon, built on egyjs's 0.9: fasting reminders after each prayer, the day in detail with its hadiths, updates from its own releases, and a dev channel for test builds.",
    },
    body: {
      ar: ['هذه الزيادات في هذا الاشتقاق وحده، وجُرّبت على تلفاز TCL. والمعاينة فوقها هي الرئيسية نفسها.'],
      en: ['These additions are in this fork only, tried on a TCL TV. The preview above is Home itself.'],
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
        { h: 'التحديث', items: [
          'يسأل أفنون GitHub مرة في اليوم عن إصدار أحدث من إصدارات هذا الاشتقاق وحده، ولا يثبّت إصدارات egyjs فوقه.',
          'لا يُثبَّت شيء إلا بعد «تحديث الآن» في الرئيسية، أو من الإعدادات ← الجهاز ← تحديث أفنون.',
          'قناتان: الثابتة للإصدارات المكتملة، والتجريبية لنسخ الاختبار قبل صدورها.',
        ] },
        { h: 'وقبلها', items: [
          'تشغيل التلفاز للأذان في الصلوات المختارة.',
          '«أوشك وقت الصلاة على الانتهاء» بصوت لطفي خميس.',
          'شاشة التوقف أكبر بالخُمس.',
          'اسم شبكة الواي فاي دون تشغيل الموقع.',
          'البث المباشر من مكة والمدينة، في ملف afnon-live.apk وحده.',
        ] },
      ],
      en: [
        { h: 'Fasting reminders', items: [
          "A reminder after each of the five prayers before a fast's suhoor: Fajr, Dhuhr and Asr of the day before, then its Maghrib and Isha.",
          'Each says which day it is (first, second or last White Day, the day of Dhul-Hijjah), its weekday and when suhoor ends.',
          'Every fast has its hadith and source. Mondays and Thursdays get one quiet reminder after Maghrib, with its hadith.',
          'A fast that falls on a Monday or Thursday shows a line on joining both intentions, with Ibn Baz’s «وافق خيرًا على خير».',
          'A fasting chip beside the date on Home, for a reminder you missed.',
        ] },
        { h: 'The day in detail', items: [
          'The forbidden times, the chosen and necessity times for Asr and Isha, Duha, and the last third of the night.',
          'Three looks: a half circle, one prayer at a time, and the day band.',
          'Every window shows its hadith and source, matched word for word.',
        ] },
        { h: 'Updates', items: [
          "Once a day Afnon asks GitHub for a newer release of this fork only, so egyjs's releases never install over it.",
          'Nothing installs until Update now on Home, or Settings → Device → Afnon updates.',
          'Two channels: Stable for finished releases, Dev for test builds before they come out.',
        ] },
        { h: 'And before these', items: [
          'Turning the TV on for the adhan, for the prayers picked.',
          'The spoken «أوشك» before a prayer’s time ends, in Lutfi Khamis’s voice.',
          'A screensaver a fifth larger.',
          'The Wi-Fi name without Location.',
          'The live Makkah and Madinah player, in afnon-live.apk only.',
        ] },
      ],
    },
  },
  {
    slug: 'install', screen: 'settings',
    nav: { ar: 'التثبيت', en: 'Install' },
    title: { ar: 'التثبيت: من الهاتف أو بالملف، ثابتًا أو تجريبيًا · أفنون', en: 'Install: from a phone or the APK, stable or dev · Afnon' },
    description: {
      ar: 'في كل إصدار من إصدارات هذا الاشتقاق ثلاثة ملفات: afnon-live.apk مع البث المباشر، وafnon.apk من دونه، وafnon-installer.apk للتثبيت من الهاتف.',
      en: "Each of this fork's releases has three files: afnon-live.apk with the live player, afnon.apk without it, and afnon-installer.apk to install from a phone.",
    },
    body: {
      ar: ['المعاينة فوقها هي الإعدادات. وفي التلفاز تُغيَّر القناة من الإعدادات ← الجهاز ← قناة التحديث.'],
      en: ['The preview above is Settings. On the TV, the channel is in Settings → Device → Update channel.'],
    },
    sections: {
      ar: [
        { h: 'التثبيت من الهاتف', p: ['أسهل طريقة، بلا حاسوب: يُثبَّت afnon-installer.apk على هاتف أندرويد (8 أو أحدث) على شبكة الواي فاي نفسها التي عليها التلفاز، ثم تُتّبع شاشاته:'], items: [
          'التحضير: تشغيل خيارات المطوّر وتصحيح USB (أو التصحيح اللاسلكي) في التلفاز.',
          'اختيار النسخة: مع البث المباشر أو بدونه، والقناة الثابتة أو التجريبية.',
          'الاتصال: يظهر التلفاز وحده، ثم الموافقة على «السماح بتصحيح USB» فيه.',
          'التثبيت والإعداد: الملف وخطوات الإعداد، ثم المدينة والمفضلة وتنظيف التطبيقات المثبتة مسبقًا.',
        ] },
        { h: 'تنزيل الملف (APK)', p: ['لمن عنده adb: ملف afnon-live.apk أو afnon.apk من آخر إصدار، ثم خطوات الإعداد في الملف التمهيدي.'] },
        { h: 'القناة التجريبية', items: [
          'الثابتة: الإصدارات المكتملة وحدها، ورابط «آخر إصدار» على GitHub لا يرى نسخ الاختبار أبدًا.',
          'التجريبية: نسخ الاختبار أيضًا، مثل 0.9.0.2-dev.1، ويظهر رقمها في زر التحديث: «تحديث 0.9.0.2 تجريبي 1».',
          'تُغيَّر القناة في التلفاز من الإعدادات ← الجهاز ← قناة التحديث، أو من بطاقة «أيّ أفنون» في مثبّت الهاتف.',
          'العودة إلى الثابتة: لا يرجع أندرويد إلى رقم إصدار أقدم، فتبقى نسخة الاختبار حتى يصدر الإصدار الثابت التالي، فيُثبَّت فوقها وحده.',
        ] },
      ],
      en: [
        { h: 'From your phone', p: ['The easiest way, no computer: install afnon-installer.apk on an Android phone (8 or later) on the same Wi-Fi as the TV, then follow its screens:'], items: [
          'Prepare: turn on Developer options and USB debugging (or Wireless debugging) on the TV.',
          'Which Afnon: with or without the live player, the Stable or Dev channel.',
          'Connect: the TV shows up by itself; accept “Allow USB debugging?” on it.',
          'Install and set up: the APK and the setup steps, then the city, favourites and a cleanup of preloaded apps.',
        ] },
        { h: 'The APK', p: ['With adb: afnon-live.apk or afnon.apk from the latest release, then the setup steps in the README.'] },
        { h: 'The dev channel', items: [
          'Stable: finished releases only. GitHub’s “latest release” link never sees a test build.',
          'Dev: test builds too, such as 0.9.0.2-dev.1; the update chip shows it as “Update 0.9.0.2 dev 1”.',
          'Change it on the TV in Settings → Device → Update channel, or on the phone installer’s Which Afnon card.',
          'Back to Stable: Android won’t go back to a lower version, so a test build stays until the next stable release, which then installs over it by itself.',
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
      ar: ['تختار في الإعدادات متى يظهر التذكير: قبل الصلاة بعشر دقائق أو بخمس عشرة، أو إيقافه. ويتحوّل إطار المحراب إلى الذهبي الفاتح في آخر ربع ساعة.'],
      en: ['Settings picks when the reminder comes: 10 or 15 minutes before the prayer, or off. The arch outline turns light gold in the last quarter hour.'],
    },
  },
  {
    slug: 'call', screen: 'call', mode: 'call',
    nav: { ar: 'الأذان', en: 'The call' },
    title: { ar: 'الأذان على التلفاز في وقته · أفنون', en: 'The adhan on your TV, on time · Afnon' },
    description: {
      ar: 'في وقت الصلاة تظهر شاشة الأذان فوق أي شيء يُعرض ويُرفع الأذان وحده، بـ 14 صوتًا وأذان خاص للفجر.',
      en: 'At prayer time the call comes up over whatever is playing and the adhan plays by itself, with 14 voices and a separate Fajr adhan.',
    },
    body: {
      ar: ['إذا كان التلفاز صامتًا أو صوته صفرًا يرتفع الصوت للأذان ثم يعود كما كان. وتُغلق الشاشة بزر الرجوع أو وحدها بعد عشر دقائق. (المعاينة على الويب لا تشغّل صوت الأذان.)'],
      en: ['If the TV is muted or at zero, the volume comes up for the adhan and goes back afterwards. Back dismisses it, or it closes by itself after ten minutes. (The web preview does not play the adhan audio.)'],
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
      ar: ['يبدأ وضع رمضان وحده من التاريخ الهجري (أم القرى)، ويمكن تعديل التاريخ يومًا أو يومين في الإعدادات حسب رؤية الهلال في بلدك.'],
      en: ['Ramadan mode starts by itself from the Hijri date (Umm al-Qura), which Settings can shift a day or two to match the moon sighting where you live.'],
    },
  },
  {
    slug: 'apps', screen: 'apps',
    nav: { ar: 'كل التطبيقات', en: 'All apps' },
    title: { ar: 'كل التطبيقات · أفنون', en: 'All apps · Afnon' },
    description: {
      ar: 'كل التطبيقات المثبتة على التلفاز في شبكة واحدة، مع الصلاة القادمة في الأعلى. اضغط OK مطولًا لوضع تطبيق في المفضلة.',
      en: 'Every app on the TV in one grid, with the next prayer at the top. Hold OK to put an app in favourites.',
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
      ar: ['تتحرك كل دقيقة لتحمي الشاشة، وتبقى خافتة لتناسب الغرفة ليلًا.'],
      en: ['It moves every minute to protect the panel and stays dim for a dark room.'],
    },
  },
];

export const BASE = import.meta.env.BASE_URL.replace(/\/?$/, '/');
/** Site-relative URL of a page in a language: Arabic at the root, English under /en/. */
export const href = (slug: string, lang: Lang) => BASE + (lang === 'en' ? 'en/' : '') + (slug ? slug + '/' : '');
export const pageOf = (slug: string) => PAGES.find((p) => p.slug === slug)!;
