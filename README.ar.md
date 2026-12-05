# RiftSense

**رفيق الاختيار في Wild Rift.**

[English](README.md) | [العربية](README.ar.md)

RiftSense تطبيق أندرويد مجاني ومفتوح المصدر لمساعدة لاعبي Wild Rift أثناء اختيار الأبطال: توصيات الاختيار، مواجهات الأبطال، البناءات، الرونات، ترتيب المهارات، وتقييم تشكيلة الفريق. يعمل دون اتصال بعد أول تثبيت.

> RiftSense was created under Riot Games' "Legal Jibber Jabber" policy using assets owned by Riot Games. Riot Games does not endorse or sponsor this project.
>
> أُنشئ RiftSense ضمن سياسة Riot Games «Legal Jibber Jabber» باستخدام أصول مملوكة لـ Riot Games. لا تدعم Riot Games هذا المشروع ولا ترعاه. هذا مشروع معجبين غير رسمي.

## التثبيت

نزّل أحدث APK موقّع من [إصدارات GitHub](https://github.com/muev-d-between/riftsense/releases/latest)، ثم:

1. افتح ملف APK على هاتف أندرويد 8.0 أو أحدث.
2. إذا طلب أندرويد ذلك، اسمح للمتصفح أو مدير الملفات بتثبيت التطبيقات غير المعروفة.
3. ثبّت التطبيق وافتحه؛ تعمل البيانات المدمجة دون إنترنت.
4. اتبع إعداد التراكب فقط إذا أردت فقاعة الملعب فوق اللعبة.

تتضمن صفحة الإصدار ملف تحقق SHA-256. يتحقق التطبيق من التحديثات مرة واحدة يوميًا كحد أقصى، ولا يثبّت أي تحديث تلقائيًا.

## أبرز الميزات

- **محلل الاختيار:** خمسة أدوار لكل فريق، عشرة حظر، أفضل خمسة اختيارات مباشرة، مواجهات، تقرير تشكيلة، وتقدير متوازن للاختيار.
- **الأبطال:** جميع الأبطال الـ143 مع بحث عربي وإنجليزي، بناءات لكل دور، رونات، تعويذات، ترتيب مهارات، مواجهات، وقوائم S+ إلى D.
- **التراكب:** فقاعة قابلة للسحب ولوحة Draft / Picks / Build / Matchup فوق اللعبة، مع بلاطة إعدادات سريعة وخطوات صلاحيات واضحة.
- **الإعدادات:** اللغة (النظام/الإنجليزية/العربية)، الدور الأساسي، مفضلة الأبطال، حجم الفقاعة وشفافيتها، تحديث البيانات (تلقائي/Wi-Fi فقط/يدوي)، ومسح البيانات.
- **المسح المباشر:** يقرأ أسماء الأبطال من شاشة الاختيار على الجهاز بعد موافقتك على مشاركة الشاشة، ويملأ الخانات الفارغة فقط. يمكنك تصحيح أي خانة يدويًا، واللقطات لا تُرفع ولا تُحفظ.
- **الخصوصية:** لا حساب، لا تحليلات، لا إعلانات، لا Google Play Services، ولا قراءة لذاكرة اللعبة أو مدخلاتها. سجل الأعطال يبقى داخل تخزين التطبيق الخاص حتى تختار نسخه أو الإبلاغ عنه.
- **العمل دون اتصال:** لقطة البيانات المدمجة تعمل بلا شبكة، وكل تحديث يتحقق من SHA-256 لكل ملف ويُثبّت بشكل ذري.

## لقطات

| الإعدادات | التراكب فوق لعبة تجريبية |
|---|---|
| ![الإعدادات](docs/screenshots/p6/device_settings_ar.png) | ![التراكب](docs/screenshots/overlay/device_fakegame_bubble.png) |

| محلل الاختيار | قائمة التصنيف |
|---|---|
| ![محلل الاختيار](docs/screenshots/p4/p4_draft_results_en.png) | ![قائمة التصنيف](docs/screenshots/p2/p2_tier_list_en.png) |

## البناء

```bash
cd android
./gradlew lint testDebugUnitTest verifyRoborazziDebug :core:engine:jacocoTestCoverageVerification assembleDebug
```

يتطلب JDK 17+، وAndroid SDK Platform 37.2، وBuild-Tools 37.0.0. راجع [README.md](README.md) للتفاصيل الكاملة وبناء الإصدار الموقّع.

### بناء إصدار موقّع

```bash
cd android
RIFTSENSE_KEYSTORE_FILE=/path/to/riftsense-release.jks \
RIFTSENSE_STORE_PASSWORD=... \
RIFTSENSE_KEY_ALIAS=riftsense \
RIFTSENSE_KEY_PASSWORD=... \
./gradlew assembleRelease -PVERSION_NAME=1.0.0 -PVERSION_CODE=42
```

لا تُضف مفتاح التوقيع أو كلماته إلى المستودع. خطوات المالك في [docs/OWNER_SETUP.md](docs/OWNER_SETUP.md).

## البيانات والتراخيص

- كود التطبيق تحت [رخصة MIT](LICENSE).
- بيانات المجتمع في `data/` تحت [CC BY-SA 4.0](data/LICENSE).
- تُضمّن صور رؤوس الأبطال فقط، مولّدة من واجهة Wild Rift الصينية وحجمها 128px WebP. لا تُضمّن صور الأغراض أو الرونات. أصول Riot Games / Tencent تُستخدم في مشروع معجبين مجاني غير تجاري فقط.
- أسماء Riot Games وشخصياتها وأصولها مملوكة لـ Riot Games.

## المساهمة

اقرأ [CONTRIBUTING.md](CONTRIBUTING.md) قبل تغيير الكود، و[CONTRIBUTING-DATA.md](CONTRIBUTING-DATA.md) قبل تصحيح البيانات. تُستخدم قوالب GitHub للمشاكل وطلبات السحب، ويتبع المشاركون [مدونة السلوك](CODE_OF_CONDUCT.md).

## الخصوصية

لا يحتاج RiftSense إلى حساب ولا يجمع بيانات شخصية. يقتصر الاتصال على تنزيل البيانات وفتح بلاغ GitHub باختيارك. اقرأ [سياسة الخصوصية](PRIVACY.md) كاملة.

## إخلاء المسؤولية

هذا مشروع معجبين غير رسمي. راجع [إشعار مشروع المعجبين](docs/RIOT_DISCLAIMER.md). RiftSense غير مرتبط بـ Riot Games ولا مدعوم منها.
