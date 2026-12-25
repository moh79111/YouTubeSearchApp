# تطبيق البحث عن فيديوهات YouTube

تطبيق Android متكامل للبحث عن الفيديوهات باستخدام **YouTube Data API v3**، مُنجز كـ **Assignment 2** لمادة *Mobile App Development 2* (المدرّس: Ibrahim O. Kaware).

رابط المستودع: https://github.com/moh79111/YouTubeSearchApp

---

## 1. نظرة عامة

يتيح التطبيق للمستخدم كتابة كلمة بحث (أو الضغط على زر Search في لوحة المفاتيح) لعرض حتى **25 فيديو** داخل `RecyclerView` بسلاسة. تعرض كل بطاقة صورة مصغّرة (محمّلة ومخزّنة مؤقتاً بـ Glide)، عنوان الفيديو، وصفاً مختصراً، اسم القناة، وتاريخ النشر بصيغة مقروءة مثل `May 10, 2024`.

يدعم التطبيق أيضاً **الترتيب والفلترة (إضافات الدرجة الكاملة Extra Credit)**، ويعرض حالات التحميل والفراغ والأخطاء برسائل واضحة باللغة الإنجليزية. التصميم أصلي بألوان الأحمر والأبيض والرمادي الداكن (وليس نسخة من تطبيق YouTube الرسمي) ويتكيّف مع أحجام الشاشات المختلفة.

---

## 2. معلومات الواجب

| العنصر | التفاصيل |
| --- | --- |
| المادة | Mobile App Development 2 |
| الواجب | Assignment 2: YouTube Video Search App |
| المدرّس | Ibrahim O. Kaware |
| اللغة | Java |
| الواجهة | XML layouts، AndroidX، RecyclerView، CardView |
| الـ API | YouTube Data API v3 (`search.list`) |

---

## 3. المميزات

**المميزات الإلزامية**
- حقل `EditText` للبحث + زر **Search** + دعم زر Search/Enter في لوحة المفاتيح (`IME_ACTION_SEARCH`).
- استدعاء غير متزامن عبر Retrofit إلى `https://www.googleapis.com/youtube/v3/search` بالمعاملات:
  `part=snippet`, `type=video`, `q=<كلمة البحث>`, `maxResults=25`, `key=<المفتاح>` بالإضافة إلى `order` و`videoDuration`.
- `RecyclerView.Adapter` و`ViewHolder` مخصّصان ببطاقات `CardView` تعرض: العنوان (بفك كيانات HTML)، الوصف (معاينة من 3 أسطر)، تاريخ النشر، اسم القناة، والصورة المصغّرة مع صورة بديلة عند الفشل.
- `ProgressBar` أثناء الطلب ويُخفى عند الانتهاء بنجاح أو فشل.
- منع الطلبات المكررة/المتعارضة (إلغاء الطلب الجاري وتجاهل النقر أثناء التحميل).
- رسائل واضحة لكل الحالات: إدخال فارغ، لا يوجد إنترنت، فشل الشبكة، لا توجد نتائج، مفتاح مفقود أو غير صالح، تجاوز الحصة (quota)، واستجابة غير متوقعة.
- صلاحيات `INTERNET` و`ACCESS_NETWORK_STATE`.
- قراءة المفتاح من `local.properties` عبر `BuildConfig.YOUTUBE_API_KEY` — **غير مكتوب داخل الكود ولا يُرفع إلى GitHub**.
- الضغط على أي بطاقة يفتح الفيديو في تطبيق YouTube أو المتصفح (ميزة إضافية).

**إضافات الدرجة الكاملة (Extra Credit)**
- **Sort by** (`order`): Relevance (`relevance`)، View count (`viewCount`)، Rating (`rating`)، Upload date (`date`).
- **Duration** (`videoDuration`): أي مدة (محذوف)، Short (`short` أقل من 4 دقائق)، Medium (`medium` من 4 إلى 20 دقيقة)، Long (`long` أكثر من 20 دقيقة).
- القائمتان المنسدلتان (`Spinner`) تُحدّثان النتائج تلقائياً عند تغيير الاختيار إذا كان هناك نص بحث.

---

## 4. التقنيات المستخدمة

- **Java 17** (Android Gradle Plugin 9.4.1، Gradle 9.6.0)
- **AndroidX**: AppCompat 1.7.0، RecyclerView 1.3.1، CardView 1.0.0، ConstraintLayout 2.1.4
- **Material Components** 1.12.0
- **Retrofit** 2.11.0 + **converter-gson** 2.11.0 + **OkHttp** 4.12.0
- **Gson** 2.11.0
- **Glide** 4.16.0 (+ annotation processor)
- **YouTube Data API v3**

---

## 5. هيكل المشروع

