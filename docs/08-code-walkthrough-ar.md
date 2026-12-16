# شرح الكود — TESTFORGE MVP

الشرح ده مرتبط بالنسخة الحالية الموجودة على `main`: Java 21 + JavaFX + JDBC + SQLite. افتح الملفات بالترتيب التالي:

## 1. نقطة تشغيل التطبيق والواجهات
- `app/TestForgeApplication.java`: يشغّل JavaFX، ينفّذ تهيئة قاعدة البيانات، يحمل FXML، وينتقل بين شاشة الدخول ومساحة العمل.
- `controller/LoginController.java`: يستقبل بيانات تسجيل الدخول أو إنشاء أول Admin ويستدعي `AuthService`.
- `controller/WorkspaceController.java`: ينشئ تبويبات مساحة العمل، ويبني محتوى الصفحات ويقرأ مدخلات المستخدم ويحدّث الجداول.

الصفحات الحالية هي Dashboard وProjects وUsers & Access (للـAdmin) وRequirements وTest Cases وTest Runs & Execution وDefects وReports. أغلب محتوى التبويبات يُبنى داخل `WorkspaceController` برمجيًا، وليس لكل صفحة Controller وFXML مستقلان.

## 2. الاتصال وقاعدة البيانات
- `config/DatabaseConfig.java`: هو مصنع الاتصالات المركزي؛ يحدد مسار SQLite ويعيد اتصالًا بقاعدة البيانات نفسها لكل DAO.
- `config/DatabaseInitializer.java`: يقرأ `/database/schema-sqlite.sql` وينشئ الجداول والفهارس والـViews عند تشغيل البرنامج.
- `src/main/resources/database/schema-sqlite.sql`: ده ملف الـSchema الفعلي المستخدم في التطبيق.
- مجلد `dao`: يحتوي SQL وPreparedStatement وعمليات JDBC.

المسار الافتراضي لملف قاعدة البيانات هو:

```text
~/.testforge/testforge.db
```

على Windows بيكون عادةً:

```text
C:\Users\<your-user>\.testforge\testforge.db
```

تقدر تغيّر المسار من متغير البيئة `TESTFORGE_DB_URL` أو JVM property باسم `testforge.db.url` أو من `db.url` داخل `~/.testforge/config.properties`. لازم رابط JDBC يبدأ بـ`jdbc:sqlite:`.

كل الـDAOs بتستخدم `DatabaseConfig.getConnection()`، فكل الصفحات بتقرأ وتكتب في نفس ملف SQLite. مفيش Database منفصلة لكل صفحة، ومش محتاج تشغّل MySQL أو XAMPP.

**مهم:** ملف MySQL 8 القديم محفوظ في `archive/database-mysql8-legacy.sql` وملف SQL Server القديم محفوظ في `archive/database-sqlserver.sql`. الاتنين للأرشيف فقط، ومش بيتم تشغيلهم مع النسخة الحالية. بيانات MySQL القديمة مش بتتنقل تلقائيًا إلى SQLite.

## 3. قواعد العمل
- `service/AuthService.java`: إنشاء أول Admin والتحقق من بيانات تسجيل الدخول.
- `service/WorkspaceService.java`: التحقق من المدخلات وصلاحيات Admin وأدوار المشروع وربط السجلات داخل نفس المشروع.
- `service/DefectWorkflow.java`: يحدد الانتقالات المسموح بها لحالة العيب.
- `util/PasswordHasher.java`: اشتقاق والتحقق من PBKDF2-HMAC-SHA256.
- `model`: نماذج البيانات التي تنتقل بين طبقات التطبيق.
- `dao`: تنفيذ عمليات الحفظ والقراءة والتحديث من قاعدة البيانات.

## 4. هياكل البيانات
- `DoublyLinkedList`: بنية لمسودة ترتيب خطوات الاختبار.
- `BinaryHeap`: يختار حالات الاختبار ذات الأولوية الأعلى أولًا.
- `CircularQueue`: يحافظ على ترتيب FIFO للجدولة.
- `HashTable`: يبحث عن Test Case بواسطة ID أثناء إعداد التشغيل.
- `Stack`: بنية LIFO مستقلة مختبرة، ومهيأة لتاريخ التراجع عن تعديل الخطوات في تطوير لاحق.

راجع الاختبارات الموجودة في `src/test/java/com/testforge/datastructure` لفهم الحالات الطبيعية والحدّية لكل بنية.

## 5. البناء والتشغيل والاختبارات

يتطلب المشروع JDK 21 وMaven. من مجلد المشروع شغّل:

```bash
mvn clean verify
mvn javafx:run
```

اختبارات الـJUnit واختبار تكامل SQLite موجودة تحت `src/test/java`. اختبار التكامل بيستخدم ملف SQLite مؤقتًا، وبيختبر الحفظ والربط والتقارير وسلامة الـForeign Keys. ده لا يغني عن تشغيل الواجهة واختبارها يدويًا على جهاز Windows المستهدف.

## 6. حدود النسخة الحالية
- شاشة إنشاء Test Case بتسمح بإدخال خطوة أولى واحدة؛ محرر الخطوات المتعددة وإعادة ترتيبها تطوير لاحق.
- فيه عمليات تعديل وحذف غير مكتملة لبعض الكيانات.
- التعليقات على العيوب ممكن إضافتها، لكن مفيش شاشة مخصصة لعرض تاريخ التعليقات.
- التقارير الحالية بتعرض ملخص التنفيذ، ومفيش تصدير PDF/Excel.
- عمليات JDBC الحالية بتتنفذ بشكل متزامن من معالجات واجهة JavaFX؛ نقلها إلى Background Tasks مطلوب لتجنب تجميد الواجهة أثناء العمليات البطيئة.
- مفيش Automated UI Acceptance Tests حاليًا.

دي حدود موثقة عشان مايتفهمش إن كل وظائف المنتج النهائية اتنفذت بالفعل.
