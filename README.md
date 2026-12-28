<div align="center">

<img src="docs/assets/opening-kufic.svg" width="560" alt="بسم الله الرحمن الرحيم، والصلاة والسلام على رسول الله">

<h4 dir="rtl">أفنون · Afnon</h4>

<p dir="rtl"><b>أفنون: شاشة رئيسية لتلفاز أندرويد، تدور حول يوم الصلاة: المواقيت والقبلة والأذان وإذاعة القرآن الكريم.</b></p>

<p dir="rtl"><b><a href="https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk">⬇ مثبّت الهاتف</a></b> · <a href="https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-live.apk">ملف التثبيت مع البث المباشر</a> · <a href="https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon.apk">دون البث المباشر</a> · <a href="https://github.com/alequab/afnon-android-tv-launcher/releases">الإصدارات</a> · <b><a href="https://alequab.github.io/afnon-android-tv-launcher/">التجربة في المتصفح</a></b></p>

**An Android TV home screen built around the prayer day.**

Arabic first (RTL), English and Indonesian · Offline prayer times for 245 cities · 16 adhan voices · Qibla · 19 Quran radio stations and reciters

**[⬇ Phone installer](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk)** · [APK with live](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-live.apk) · [APK without live](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon.apk) · [Releases](https://github.com/alequab/afnon-android-tv-launcher/releases) · **[Try it in your browser](https://alequab.github.io/afnon-android-tv-launcher/)**

<a href="https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk"><img src="site/public/installer-qr.png" width="180" alt="رمز QR لتنزيل مثبّت الهاتف · QR code to download the phone installer"></a>

<p dir="rtl">للتثبيت بلا حاسوب: امسح الرمز بهاتف أندرويد على شبكة الواي فاي نفسها التي عليها التلفاز، لتنزيل مثبّت الهاتف.</p>

No computer needed: scan the code with an Android phone on the same Wi-Fi as the TV to download the phone installer.

![Afnon home screen in Arabic](docs/screenshots/home-ar.png)

</div>

<div dir="rtl">

## هذا الاشتقاق: أفنون لتلفاز TCL

هذا اشتقاق [alequab](https://github.com/alequab/afnon-android-tv-launcher) من [أفنون](https://github.com/egyjs/afnon-android-tv-launcher) الذي أنشأه egyjs. وهو مبنيّ على أفنون ‏0.12، وفيه زيادات جُرّبت على تلفاز TCL. وهذه الزيادات:

- **تذكير الصيام بعد كل صلاة** من الصلوات الخمس التي تسبق سحور يوم الصيام: فجر اليوم السابق وظهره وعصره، ثم مغربه وعشاؤه. يذكر التذكير أيّ يوم هو (أول الأيام البيض وثانيها وآخرها، واليوم من ذي الحجة) واسم يومه من الأسبوع، ووقت انتهاء السحور. الاثنين والخميس تذكير هادئ واحد بعد المغرب، ومعه حديثه.
- **إذا وافق الصيامُ يومَ الاثنين أو الخميس** ظهر سطر بالجمع بين النيتين، مع قول ابن باز «وافق خيرًا على خير» (فتاوى نور على الدرب 16/434).
- **زر تذكير الصيام في الرئيسية** بجانب التاريخ، لمن فاته التذكير: يعيد عرضه حتى يُضغط أي زر، وعليه إطار ذهبي حتى يُفتح.
- **التحديث من إصدارات هذا الاشتقاق**: يسأل أفنون GitHub مرة في اليوم عن إصدار أحدث، فيظهر زر «تحديث» في الرئيسية وتذكير واحد، ولا يُثبَّت شيء إلا بعد «تحديث الآن» أو من الإعدادات ← الجهاز ← تحديث أفنون.
- **تفاصيل اليوم**: أوقات النهي، ووقت الاختيار ووقت الضرورة للعصر والعشاء، والضحى، والثلث الآخر من الليل، بثلاثة أشكال، ولكل وقت حديثه ومصدره.
- **حجم الخط المناسب**: يُقترح من حجم الشاشة وبُعد مكان الجلوس، مع معاينة للرئيسية.
- **الألوان قبل حفظها**: يظهر كل لون على الشاشة كلها عند الانتقال إليه، ولا يُحفظ إلا بزر OK.
- **محطات الإذاعة**: تُفتح القائمة على محطتك، والقرّاء بجانبها. وتبقى مفتوحة ما دامت الإذاعة تعمل، فتجرّب محطة بعد أخرى.
- **البث المباشر من مكة والمدينة**، في `afnon-live.apk` وحده: على الرئيسية أو بملء الشاشة. يستمر صوته في شاشات أفنون الأخرى، ويعود بعد الأذان، ويبدأ بالمسجد الذي شاهدته آخر مرة.
- **أسرع وأخفّ**: على تلفاز TCL الذي جُرّب عليه يفتح في 0.6 ثانية بدل ثانيتين، ويستهلك ذاكرة أقل بنسبة 21٪.
- **ساعة التلفاز غير المضبوطة**: يقول أفنون ذلك بدل عرض مواقيت خاطئة.
- **شاشة التوقف** أكبر بالخُمس، ولا يغلقها خيار «افتح أفنون عند تشغيل التلفاز».
- وقبلها: تشغيل التلفاز للأذان، و«أوشك وقت الصلاة على الانتهاء» بصوت لطفي خميس، واسم شبكة الواي فاي دون تشغيل الموقع.

هذه الزيادات بالعربية والإنجليزية. وإذا كانت لغة أفنون الإندونيسية، يظهر أكثرها في الإصدار ‏0.12.0.1 بالإنجليزية، ما عدا البث المباشر. وفي الإصدار التالي تظهر كلها بالإندونيسية، إلا الأحاديث والأقوال المنقولة في تذكير الصيام، فتبقى ترجمتها بالإنجليزية.

| | |
|---|---|
| ![تذكير أول الأيام البيض فوق الرئيسية](docs/screenshots/fasting.png) | ![تفاصيل اليوم في نصف دائرة، والوقت الآن وقت الاختيار للعصر](docs/screenshots/day-details.png) |
| **تذكير الصيام**: اليوم وحديثه ومصدره ووقت انتهاء السحور. | **تفاصيل اليوم**: من الفجر إلى الفجر. |
| ![قائمة محطات الإذاعة، والقرّاء بجانبها](docs/screenshots/stations.png) | ![معاينة اللون الفيروزي على الشاشة كلها قبل حفظه](docs/screenshots/colours-live.png) |
| **محطات الإذاعة**: القرّاء في القائمة المجاورة. | **الألوان**: يُرى اللون قبل حفظه. |

للتنزيل نسختان في [إصدارات هذا الاشتقاق](https://github.com/alequab/afnon-android-tv-launcher/releases/latest): ‏`afnon-live.apk` فيها البث المباشر من مكة والمدينة، و`afnon.apk` من دونه. وكلتاهما تتحدّث من هذا الاشتقاق وحده، ولا تثبّت إصدارات egyjs فوقها.

### التثبيت من الهاتف، والقناة التجريبية

مثبّت الهاتف الخاص بهذا الاشتقاق هو [`afnon-installer.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk)، وهو مع كل إصدار، وشاشاته بالعربية والإنجليزية والإندونيسية. يسألك أولًا عن نوع تلفازك. لتلفاز LG يعرض خطوات [أفنون LG لايت](https://github.com/alequab/afnon-webos) أو [أفنون LG](https://github.com/alequab/afnon-lg) ويرسلها إلى حاسوبك. ولتلفاز أندرويد خطواته خطوات المثبّت في الأسفل، وفي شاشة التجهيز بطاقة «أيّ أفنون» فيها هذه الخيارات:

- **اشتقاق alequab أو الأصلي من egyjs**: الأصلي هو آخر إصدار لدى egyjs، وليس فيه الخياران التاليان.
- **مع البث المباشر أو بدونه**: يثبّت `afnon-live.apk` أو `afnon.apk`.
- **ثابتة أو تجريبية**: الثابتة تثبّت آخر إصدار. والتجريبية تثبّت أحدث نسخة اختبار (إصدار تمهيدي على GitHub، مثل `v0.12.0.2-dev.1`) قبل أن تصدر للجميع. ويضبط المثبّت أفنون على التلفاز على القناة نفسها.

وعلى التلفاز تُغيَّر القناة من الإعدادات ← الجهاز ← قناة التحديث:

- **ثابتة**: الإصدارات المكتملة وحدها. رابط «آخر إصدار» على GitHub لا يرى نسخ الاختبار أبدًا.
- **تجريبية**: نسخ الاختبار أيضًا. يظهر رقمها في زر التحديث، مثل «تحديث 0.12.0.2 تجريبي 1».
- **العودة إلى الثابتة**: لا يرجع أندرويد إلى رقم إصدار أقدم، فتبقى نسخة الاختبار حتى يصدر الإصدار الثابت التالي، فيعرضه أفنون عليك ليحل محلها.

نسخ الاختبار تسبق إصدارها: ‏0.12.0.2-dev.1 ثم dev.2، ثم 0.12.0.2 نفسه فوقها كلها.

</div>

<div dir="rtl">

## عن أفنون

**أفنون** شاشة رئيسية لتلفاز أندرويد، تبدأ من يوم الصلاة. الصلاة القادمة والعدّ التنازلي في قلب
محراب، ومواقيت اليوم الستة في الأعلى، وتطبيقاتك المفضلة تحتها. ويأتي الأذان إلى التلفاز وحده في وقته.

- **مواقيت بلا إنترنت**: تُحسب على التلفاز نفسه، مع 245 مدينة في 45 دولة تُختار بالمنطقة ثم الدولة ثم المدينة، وعدة طرق حساب، والمذهب الشافعي أو الحنفي في
  العصر، وتعديل التاريخ الهجري. التاريخ الهجري ووضع رمضان يعتمدان دائمًا على تقويم أم القرى، فإن اختلفت رؤية الهلال
  المحلية (كما في الولايات المتحدة) فاضبط التعديل. وتبدأ كل مدينة بطريقة الحساب ومذهب العصر المعمول بهما في مساجدها. ومواقيت عُمان والمغرب على
  جدولي وزارتيهما ([عُمان](https://www.mara.gov.om/arabic/calendar_page1.asp) و[المغرب](https://habous.gov.ma)). وفي المغرب يحتاج التلفاز الذي بيانات
  مناطقه الزمنية أقدم من 20 سبتمبر 2026 إلى منطقة زمنية بتوقيت غرينتش.
- **القبلة واتجاه الغرفة**: اتجاه القبلة من مدينتك، وإعداد لمرة واحدة لاتجاه التلفاز، فتقول لك الشاشة
  «القبلة خلفك».
- **الأذان**: 16 صوتًا وأذان خاص للفجر، ويُسمع كل صوت في الإعدادات عند الانتقال إليه في القائمة. إن كان صوت التلفاز مكتومًا يرتفع للأذان ثم يعود كما كان. ويأتي الأذان فوق شاشة التوقف أيضًا. ولا توقفه ضغطة عابرة: شاشة الأذان وبطاقة التذكير لا تستجيبان
  لزر OK ولا لزر الرجوع في أول ثانيتين ونصف، لأن الضغطة حينها تكون لما كان على الشاشة قبلهما. وبعد «إيقاف الأذان» ينتقل التحديد إلى «إغلاق»، فالضغطة الثانية على OK تغلق الشاشة ولا تعيد تشغيل الأذان.
- **التنبيهات**: بطاقة على الرئيسية، أو شريط فوق التطبيقات الأخرى، قبل كل صلاة بمدة من 5 دقائق إلى 30 دقيقة. ويمكن أن يقول التلفاز معها
  «حان الآن موعد صلاة …»، وكذلك عند دخول وقت صلاة أذانها متوقف، وأن يقول «أوشك وقت صلاة … على الانتهاء» قبل خروج وقتها.
  وينخفض حينها صوت ما يُعرض لحظة ولا يتوقف.
- **الجمعة ورمضان**: تتغير الشاشة وحدها؛ الجمعة مكان الظهر مع تذكير بسورة الكهف، والإفطار والسحور في رمضان. ومن أول رجب تعدّ الرئيسية الأيام إلى رمضان.
- **إذاعة القرآن الكريم**: من القاهرة (98.2 إف إم) افتراضيًا، بث مباشر، وأعمدة تتحرك مع صوت التلاوة نفسه. تتوقف
  للأذان ثم تُستأنف، ويمكن إطفاء الشاشة أثناء الاستماع لتوفير الكهرباء. ومن الإعدادات ← الإذاعة ← المحطة:
  إذاعات القرآن الكريم من نابلس وشباب إف إم وقطر وعُمان والأردن والسعودية، أو قناة أحد القرّاء العشرة على مدار الساعة.
- **أزرار جهاز التحكم**: أزرار التطبيقات والإعدادات والمدخلات تعمل مع أفنون. والخدمة نفسها تأتي بالأذان، فإن
  أوقف أحد تطبيقات التنظيف أفنون أعادت الشاشة الرئيسية تشغيلها.
- **مصادر الإدخال**: زر في الرئيسية بجانب زر الوضع الليلي يفتح قائمة المصادر في التلفاز كما يفعل زر المصدر، لأجهزة التحكم التي ليس فيها هذا الزر. وإن لم تكن للتلفاز قائمة خاصة، يعرض أفنون المصادر بنفسه: قنوات التلفاز (جهاز الاستقبال المدمج) أولًا ثم منافذ HDMI.
- **المفضلة**: من أربعة إلى ستة تطبيقات على الرئيسية. تُضاف وتُزال وتُرتَّب من «كل التطبيقات» بالضغط المطوّل على OK، ويمكن عرضها أيقونات فقط من الإعدادات ← العرض واللغة.
- **القوائم الطويلة**: السهمان الأيمن والأيسر ينقلان ثمانية صفوف في كل مرة، كما في قائمة السور.
- **الوضع الليلي**: ألوان أهدأ وأخفت وأدفأ في كل الشاشات، من الزر بجانب الإعدادات في الرئيسية أو من الإعدادات ← العرض واللغة.
- **الألوان**: سبعة أطقم ألوان من الإعدادات ← العرض واللغة ← الألوان. وللوضع الليلي ألوانه الخاصة.
- **القرآن على شاشة التوقف**: الآيات واحدة بعد أخرى بترتيب المصحف أو النزول، من حيث توقفت أو من سورة تختارها، أو آية لكل يوم. وتحتها الوقت والصلاة القادمة، ويمكن إخفاؤهما.
- **خفيف على التلفاز**: مبنيّ بلغة Java وواجهات أندرويد نفسها، بلا تمويه ولا ظلال، ولا فيديو إلا في البث المباشر. ويعمل بسلاسة على تلفاز ذاكرته 0.9 غيغابايت.
- **العربية أولًا**: من اليمين إلى اليسار، مع الإنجليزية والإندونيسية، والأرقام عربية أو لاتينية.
- **بلا حسابات ولا إعلانات ولا تتبّع**. ولا يتصل بالإنترنت إلا للإذاعة، والبث المباشر، والسؤال عن إصدار أحدث مرة في اليوم.

أسهل طريقة للتثبيت مثبّت الهاتف [`afnon-installer.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk). ولمن عنده حاسوب: ملف [`afnon-live.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-live.apk) مع البث المباشر أو [`afnon.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon.apk) من دونه، أو البناء من المصدر كما في قسم [Install](#install) أدناه. وللعودة إلى الشاشة الأصلية شغّل `tools/restore.sh` ثم أعد تشغيل
التلفاز. وبعد الانتهاء أغلق «تصحيح الأخطاء عبر الشبكة» في خيارات المطوّرين.

</div>

## This fork: Afnon for a TCL TV

**This fork** ([alequab](https://github.com/alequab/afnon-android-tv-launcher)) is built on [egyjs's Afnon](https://github.com/egyjs/afnon-android-tv-launcher),
0.12, with these additions, tried on a TCL TV:

- **Fasting reminders after each prayer** of the five before a fast's suhoor: Fajr, Dhuhr and Asr of the day before,
  then its Maghrib and Isha. Each says which day it is (first, second or last White Day, the day of Dhul-Hijjah), its
  weekday and when suhoor ends. Mondays and Thursdays get one quiet reminder after Maghrib, with its hadith.
- **A fast that falls on a Monday or Thursday** shows a line on joining both intentions, with Ibn Baz's «وافق خيرًا
  على خير» (Fatawa Nur ala al-Darb 16/434).
- **A fasting chip on Home**, beside the date, for a reminder you missed: OK shows it again until the next key, and the chip
  has a gold outline until it is opened.
- **Updates from this fork's releases**: once a day Afnon asks GitHub for a newer release; Home then shows an update
  chip and one banner, and nothing installs until you press Update now (or Settings → Device → Afnon updates).
- **The day in detail**: the forbidden times, the chosen and necessity times for Asr and Isha, Duha and the last
  third of the night, in three looks, each with its hadith and source.
- **A text size that fits**: suggested from the screen's size and how far you sit, with a preview of Home.
- **Colours before you save them**: each one is on the whole screen as the remote reaches it, and only OK saves it.
- **Radio stations**: the list opens on your station, with the reciters beside it. It stays open while the radio plays, so you
  can try one station after another.
- **Live from Makkah and Madinah**, in `afnon-live.apk` only: on Home or full screen. Its sound goes on in Afnon's other screens,
  it comes back after the adhan, and it starts with the mosque you watched last.
- **Faster and lighter**: on the TCL TV it was tested on, it opens in 0.6 seconds instead of 2 and uses 21% less memory.
- **A TV clock that isn't set**: Afnon says so instead of showing wrong prayer times.
- **The screensaver** is a fifth larger, and Open Afnon when the TV turns on no longer closes it.
- Earlier: turning the TV on for the adhan, the spoken «أوشك» before a prayer's time ends (Lutfi Khamis's voice),
  and the Wi-Fi name without Location.

These additions are in Arabic and English. When Afnon is in Indonesian, most of them show in English in 0.12.0.1, except Live. In the next
version they are all in Indonesian. Only the hadiths and sayings quoted in the fasting reminders keep their English translation.

| | |
|---|---|
| ![A reminder of the first White Day, over Home](docs/screenshots/fasting.png) | ![The day in detail as a half circle, now in Asr's chosen time](docs/screenshots/day-details.png) |
| **A fasting reminder**: the day, its hadith and source, and when suhoor ends. | **The day in detail**: from Fajr to Fajr. |
| ![The list of radio stations, with the reciters beside it](docs/screenshots/stations.png) | ![The turquoise colours on the whole screen, before they are saved](docs/screenshots/colours-live.png) |
| **Radio stations**: the reciters are the next list. | **Colours**: seen before they are saved. |

Two downloads in [this fork's releases](https://github.com/alequab/afnon-android-tv-launcher/releases/latest):
`afnon-live.apk` with the live Makkah and Madinah player, and `afnon.apk` without it. Both update from this fork only,
never from egyjs's releases.

### From your phone, and the dev channel

This fork's phone installer is
[`afnon-installer.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk),
which comes with every release and is in Arabic, English and Indonesian. It asks first which TV you have. For an LG TV it shows
the steps for [Afnon LG Lite](https://github.com/alequab/afnon-webos) or [Afnon LG](https://github.com/alequab/afnon-lg) and sends
them to your computer. For an Android TV it follows the same steps as the installer below, and its Prepare screen adds a
**Which Afnon** card with these choices:

- **alequab's fork or egyjs's original**: the original is egyjs's latest release. It has neither of the next two choices.
- **With or without live**: it installs `afnon-live.apk` or `afnon.apk`.
- **Stable or Dev**: Stable installs the latest release. Dev installs the newest test build (a GitHub pre-release such
  as `v0.12.0.2-dev.1`) before everyone gets it. The installer sets Afnon on the TV to the same channel.

On the TV, change the channel in Settings → Device → Update channel:

- **Stable**: finished releases only. GitHub's "latest release" link never sees a test build.
- **Dev**: test builds too. The update chip shows the build, as in "Update 0.12.0.2 dev 1".
- **Back to Stable**: Android won't go back to a lower version, so a test build stays until the next stable release,
  which Afnon then offers in its place.

Test builds come before their release: 0.12.0.2-dev.1, then dev.2, then 0.12.0.2 itself above them all.

---

<p align="center" dir="rtl">إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا · النساء ١٠٣</p>

<p align="center"><em>Indeed, prayer has been decreed upon the believers at fixed times.</em> (An-Nisa 4:103)</p>

Afnon replaces the stock launcher on an Android TV with one quiet screen. The next prayer and a live
countdown sit inside a mihrab arch. The day's six times run across the top, your favourite apps sit
below, and the call to prayer comes to the TV by itself. egyjs builds and tests it on a **TCL 55P7K (Google
TV, Android 12)**, this fork on a smaller TCL C06 (Android 11, 1280×720, 0.9 GB of RAM), both driven only by the remote's
D-pad. It has also run on a Super General (CVTE), a Xiaomi Mi TV and an NVIDIA SHIELD (see the notes below, and
[Tested TVs](docs/tested-tvs.md) for every TV so far).

### How it started

Afnon started from [cleanyourtv](https://github.com/Gathin23/cleanyourtv):

1. **Debloat.** cleanyourtv's prompt cleared the TCL's ads and bloat, reversibly, with a backup and a restore script.
2. **Launcher.** cleanyourtv's Apple TV-style home took over from the stock one.
3. **Design.** A new direction, *Mihrab*, was designed around the prayer day: lapis and gold, with an arch for the next prayer.
4. **Build.** It was built on the real TV over ADB, one screen at a time, each checked with a screenshot.

<p dir="rtl">بدأ أفنون من مشروع <a href="https://github.com/Gathin23/cleanyourtv">cleanyourtv</a>: تنظيف التلفاز من الإعلانات، ثم شاشة رئيسية بسيطة، ثم تصميم «محراب» حول يوم الصلاة، ثم بناؤه على التلفاز نفسه شاشةً شاشة.</p>

---

## Screens

| | |
|---|---|
| ![Home in English](docs/screenshots/home-en.png) | ![Today's prayers and Qibla](docs/screenshots/prayer-day.png) |
| **Home (English).** The clock follows the TV's 12/24-hour setting. Hijri and Gregorian dates, six prayer times with the current and the next one marked, favourites and more apps. | **Today's prayers.** Every time with its countdown, an adhan on/off bell per prayer, and the Qibla bearing from your city. |
| ![Quran Radio card](docs/screenshots/radio.png) | ![Call to prayer](docs/screenshots/call.png) |
| **Quran Radio.** A header pill opens the station card. The bars follow the live recitation. | **The call.** At prayer time the screen comes up over whatever is playing and the adhan plays by itself. |
| ![Reminder before the prayer](docs/screenshots/reminder.png) | ![Screensaver](docs/screenshots/screensaver.png) |
| **Reminder.** A card a few minutes before the prayer (a banner when another app is open). | **Screensaver.** A dim, drifting arch with the clock and the next prayer, plus the radio when it plays. It can show the Quran's verses instead. |
| ![Friday](docs/screenshots/friday.png) | ![Ramadan](docs/screenshots/ramadan.png) |
| **Friday.** Jumu'ah replaces Dhuhr, with a Surat al-Kahf reminder. | **Ramadan.** Iftar and suhoor take over the countdown. |
| ![All apps](docs/screenshots/all-apps.png) | ![Settings, radio section](docs/screenshots/settings-radio.png) |
| **All apps.** Every launchable app. Hold OK to put one in favourites or uninstall it. | **Settings on the TV.** Prayer times, reminders and adhan, radio, display and language, network, device. |
| ![Six favourites](docs/screenshots/favourites-six.png) | ![Favourites as icons only](docs/screenshots/favourites-icons.png) |
| **Six favourites.** Four to six, all in view; the tiles narrow to fit. | **Icons only.** Settings → Display; the focused app's name is in the hints. |

![Home in each colour scheme](docs/screenshots/colours.png)

**Colours.** Settings → Display → Colours.

The pictures are drawn by the app's own code on a PC, with example apps and Cairo's times. The Live button in the header is in
`afnon-live.apk` only.

## Features

- **Prayer times, fully offline.** Calculated on the TV with
  [adhan-java](https://github.com/batoulapps/adhan-java): 245 cities in 45 countries, each starting on the method
  and Asr school its mosques use. You can change the method, the Asr school (Shafi'i or Hanafi) and a Hijri date
  offset. Oman and Morocco follow their ministries' timetables
  ([Oman](https://www.mara.gov.om/arabic/calendar_page1.asp), [Morocco](https://habous.gov.ma)); a TV with time-zone
  data older than 20 September 2026 needs a GMT+0 zone in Morocco. The Hijri date and Ramadan mode use the Umm
  al-Qura calendar, so where moon sighting differs, set the offset.
- **Qibla and room direction.** The Qibla bearing from your city, and a one-time "which way does
  the TV face" setting, so the screen can say *"Qibla is behind you"*.
- **The adhan.** 16 voices to choose from, plus a separate Fajr adhan. If the TV is muted or at
  zero, the volume comes up for the adhan and goes back afterwards. It comes over the screensaver too. In Settings,
  each voice plays as you move to it in the list. The call to prayer and Home's reminder card ignore OK and Back for their
  first two and a half seconds, because a press then was meant for what was on the screen before them. After Stop adhan the
  remote is on Dismiss, so a second OK closes the screen and doesn't start the adhan again.
- **Reminders.** A card on Home, or a banner over other apps, 5 to 30 minutes before each prayer. It can
  also say «حان الآن موعد صلاة …», as can the start of a prayer whose adhan is off, and «أوشك وقت صلاة … على الانتهاء» before a
  prayer's time ends. Each lowers whatever is playing for a moment instead of pausing it.
- **Friday and Ramadan.** Both modes switch themselves on from the date. From 1 Rajab, Home counts the days to Ramadan.
- **Quran Radio.** إذاعة القرآن الكريم from Cairo (98.2 FM) by default, streamed live. Station, on Home's
  radio card or in Settings → Radio, picks another. While the radio plays its list stays open, to try one after another:
  - Quran radios: Nablus, Shabab FM Quran (Nablus), Qatar 1 and 2, Oman, Jordan, and from the Saudi Broadcasting
    Authority (Saudi Radio+) its Holy Quran Radio and Nida Al-Islam Radio.
  - Ten reciters' 24/7 channels from mp3quran.net (Alafasy, Abdul Basit, Al-Minshawi, Al-Husary, Al-Muaiqly,
    Al-Ghamdi, Al-Sudais, Al-Dosari, Al-Qatami, Mohammad Rashad Al-Shareef).
  - Live level bars, from the audio itself.
  - It pauses for the adhan and resumes after.
  - **Screen off while listening**, using TCL's own Audio Only mode: the panel goes dark and the
    recitation keeps playing.
- **Remote buttons.** An accessibility service maps the remote's app buttons, and its Settings,
  Input and All apps buttons, to Afnon. The stock home's background service can then be disabled.
  The same service brings the call to prayer, so if a TV cleaner force-stops Afnon (which switches the
  service off), Home switches it back on. Turning it off in Settings → Accessibility is respected.
- **Inputs.** A round button on Home, beside the night-mode button, opens the TV's input menu, as the Source button
  does, for remotes without one. Where the TV has no menu of its own, Afnon lists the sources itself:
  TV channels (the built-in receiver) first, then the HDMI ports.
- **Favourites.** Four to six apps first on Home, all in view, the tiles narrowing to fit. Add, remove and
  reorder them from All apps (hold OK), and show them as icons only in Settings → Display.
- **Long lists.** The left and right arrows move eight rows at a time, in the surahs for example.
- **Arabic, English and Indonesian.** RTL and LTR layouts. Language follows the TV or is set in Afnon. Digits
  are Arabic-Indic or Latin. English follows your city: American spelling and dates ("Favorites",
  "December 21, 2026") for a city in the US, British everywhere else.
- **Night mode.** Calmer, dimmer, warmer colours on every screen, from the moon button beside Home's Settings
  gear or Settings → Display.
- **Colours.** Settings → Display → Colours: lapis (the default), emerald, deep emerald, turquoise, burgundy,
  plum or kiswa black on every screen, with the same gold and text. Each is shown on the whole screen before you save it.
  Night mode keeps its own colours.
- **Quran on the screensaver.** Settings → Display → Screensaver shows the Quran's verses one after another instead
  of the next prayer, first surah to last or in the order of revelation, carrying on from where it stopped or from a
  surah you pick, or one verse a day, with a line for the time and the next prayer (which can be turned off). This fork's
  releases show the Arabic only; a build of your own can add the Saheeh International translation
  (`tools/fetch-translation.sh`).
- **Light on the TV.** Plain Java and Views, with no AndroidX, Kotlin or Compose. No blur, no shadows, and no
  video but the live player's. It runs smoothly on a TV with 0.9 GB of RAM.

## Privacy

Afnon has **no accounts, no analytics and no ads**. Apart from Live (below), the radio is the only
feature that plays from the internet, and it connects only to the chosen station's stream, one at a time: `stream.radiojar.com` (Cairo),
`quran-radio.org` (Nablus), `streaming.zaytonatube.com` (Shabab FM), `live.kwikmotion.com` (Qatar and the Saudi
Quran stations), `jrtv-live.ercdn.net` (Jordan), `partwota.cdn.mgmlcdn.com` (Oman) or `backup.qurango.net` (the
reciters). The list is in `Radio.STATIONS`. In this fork's `afnon-live.apk`, Live from Makkah and
Madinah also connects to Aloula (`aloula.faulio.com` and the video addresses it gives), only while it plays. The only
other connection is **Afnon updates**, from this
fork's releases: once a day, while the screen is on, Afnon asks `api.github.com` for the latest release (its version
and notes), and pressing OK on Settings → Device → Afnon updates asks `github.com` at once (`api.github.com` on the Dev
channel). Only when you then choose
to update does it download the release's APK from GitHub (`github.com`, which hands the file over from
`*.githubusercontent.com`). It sends nothing about you or the TV. Afnon makes no other network requests, and its
[network security config](app/src/main/res/xml/network_security.xml) allows plain HTTP for the Cairo stream only.
Your city and settings stay on the TV.

The [web preview](https://alequab.github.io/afnon-android-tv-launcher/) is a separate static site, not the app. It loads
nothing from other sites except the station's stream when you press Play, and keeps your settings in your browser.

| Permission | Why |
|---|---|
| `INTERNET`, `WAKE_LOCK` | The radio stream, kept playing with the screen off |
| `RECORD_AUDIO` | Required by Android's Visualizer, to read Afnon's **own** player for the level bars. It does not use the microphone. |
| `WRITE_SECURE_SETTINGS` | Turns the TV's sleep timer off while the radio plays, and puts it back after. Turns Afnon's own remote buttons service back on after a force-stop. On TCL, also writes the remote button mappings (see TCL notes) |
| `REQUEST_DELETE_PACKAGES` | All apps → hold OK → Uninstall opens Android's uninstall dialog; nothing is removed without confirming there |
| `REQUEST_INSTALL_PACKAGES`, `UPDATE_PACKAGES_WITHOUT_USER_ACTION` | Settings → Device → Afnon updates installs the new release you asked for (on Android 12+ without a confirm dialog). Allowed at setup (`appops`); Android only accepts an update signed with the same key |
| `ACCESS_FINE_LOCATION` | Android 9+ hides the Wi-Fi name without it; Home shows the name. Afnon never reads the TV's location |
| `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE` | The Wi-Fi name on Home. With Location off, Afnon shows the name that setup read, and knows the network again by its gateway and DNS servers. They stay on the TV |
| `SCHEDULE_EXACT_ALARM` (Android 12), `USE_EXACT_ALARM` (13+), `RECEIVE_BOOT_COMPLETED` | Turn the TV on for the adhan (off by default): one alarm at the next picked prayer, armed again after a reboot |
| Accessibility service | Remote button mapping (see `RemoteKeys.java`) |

## Install

### Easiest: from your phone

No computer needed. Install [`afnon-installer.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-installer.apk)
on an Android phone (8 or later) on the same Wi-Fi as the TV, open it and follow the screens:

1. **Prepare.** Pick Android TV. Then: how to turn on Developer options and USB debugging (or Wireless debugging) on the TV, and
   which Afnon to install: this fork's, with or without live, stable or dev, or egyjs's original.
2. **Connect.** TVs on the Wi-Fi appear by themselves (mDNS for classic debugging, Wireless debugging's random
   port and the pairing port, and a sweep for port 5555); or type the address, with or without a port. Then accept
   "Allow USB debugging?" on the TV, or type the six-digit pairing code it shows.
3. **Install.** The latest `afnon-live.apk` or `afnon.apk` from the releases of the Afnon you picked (skipped when the TV already has it),
   then the steps in [`tools/setup-steps.txt`](tools/setup-steps.txt) at that release's tag, the same file
   `tools/install.sh` runs.
4. **Make it yours.** The city and prayer settings, up to six favourites (with the TV's own app icons) and a
   cleanup: ads, tracking and preloaded apps, turned off (never uninstalled) from
   [`tools/clean-catalog.tsv`](tools/clean-catalog.tsv), with an undo.

The installer keeps no copies of what can change. The APK and the setup steps come from the repo of the Afnon you picked, the cleanup list from
egyjs's repo, which refreshes it every week, and the cities and apps from Afnon on the TV (`SetupProvider`). So a new Afnon
release needs no new installer. Source in `installer/` (plain Java, an ADB client library and Conscrypt for TLS).

### Quick: the APK

Download [`afnon-live.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon-live.apk), with the live Makkah and Madinah player, or
[`afnon.apk`](https://github.com/alequab/afnon-android-tv-launcher/releases/latest/download/afnon.apk), without it, from the latest release. Then, with the name of the one you took:

```bash
export TV=192.168.1.50:5555
adb connect $TV
adb -s $TV install -r afnon-live.apk
adb -s $TV shell cmd package set-home-activity tv.afnon.home/.MainActivity
adb -s $TV shell settings put secure screensaver_components tv.afnon.home/.AfnonDream
adb -s $TV shell pm grant tv.afnon.home android.permission.RECORD_AUDIO
adb -s $TV shell pm grant tv.afnon.home android.permission.WRITE_SECURE_SETTINGS
adb -s $TV shell pm grant tv.afnon.home android.permission.ACCESS_FINE_LOCATION
adb -s $TV shell appops set tv.afnon.home REQUEST_INSTALL_PACKAGES allow   # so Afnon can install its updates
```

Then turn on **Afnon remote buttons** in the TV's Settings → Accessibility. The APK includes the adhan recordings.

If Home still opens the stock launcher (stock Android TV and Google TV keep theirs ahead of any app), use the
phone installer or `tools/install.sh`: they turn the stock launcher off behind a safety switch that turns it back
on if Afnon doesn't come up, and the installer's cleanup can undo it.

### From source

You need a computer with **adb**, **JDK 17**, the Android SDK (platform 34), and the TV with
**Developer options → USB / Network debugging** on.

```bash
git clone -b tcl-live https://github.com/alequab/afnon-android-tv-launcher.git   # or -b tcl-features, without live
cd afnon-android-tv-launcher
export TV=192.168.1.50:5555          # your TV's address
adb connect $TV                      # accept the prompt on the TV
bash tools/install.sh                # fetches the adhans, builds, installs, sets Afnon as home
```

`install.sh` runs `tools/fetch-adhans.sh` the first time. That script downloads the 16 recordings
from [abodehq/Athan-MP3](https://github.com/abodehq/Athan-MP3) (and two from
[meypod/audio_files](https://github.com/meypod/audio_files)). They aren't in this repo because
those collections have no licence.

The spoken lines in this fork's releases are Lutfi Khamis's recordings, which aren't in this repo. A build of your own says
«حان الآن موعد صلاة …» in a computer voice, and has no «أوشك» unless you record it: `install.sh` runs
`tools/fetch-announce.sh` the first time, which reads `tools/announce-lines.txt` with a Microsoft neural Arabic voice
through [edge-tts](https://github.com/rany2/edge-tts) (`pip install edge-tts`; `VOICE=` picks another) into
`app/src/main/assets/announce/`. Without them the spoken lines stay silent and everything else works.

**Close network debugging when you're done.** Port 5555 is plain text, and on some firmware any
device on your network can get a shell through it. Switch USB debugging and Network debugging off
in Developer options, revoke the USB debugging authorisations, reboot, and check that
`nc -vz <tv-ip> 5555` fails.

## Everyday changes

| I want to… | Do this |
|---|---|
| Change favourites | All apps → hold **OK** on an app → *Add to favourites* (up to six) or *Put in favourites instead of…* |
| Uninstall an app | All apps → hold **OK** on it → *Uninstall*, then confirm (apps you installed only) |
| Change city, method, adhan voice, radio options | The remote's **Settings** button, or the gear on Home |
| Point a remote button at another app | Edit the table at the top of `RemoteKeys.java`, then `bash tools/install.sh` |
| Change colours or the star pattern | `afnon-mihrab/tokens.json` (and `tokens.night.json` for night mode, `tokens.themes.json` for the other colour schemes), then `npm run tokens` in `site/`; `Ui.starLattice` |
| Disable a stock app | `bash tools/disable.sh <package>` (reversible; logged to `state/disabled.log`) |
| Re-enable an app | `bash tools/enable.sh <package>`, or on the TV: Settings → Apps → See all apps → Show system apps → the app → Enable |
| Go back to stock | `bash tools/restore.sh`, then reboot. Re-enables everything in the log, restores home, screensaver and sleep timer, and uninstalls Afnon. |

### Trying things without waiting for a prayer

```bash
adb shell am start -n tv.afnon.home/.MainActivity --es test friday    # or ramadan, now (back to today)
adb shell am start -n tv.afnon.home/.MainActivity --es test reminder  # Home's reminder card, spoken
adb shell am start -n tv.afnon.home/.MainActivity --es test call      # the call screen, 8 s later
adb shell am start -n tv.afnon.home/.MainActivity --es test banner    # the banner and its voice, 8 s later (open another app)
adb shell am start -n tv.afnon.home/.MainActivity --es test call-silent    # the call screen without the adhan (late at night)
adb shell am start -n tv.afnon.home/.MainActivity --es test banner-silent  # the banner without its voice
adb shell am start -n tv.afnon.home/.MainActivity --es test announce  # «حان الآن موعد صلاة …», 8 s later
adb shell am start -n tv.afnon.home/.MainActivity --es test radio     # radio on / off
adb shell am start -n tv.afnon.home/.MainActivity --es test wake --ei seconds 120  # turn the TV on for the coming prayer
                                                                      # 120 s from now; put it in standby meanwhile
adb shell am start -n tv.afnon.home/.MainActivity --es test standby   # back to standby, as after a call that woke it
adb shell am start -n tv.afnon.home/.MainActivity --es station nablus # pick a station (ids in Radio.STATIONS)
bash tools/shot.sh home                                               # screenshot to state/shots/
```

## TCL notes

Some of this is TCL-specific. Each piece fails quietly on other brands:

- **Audio Only** (screen off while listening) asks TCL Settings to show its own countdown dialog
  (`com.tcl.settings.SHOW_WINDOW`, `Type=AudioOnly`). Elsewhere Afnon falls back to a black,
  dimmed screen.
- TCL remotes send Settings as `KEYCODE_NOTIFICATION` and the browser key as code `4159`.
- The remote buttons go through TCL's own button remapping (`TclKeys.java`), so the accessibility
  service doesn't filter keys and holding Volume keeps changing it. Elsewhere the service filters keys itself.
  Afnon changes only its own entries there; TCL's and other apps' button mappings are left alone.
- `install.sh` grants TCL's `APP_AUTO_START` so the remote buttons service survives a reboot.
- Android's `screen_brightness` setting does nothing on this TV, because TCL drives the backlight
  itself.

## Other brands (CVTE)

Tested on one Super General TV (CVTE board, Android 9). CVTE makes the boards in many budget TVs; Afnon
detects them by their hotkey service and each piece is skipped elsewhere:

- The firmware answers the remote's buttons itself (from `/vendor/menu_config_xml/hotkey.xml`), so the remote
  buttons service doesn't filter keys there (`FirmwareKeys.java`) and holding Volume keeps changing it.
- The firmware leaves Source to the app in front, so Home opens CVTE's source menu
  (`com.cvte.tv.globalui`) itself.
- Buttons wired to an app that can't be replaced (ESHARE opens EShare) can be pointed at another app with
  the `redirects` preference, e.g. `com.ecloud.eshare.server=com.droidlogic.miracast`. Empty by default.
- If Afnon guesses wrong about key filtering on some TV, the `key_filter` preference (`on`/`off`) forces it.
- `install.sh` grants location, which Android 9+ needs before Home can show the Wi-Fi name.

## Other brands (Xiaomi)

Tested on one Xiaomi Mi TV (MiTV-MOOQ0, Android TV 10, 1.8 GB RAM, MediaTek), after a debloat with
[cleanyourtv](https://github.com/Gathin23/cleanyourtv)'s list for that model. Home, the app list, favourites,
the screensaver and the remote buttons service run (its buttons are not checked with the remote yet), and `install.sh` makes Afnon Home there (it turns the stock
launcher off behind its safety switch). Notes:

- Xiaomi's TV Manager force-stops apps, and Android then switches the remote buttons service off. Home turns
  it back on.
- The firmware gives a few built-in apps a phone-style entry only (Clock, MediaTek's Netflix watcher, a
  disclaimer screen). Afnon leaves those out of its app list.
- The remote's Input button sends Source (`KEYCODE_TV_INPUT`, 178) and opens Afnon's Inputs panel, which
  starts with the TV channels.
- Holding Volume and the Audio Only screen-off have not been checked there yet.

## Project layout

```
app/src/main/java/tv/afnon/home/
  MainActivity        Home: clock, prayer row, favourites, radio pill and card, Inputs panel, focus map
  Inputs              The TV's sources for the Inputs panel, and its own inputs screen
  PrayerDayActivity   Today's prayers, Qibla dial, room direction
  AllAppsActivity     Every app; hold OK to arrange favourites or uninstall
  SettingsActivity    On-TV settings (prayer, reminders, radio, display, network, device)
  NowActivity         The call to prayer
  AfnonDream          Screensaver
  Mushaf              The Quran's verses for it (Tanzil's text, in assets/quran)
  PrayerWatch         Reminders, banner and the call, run inside the accessibility service
  RemoteKeys          Remote button mapping
  TclKeys             The same buttons through TCL's own remapping, so held keys still repeat
  Radio, RadioBars    Quran Radio player and its level bars
  ScreenOffActivity   Screen off while listening (TCL Audio Only, or a black fallback)
  Announce            The spoken reminder and «حان الآن موعد صلاة …»
  Wake, WakeReceiver  Turning the TV on from standby for the adhan (one alarm, for the next picked prayer)
  Updates             This fork's releases: the daily check, the two channels, the install on OK
  Fasts               The voluntary fasts it reminds of, and when
  DayTimesActivity    The day in detail: forbidden, chosen and necessity times, with their hadiths
  Clock, HomeOnWake   A TV clock that can't be right; opening Afnon when the TV turns on
  Live                The live player from Makkah and Madinah (only on the tcl-live branch)
  Screen              What the screens share: fonts, layout, the lists, the pause before a stray key counts
  PrayerDay, Prefs, Reminders, Adhans, Text, Tokens, Ui …
installer/            The phone app that installs and sets up Afnon over ADB (Finder, Adb, Tv, Setup, Personalise), and shows an LG TV's steps (Lg)
tools/setup-steps.txt What Afnon needs after install: one list for install.sh and the phone installer
tools/clean-catalog.tsv  The cleanup list, built weekly from cleanyourtv by tools/gen-clean-catalog.py
tools/pack-sounds.py  Packs the spoken lines for a release without changing a sample
tools/                install, restore, disable/enable, fetch-adhans, fetch-announce, screenshot
site/                 The website, with a preview of every screen (Astro)
afnon-mihrab/         The design: tokens.json (colours, sizes, timings) and the first drawings
docs/screenshots/     the images above, drawn by the app's own code on a PC
```

---

## Credits

- Afnon is [egyjs's](https://github.com/egyjs/afnon-android-tv-launcher). This fork follows it and adds to it.
- Prayer times: [adhan-java](https://github.com/batoulapps/adhan-java) (MIT) by Batoul Apps.
- Adhan recordings: [abodehq/Athan-MP3](https://github.com/abodehq/Athan-MP3). They are not in the
  source; `fetch-adhans.sh` downloads them, and the release APK includes them with this credit. If you
  hold the rights to a recording and want it removed, [open an issue](https://github.com/egyjs/afnon-android-tv-launcher/issues) in egyjs's repo.
- The spoken lines «حان الآن موعد صلاة …» and «أوشك وقت صلاة … على الانتهاء» in this fork's releases: Lutfi Khamis.
- Radio: إذاعة القرآن الكريم, Cairo; Holy Quran Radio, Nablus; Shabab FM; Qatar's, Oman's and Jordan's Quran radios;
  the Saudi Broadcasting Authority's Holy Quran Radio and Nida Al-Islam Radio; and
  [mp3quran.net](https://mp3quran.net)'s reciter channels, each via its own public stream. Afnon is not
  affiliated with any of them.
- Live from Makkah and Madinah: [Aloula](https://aloula.sba.sa), the Saudi Broadcasting Authority's platform. Afnon is not
  affiliated with it.
- The screensaver's verses: [Tanzil](https://tanzil.net) Quran text (CC BY 3.0), unchanged. Saheeh International's English
  translation isn't in this fork's releases or the source; `tools/fetch-translation.sh` downloads it from Tanzil for your own
  build (non-commercial use only).
- Fonts: [Amiri](https://github.com/aliftype/amiri), [Alexandria](https://fonts.google.com/specimen/Alexandria)
  and [Marcellus](https://fonts.google.com/specimen/Marcellus), all under the SIL Open Font Licence.
  See [THIRD_PARTY.md](THIRD_PARTY.md).
- Started from [cleanyourtv](https://github.com/Gathin23/cleanyourtv).

Contributions are welcome; see [CONTRIBUTING.md](CONTRIBUTING.md). Released under the
[MIT licence](LICENSE).
