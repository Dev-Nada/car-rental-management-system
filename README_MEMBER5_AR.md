# تسليم Member 5 — Reporting Module

هذه الحزمة تحتوي على ملفات Member 5 فقط، مع Test Data في مسار `data/` المطابق للمسارات التي تستخدمها Repositories في المشروع.

## هيكل التسليم والمسارات

```text
Member5_Final_Submission/
├── src/
│   ├── model/
│   │   ├── RentalReport.java
│   │   ├── VehicleReport.java
│   │   └── RevenueReport.java
│   ├── service/
│   │   └── ReportService.java
│   └── ui/
│       └── ReportsPanel.java
├── data/
│   ├── users.txt
│   ├── vehicles.txt
│   ├── vehicle_types.txt
│   └── rentals.txt
├── tests/
│   └── ReportServiceTest.java
└── README_MEMBER5_AR.md
```

## وظيفة الملفات

- `src/model/RentalReport.java`: بيانات السطر المعروض في تقرير الإيجارات.
- `src/model/VehicleReport.java`: بيانات السطر المعروض في تقرير العربيات.
- `src/model/RevenueReport.java`: ملخص الإيرادات والفترة وعدد الإيجارات المكتملة.
- `src/service/ReportService.java`: فلترة الإيجارات حسب التاريخ والعميل والعربية، وتجهيز تقرير العربيات وحساب الإيرادات.
- `src/ui/ReportsPanel.java`: واجهة التقارير بثلاثة Tabs.
- `data/`: بيانات اختبار: 5 مستخدمين و10 عربيات و10 إيجارات، بالإضافة إلى نوعي عربيات.
- `tests/ReportServiceTest.java`: اختبار مستقل لمنطق التقارير.

## ملاحظات عن مسارات البيانات

المشروع يستخدم `data/` من جذر التشغيل:
- `UserRepository` يقرأ `data/users.txt`.
- `VehicleRepository` يقرأ `data/vehicles.txt` و`data/vehicle_types.txt`.
- `RentalRepository` يقرأ `data/rentals.txt`.

لذلك يجب أن يكون مجلد `data` بجانب مجلد `src`، وليس داخل `src` أو داخل `test-data`.

**تنبيه:** ملفات `data/` هنا بيانات تجريبية للتسليم والاختبار. لا تنسخيها فوق بيانات المشروع الفعلية إلا بعد أخذ نسخة احتياطية وموافقة الفريق، لأنها تستبدل سجلات البيانات عند تشغيل المشروع من نفس مجلد العمل.

## اختبار منطق التقارير

من جذر المشروع، بعد دمج مجلد `src` ووجود مجلد `data`:

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem src/model,src/repository,src/service -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
javac -encoding UTF-8 -cp out -d out tests/ReportServiceTest.java
java -cp out ReportServiceTest
```

النتيجة المتوقعة:

```text
ALL REPORT TESTS PASSED
Rentals: 10 | Customer 101: 4 | V01: 1 | Date range: 3
Completed rentals: 5 | Revenue: 15600.0
```

تم التحقق من Compile لملفات `model` و`repository` و`service` مع ملفات Member 5، وكذلك `ReportsPanel.java`، وتم تشغيل `ReportServiceTest` بنجاح على البيانات المرفقة.

## دمج الواجهة

`ReportsPanel` يستقبل `ReportService` في الـconstructor:

```java
new ReportsPanel(reportService)
```

عضو الدمج (Member 6) يضيف الـPanel إلى Admin Dashboard ويجهز الـRepositories ويربطها بالخدمات. هذه الحزمة لا تحتوي على نسخ معدلة من `Main.java` أو `LoginFrame.java` أو `AdminDashboard.java` حتى لا تستبدل ملفات أعضاء آخرين.

## ملاحظات متعلقة بالـRepository الأصلي

في النسخة الأصلية التي تم فحصها، يوجد عدم تطابق بين `RentalFrame.java` واسم الـpublic class داخله، كما توجد استدعاءات Constructors في `LoginFrame.java` لا تطابق Constructors الموجودة في `EmployeeDashboard` و`CustomerDashboard`. هذه أخطاء سابقة خارج ملفات Member 5، وتحتاج مراجعة أصحابها قبل Compile المشروع الكامل.

## افتراضات التقرير

- فلترة التاريخ تعتمد `startDate`، والحدّان مشمولان.
- الإيرادات تجمع `totalCost` للإيجارات `Completed` فقط، بشرط وقوع `startDate` داخل الفترة المختارة. يلزم تأكيد اعتماد `startDate` كمرجع للفترة مع الفريق/المشرف.
- حالة `Maintenance` تظهر في التقرير باسم `Unavailable` دون تغيير الـenum الأصلي.