```text
YouTubeSearchApp/
├── .gitignore                      # يستبعد local.properties وbuild و.cgradle والملفات الحساسة
├── README.md                       # هذا الملف
├── build.gradle / settings.gradle / gradle.properties
├── gradlew / gradlew.bat + gradle/wrapper/
├── local.properties                # محلي فقط (مستبعد): sdk.dir + YOUTUBE_API_KEY
└── app/
    ├── build.gradle                # الاعتماديات، إصدارات SDK، حقن المفتاح في BuildConfig
    └── src/main/
        ├── AndroidManifest.xml     # الصلاحيات + MainActivity
        ├── java/com/example/youtubevideosearch/
        │   ├── activities/MainActivity.java         # الواجهة، البحث، التحميل وحالات الخطأ
        │   ├── adapters/VideoAdapter.java           # البطاقات + Glide
        │   ├── models/                              # VideoItem، YouTubeSearchResponse، YouTubeErrorResponse
        │   ├── network/                             # YouTubeApiService، RetrofitClient
        │   └── utils/                               # NetworkUtils، DateFormatUtils، ApiErrorUtils
        └── res/
            ├── layout/             # activity_main.xml، item_video.xml
            ├── drawable/           # الأزرار، البدائل، الأيقونات
            ├── mipmap-anydpi*/     # أيقونة التطبيق
            └── values/             # colors.xml، strings.xml، themes.xml
```

---

## 6. التثبيت وإعداد مفتاح API

1. ثبّت **Android Studio** (Ladybug أو أحدث)، وتأكد من تثبيت **Android SDK Platform 37** و**Build-Tools 36.0.0** من *SDK Manager*.
2. افتح المجلد في Android Studio (**File → Open**) وانتظر انتهاء Gradle Sync.
3. في [Google Cloud Console](https://console.cloud.google.com/) فعّل **YouTube Data API v3** واحصل على المفتاح (أو استخدم مفتاح المدرّس).
4. في ملف `local.properties` بجذر المشروع أضف السطر (بدون علامات تنصيص):
   ```properties
   YOUTUBE_API_KEY=YOUR_API_KEY_HERE
   ```
   > يُقبل أيضاً الاسم القديم `youtube.api.key`. عادةً ما يضع Android Studio سطر `sdk.dir` تلقائياً.
5. اضغط **Sync Project with Gradle Files** أو أعد البناء ليُحدَّث `BuildConfig.YOUTUBE_API_KEY`.

> **تنبيه أمان:** `local.properties` مستبعد في `.gitignore`. لا تضع المفتاح في ملفات Java/XML ولا ترفعه إلى GitHub ولا ترفع ملف APK الذي يحتويه.

---

## 7. تشغيل التطبيق

- **من Android Studio:** اختر إيمولاتور أو جهازاً فعلياً (API 23 أو أحدث) متصلاً بالإنترنت، ثم اضغط **Run ▶**.
- **من سطر الأوامر (اختياري):**
  ```powershell
  .\gradlew.bat assembleDebug
  adb install -r app\build\outputs\apk\debug\app-debug.apk
  adb shell am start -n com.example.youtubevideosearch/.activities.MainActivity
  ```

**طريقة الاستخدام:** اكتب كلمة مثل `android development` واضغط **Search** (أو Enter) ← تصفّح النتائج واضغط على أي بطاقة لفتح الفيديو ← غيّر **Sort by** أو **Duration** لتصفية النتائج. جرّب أيضاً الإدخال الفارغ، كلمة غير مألوفة، أو وضع الطيران لرؤية رسائل الأخطاء.

---

## 8. الصور

لقطات من الإيمولاتور `Pixel_9` (Android 15 / API 35) داخل مجلد [`docs/screenshots/`](docs/screenshots/):

| الحالة | الصورة |
| --- | --- |
| الشاشة الابتدائية | `01-welcome.png` |
| نتائج البحث (`android development`) | `02-results.png` |
| إدخال فارغ | `03-empty-input.png` |
| مفتاح API مفقود | `04-api-key-error.png` |
| لا يوجد إنترنت | `05-no-internet.png` |
| قوائم الترتيب والفلترة | `06-sort-filter.png` |
| مفتاح API غير صالح (HTTP 400) | `07-invalid-key-error.png` |
| لا توجد نتائج | `08-no-results.png` |

---

## 9. الاختبارات

**البناء والاختبارات المحلية (نُفّذت):** `clean assembleDebug assembleRelease lintDebug testDebugUnitTest` — نجحت جميعها بـ 0 أخطاء (6 اختبارات JUnit، و12 تحذيراً بسيطاً من Lint).

**السيناريوهات السبعة على الإيمولاتور (بمفتاح المدرّس):**
1. بحث ناجح: عرض بطاقات بالعناوين والأوصاف والقنوات والتواريخ والصور المصغّرة.
2. التمرير بين النتائج وفتح بطاقة يطلق تطبيق YouTube.
3. الإدخال الفارغ: رسالة تحقق قبل أي طلب شبكة.
4. لا توجد نتائج لكلمة غير مألوفة.
5. لا يوجد إنترنت (وضع الطيران) + مفتاح مفقود + مفتاح غير صالح (استجابة HTTP 400 حقيقية من YouTube).
6. معالجة أخطاء API (`quotaExceeded`، المفتاح غير الصالح، 400/401/403/404/429/5xx، الاستجابة غير المتوقعة).
7. الترتيب (`View count`) والفلترة (`Short`) يُحدّثان النتائج تلقائياً بالمعاملات الصحيحة.

لم تظهر أي أخطاء قاتلة (crashes) في `logcat`.

---

## 10. روابط التسليم

- **GitHub:** https://github.com/moh79111/YouTubeSearchApp
- **فيديو الشرح (Google Drive):** أضف الرابط هنا بعد رفع الفيديو ومشاركته بصلاحية *Anyone with the link → Viewer*.
