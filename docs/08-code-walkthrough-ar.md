# شرح الكود — TESTFORGE MVP

الشرح ده مرتبط بالملفات الموجودة في نسخة JavaFX/JDBC الحالية، وليس وصفًا تخيليًا لملفات غير منفذة. افتح الملفات بالترتيب التالي:

## 1. نقطة تشغيل التطبيق والواجهات
- `app/TestForgeApplication.java`: يشغّل JavaFX، يحمل FXML، وينتقل بين شاشة الدخول ومساحة العمل.
- `controller/LoginController.java`: يستقبل بيانات تسجيل الدخول أو إنشاء أول Admin ويستدعي AuthService.
- `controller/WorkspaceController.java`: ينشئ التبويبات، يقرأ مدخلات المستخدم ويحدّث الجداول.

## 2. الاتصال وقواعد البيانات
- `config/DatabaseConfig.java`: يقرأ إعدادات JDBC من متغيرات البيئة أو `~/.testforge/config.properties`.
- مجلد `dao`: يحتوي SQL وPreparedStatement وعمليات JDBC.
- `database/schema.sql`: ينشئ قاعدة `testforge` والجداول والـViews والـStored Procedure.

ابدأ بمراجعة `UserDAO` ثم `ProjectDAO`، وبعدها `RequirementDAO` و`TestCaseDAO` و`TestRunDAO` و`DefectDAO` و`ReportDAO`.

## 3. قواعد العمل
- `service/AuthService.java`: إنشاء أول Admin وتحقق بيانات تسجيل الدخول.
- `service/WorkspaceService.java`: التحقق من المدخلات، صلاحيات Admin وأدوار المشروع، وربط السجلات داخل نفس المشروع.
- `service/DefectWorkflow.java`: يحدد الانتقالات المسموح بها لحالة العيب.
- `util/PasswordHasher.java`: اشتقاق والتحقق من PBKDF2-HMAC-SHA256.

## 4. هياكل البيانات
- `DoublyLinkedList`: مسودة ترتيب خطوات الاختبار.
- `BinaryHeap`: يختار حالات الاختبار ذات الأولوية الأعلى أولًا.
- `CircularQueue`: يحافظ على ترتيب FIFO للجدولة.
- `HashTable`: يبحث عن Test Case بواسطة ID أثناء إعداد التشغيل.
- `Stack`: بنية LIFO مستقلة مختبرة، ومهيأة لتاريخ التراجع عن تعديل الخطوات في تطوير لاحق.

لكل بنية، راجع الاختبارات الموجودة في `src/test/java/com/testforge/datastructure` لفهم الحالات الطبيعية والحدّية.

## 5. طريقة شرح أي Class
لكل ملف جديد أو معدل، يجب أن يوضح الشرح:
1. مسؤولية الكلاس ومكانه في Architecture.
2. وظيفة كل import وfield مهم.
3. وظيفة كل constructor وmethod ومدخلاتها ومخرجاتها.
4. سبب اختيار الطريقة وتعقيدها عند وجود خوارزمية.
5. أثر حذف الجزء المهم أو تغييره.
6. حالات الاختبار المرتبطة به.

**ملاحظة تنفيذية:** شاشة إنشاء Test Case تحفظ حاليًا خطوة أولى واحدة في الواجهة. توسيع المحرر لإضافة وإعادة ترتيب عدة خطوات، وتغطية edit/delete لبقية الكيانات، من بنود التطوير التالية.
