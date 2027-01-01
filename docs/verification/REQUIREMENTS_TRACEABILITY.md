# ردیابی نیازمندی‌های مدیریت کارهای روزانه

مبنای تطبیق، صفحه‌های ۲ تا ۵ صورت میان‌ترم عملی فردی درس اصول طراحی نرم‌افزار، `ToDo(1).pdf` و کد [نسخهٔ بررسی‌شده](https://github.com/sooofi2004/AUT_TODO/commit/f28930924d5cb47c1d197d602919210582d94249) است. پیوندهای نسبی این سند از پوشهٔ `docs/verification` در بستهٔ کامل باز می‌شوند.

## معیارهای کارکردی

هر ردیف به شکل فصل دوم [گزارش](../report/AUT_TODO_Report_40113017.pdf) پیوند دارد. شمارهٔ بخش فصل دوم یک واحد بیشتر از شمارهٔ داستان است. بخش‌های ۳٫۶ و ۳٫۷ تقسیم مسئولیت و بخش ۵٫۱ نتایج را به تفکیک همین ردیف‌ها نشان می‌دهند. [راهنمای مسیرها](../domain-stories/manifest.md) شامل شرط، کنش، گیرنده، نتیجه و شکل مستقل هر حالت است.

**قاعدهٔ مشترک صفحهٔ ۲** ــ در تمام ردیف‌های ۴ تا ۱۲، نبود نشست درخواست را متوقف می‌کند. کاربر فقط داده‌های خودش را می‌بیند. ورودی نامعتبر برای شناسه، شناسهٔ ناموجود و شناسهٔ متعلق به دیگران پیام «مورد یافت نشد» می‌گیرند. رد یک عملیات نباید بخشی از آن را ثبت کند. آزمون‌های `accounts`، `isolation`، `accountBoundary` و `foreign_ids` این مرز را در سطح سرویس و ترمینال می‌سنجند. خطای دسترسی به مخزن پیام مجزا دارد.

| داستان و صفحهٔ صورت | معیارهای پذیرش و نتیجهٔ بررسی | مسیرهای جدا | وضعیت |
|---|---|---:|---|
| [US01 ثبت‌نام](../domain-stories/story-01.pdf) ص ۲ | نام و رمز لازم‌اند. نام پس از حذف فاصله‌های دو سر یکتاست. رمز خالی یا کوتاه‌تر از ۸ نویسه رد می‌شود. حساب حاوی نمک و هش است. مسیر ساخت حساب و نوع فیلد ذخیره‌شده نیز بازبینی شد. | ۱۰ | تأیید |
| [US02 ورود](../domain-stories/story-02.pdf) ص ۲ | فقط زوج نام و رمز درست نشست می‌سازد. نام ناشناخته یا رمز اشتباه پیام خطا می‌دهد و مهمان می‌ماند. | ۷ | تأیید |
| [US03 خروج](../domain-stories/story-03.pdf) ص ۲ | نشست بسته می‌شود. هر ۹ فرمان شخصی پیش از ورود دوباره رد می‌شود. داده‌های حساب در همان اجرا باقی می‌مانند. | ۳ | تأیید |
| [US04 ساخت فهرست](../domain-stories/story-04.pdf) ص ۳ | نام پس از حذف فاصله‌های دو سر ۱ تا ۴۰ نویسه دارد. تکرار نام برای یک مالک رد و برای مالک دیگر پذیرفته می‌شود. | ۸ | تأیید |
| [US05 نمایش فهرست‌ها](../domain-stories/story-05.pdf) ص ۳ | هر ردیف شامل شناسه، نام و شمار کارهای باز است. فهرست خالی عدد صفر دارد. حساب فاقد فهرست پیام جداگانه می‌گیرد. | ۶ | تأیید |
| [US06 حذف فهرست](../domain-stories/story-06.pdf) ص ۳ | فقط فهرست بدون کار حذف می‌شود. حتی یک کار بسته مانع حذف است و علت رد نمایش داده می‌شود. | ۱۰ | تأیید |
| [US07 افزودن کار](../domain-stories/story-07.pdf) ص ۳ | فهرست متعلق به کاربر، شناسهٔ یکتا در همهٔ فهرست‌ها، عنوان ۱ تا ۸۰ نویسه پس از حذف فاصله‌های دو سر، مجاز بودن تکرار عنوان، اولویت کم، متوسط یا زیاد، مهلت اختیاری میلادی معتبر از امروز به بعد و وضعیت اولیهٔ باز بررسی شدند. | ۱۶ | تأیید |
| [US08 مشاهدهٔ کارها](../domain-stories/story-08.pdf) ص ۴ | شناسه، عنوان، اولویت، مهلت و وضعیت نمایش داده می‌شوند. نبود تاریخ به شکل «بدون مهلت» و فهرست خالی با پیام نمایش داده می‌شود. | ۹ | تأیید |
| [US09 ویرایش](../domain-stories/story-09.pdf) ص ۴ | فقط کار باز قابل ویرایش است. قواعد داستان ۷ برای مقادیر جدید برقرارند. Enter هر مقدار قبلی را حفظ می‌کند، `-` مهلت را برمی‌دارد و خطای یک فیلد کل تغییر را رد می‌کند. | ۱۸ | تأیید |
| [US10 تغییر وضعیت](../domain-stories/story-10.pdf) ص ۴ | تغییر در هر دو جهت مجاز است. تکرار هر دو وضعیت رد شد. در داستان ۵، شمار کارهای باز در چرخهٔ آزمایش از ۳ به ۲ و سپس به ۳ رسید. | ۱۲ | تأیید |
| [US11 حذف کار](../domain-stories/story-11.pdf) ص ۴ | پس از نمایش کار، تأیید گرفته می‌شود. حذف کار باز و بسته با تأیید امکان‌پذیر است. لغو، پاسخ مبهم یا قطع ورودی کار را حفظ می‌کند. | ۱۱ | تأیید |
| [US12 عقب‌افتاده‌ها](../domain-stories/story-12.pdf) ص ۴ | فقط کار باز با تاریخ مشخص پیش از امروز از همهٔ فهرست‌های مالک همراه نام فهرست نمایش داده می‌شود. ترتیب صعودی مهلت و سپس شناسه در تساوی، خروجی ۵، ۶، ۷ را در آزمون جاوا داد. | ۹ | تأیید |

## پیوند کد، آزمون و شواهد

نشانهٔ A به [AcceptanceTest](../../src/test/java/ir/aut/todo/AcceptanceTest.java)، R به [RepositoryTest](../../src/test/java/ir/aut/todo/RepositoryTest.java) و G به [RegressionTest](../../src/test/java/ir/aut/todo/RegressionTest.java) مربوط است. `A.terminal` در همهٔ ردیف‌ها اجرا می‌شود. عدد ستون آخر شمار بررسی‌های A در [خروجی جاوای ۱۷](runtime/jdk-17-en_US.txt) و [خروجی جاوای ۲۱](runtime/jdk-21-fa_IR.txt) برای همان شمارهٔ داستان است. نام‌های ستون آخر به دسته‌های ثبت‌شده در [اجرای مستقل](independent/jdk-21.txt) اشاره دارند. تعداد مسیرهای ترسیم‌شده با تعداد آزمون‌های پویا یکی نیست.

| ردیف | [رابط](../../src/main/java/ir/aut/todo/cli/TodoCli.java)، سرویس و دامنه | دسترسی به داده | آزمون‌های مرتبط | مدل، بخش تکمیلی گزارش | نتیجه و شاهد |
|---|---|---|---|---|---|
| US01 | `dispatch → AuthService.register → Text.username → User.register → PasswordHash.create` | `UserRepository.find/add` | `A.accounts, R.users, R.readFailure` | [مدل](../uml/model.pdf) ۴٫۱ | ۱۰، `register, duplicate` |
| US02 | `dispatch → AuthService.login → User.accepts → PasswordHash.matches → Session.open` | `UserRepository.find` | `A.accounts, G.textAndDates, R.readFailure` | [سرویس](../uml/classes.pdf) ۴٫۱ | ۹، `bad-login, login` |
| US03 | `dispatch → AuthService.logout → Session.requireUser/close` | بستن نشست در حافظه | `A.accounts, G.accountBoundary` | [اشیا](../uml/objects.pdf) ۱٫۲ | ۱۴، `guest, logout` |
| US04 | `dispatch → ListService.create → ListName` | `ListRepository.byOwner/create` | `A.listRules, A.isolation, R.lists` | [مدل](../uml/model.pdf) ۱٫۴ | ۱۱، `new-list, duplicate-list` |
| US05 | `showLists → ListService.summaries → Summary` | `byOwner, TaskLookup.byList` | `A.listRules, A.isolation, A.remaining, R.failedUpdate` | [سرویس](../uml/classes.pdf) ۴٫۵ | ۷، `no-lists, fixed/counts` |
| US06 | `dispatch → ListService.delete/get` | `findOwned, byList, ListRepository.delete` | `A.listRules, A.taskRules, A.isolation, R.failedUpdate` | [مخزن](../uml/repositories.pdf) ۵٫۴ | ۱۱، `completed-blocks-delete, remove-list` |
| US07 | `add → ListService.get → TaskService.add/owned/deadline → Title, Priority.parse` | `findOwned, TaskRepository.create` | `A.taskRules, A.isolation, R.tasks, G.textAndDates` | [مدل](../uml/model.pdf) ۱٫۴، ۵٫۳ | ۲۴، `add, invalid-date, invalid-priority, past` |
| US08 | `showTasks → TaskService.list/owned → show` | `findOwned, byList` | `A.taskRules, A.isolation, G.locales, R.interruptedPrompts` | [اشیا](../uml/objects.pdf) ۲٫۱۵ | ۷، `fixed/tasks, foreign` |
| US09 | `edit/change → TaskService.get/edit/deadline → Task.revise` | `find, findOwned, replace` | `A.taskRules, A.isolation, G.editAndDelete, R.failedUpdate, R.interruptedPrompts` | [فعالیت](../uml/activity.pdf)، [مهلت](../uml/deadline.pdf)، [توالی](../uml/sequence.pdf) ۴٫۲ تا ۴٫۴ | ۱۸، `atomic-reject, closed-edit, edit` |
| US10 | `changeStatus → TaskService.mark → Task.mark` و بعد `ListService.summaries` | `find, findOwned, replace, byList` | `A.taskRules, A.remaining, A.isolation, R.failedUpdate` | [مدل](../uml/model.pdf) ۴٫۵ | ۱۱، `repeat, transition, random/counts` |
| US11 | `delete → TaskService.get/delete` | `find, findOwned, TaskRepository.delete` فقط پس از تأیید | `A.taskRules, A.isolation, R.interruptedPrompts, G.editAndDelete` | [سرویس](../uml/classes.pdf) ۵٫۴ | ۱۰، `cancel, delete` |
| US12 | `showOverdue → TaskService.overdue → Task.overdueOn` و مرتب‌سازی | `byOwner, byList` | `A.deadlines, G.textAndDates, R.failedUpdate` | [مدل](../uml/model.pdf) ۴٫۵، ۵٫۳ | ۱۱، `fixed/overdue, random/overdue` |

برای خواندن پیاده‌سازی‌ها، [سرویس حساب](../../src/main/java/ir/aut/todo/service/AuthService.java)، [سرویس فهرست](../../src/main/java/ir/aut/todo/service/ListService.java)، [سرویس کار](../../src/main/java/ir/aut/todo/service/TaskService.java)، [دامنه](../../src/main/java/ir/aut/todo/domain/) و [مخزن‌ها](../../src/main/java/ir/aut/todo/repository/) را ببینید. مدل [پایتون](independent/terminal_check.py) در `fixed_cases` و `foreign_ids` ورودی‌های مرزی را می‌سنجد و در `random_cases` نتیجهٔ هر عمل را با خواندن دوبارهٔ داده‌ها در `snapshot` کنترل می‌کند.

## مراحل اجرایی صفحهٔ ۵

| مرحله | الزام و روش احراز | شواهد و ارجاع به گزارش | وضعیت |
|---|---|---|---|
| ۱ الف | نقش، شیء کاری، فعالیت شماره‌دار و مسیر جایگزین مستقل برای هر داستان | [۱۲ شکل و ۱۱۹ مسیر](../domain-stories/manifest.md)، فصل ۲ | تأیید |
| ۱ ب | موجودیت، شیء مقداری، فیلد، امضای عملیات، رابطه و تعدد | [مدل](../uml/model.pdf) و [نمونهٔ اشیا](../uml/objects.pdf)، بخش‌های ۲٫۱، ۲٫۱۴ و ۲٫۱۵ | تأیید |
| ۲ | ثبت نسخهٔ اولیه با جاوا، خط فرمان، حافظه و جدایی مدل، سرویس، رابط و راه‌اندازی | [نسخهٔ اولیه](https://github.com/sooofi2004/AUT_TODO/tree/93dfcca9bf360de106b994fd0e0819a1bf18e5b6)، [اجرای اولیه](comparison/initial.tests.txt)، ۳٫۱ | تأیید |
| ۳ الف | لایه‌ها و مسئولیت هر داستان، محدودیت دسترسی CLI و تزریق واسط‌ها | جدول کد بالا، [نقطهٔ ساخت](../../src/main/java/ir/aut/todo/Main.java)، [نمای یکپارچه](../uml/integrated.pdf)، ۳٫۱ تا ۳٫۷ | تأیید |
| ۳ ب | پنج اصل طراحی، قرارداد همهٔ متدهای مخزن، پیاده‌سازی حافظه، تفکیک جست‌وجوی خالی از شکست | [واسط‌ها و حافظه](../uml/repositories.pdf)، [آزمون قراردادها](../../src/test/java/ir/aut/todo/RepositoryTest.java)، ۳٫۲، ۳٫۸ و ۵٫۴ | تأیید |
| ۳ ج | مقایسهٔ پیش و پس از بازطراحی در هر ۱۲ داستان و بررسی تغییرات بعدی | [اجرای لایه‌ای](comparison/layered.tests.txt)، [اجرای نهایی](comparison/final.tests.txt)، [مقایسه‌های بایتی](comparison/comparison.txt)، ۵٫۱ تا ۵٫۳ | تأیید در سناریوهای اجراشده |
| ۴ | کلاس، شیء و فعالیت در ردیف‌های بالا، [کامپوننت](../uml/components.pdf)، [استقرار](../uml/deployment.pdf) و [توالی امتیازی](../uml/sequence.pdf) | [منابع قابل ویرایش و PDF](../uml/)، ۳٫۹، ۳٫۱۰ و ۴٫۲ تا ۴٫۴ | تأیید، شامل بخش امتیازی |
| ۵ الف | مخزن شخصی، انشعاب توسعه از شاخهٔ اصلی، شاخه‌های مرحله‌ای و ادغام با PR تا شاخهٔ اصلی | [شاخه‌ها](git/branches.tsv)، [هشت درخواست](git/pulls.json)، [نتیجهٔ بررسی](git/audit.txt)، پیوست الف | تأیید برای کد منتشرشده |
| ۵ ب | تغییرات مرحله‌ای، عنوان انگلیسی امری با پیشوند مجاز و سقف ۷۲ نویسه | [هر ۲۲ عنوان با والد و طول](git/commits.tsv)، بیشترین طول ۶۹ | تأیید |
| ۶ الف | کد، آزمون، حذف فایل‌های اضافی، راهنما و ساختار | [کد و آزمون](../../src/)، [قواعد نادیده‌گیری](../../.gitignore)، [راهنما](../../README.md)، [اجرا](../../todo)، پیوست ب | در بسته و مخزن، راهنمای محلی مفصل‌تر است |
| ۶ ب | گزارش شامل مشخصات دانشجو و پیوند مخزن، نمودارها، تصمیم‌ها و مقایسهٔ رفتار، به همراه اصل فایل‌های نمودار | [گزارش](../report/AUT_TODO_Report_40113017.pdf)، [منبع](../report/latex/)، دو پوشهٔ شکل‌ها | در بسته کامل است، انتشار عمومی معوق است |
| ۶ ج | تحویل گزارش و پیوند مخزن در کورسز | [مخزن](https://github.com/sooofi2004/AUT_TODO) و PDF آماده‌اند | ارسال نشده است |

## مستندات طراحی و مرز آزمون

- **مسئولیت واحد** در حذف کار، رابط پاسخ را می‌خواند، سرویس مالکیت و تأیید را می‌سنجد و `MemoryTasks.delete` رکورد را حذف می‌کند.
- **باز و بسته** با پیاده‌سازی تازهٔ یک واسط و تغییر نقطهٔ ساخت، می‌توان منبع داده را عوض کرد. تزریق مخزنِ دچار خطا نمونهٔ اجراشدهٔ این قابلیت است.
- **جانشینی** در `readFailure` و `failedUpdate`، شکست خواندن با `RepositoryException` منتقل می‌شود و فهرست به‌اشتباه خالی تشخیص داده نمی‌شود. این نتیجه به پیاده‌سازی‌های بررسی‌شده محدود است.
- **تفکیک واسط‌ها** به کمک `TaskLookup` برای خواندن کارها در سرویس فهرست و `ListLookup` برای بررسی فهرست در سرویس کار دیده می‌شود.
- **وارونگی وابستگی** در سه سازندهٔ [نمودار سرویس‌ها](../uml/classes.pdf) مشخص است. `Main.create` پیاده‌سازی‌های واقعی را انتخاب می‌کند. `TodoCli` از لایهٔ مخزن فقط نوع استثنا را برای نمایش پیام دریافت می‌کند.

| واسط و پیاده‌سازی | قرارداد عملیات | شاهد |
|---|---|---|
| `UserRepository → MemoryUsers` | `find` حساب یا نتیجهٔ خالی برمی‌گرداند. `add` حساب قبلی را بازنویسی نمی‌کند. | `R.users, R.readFailure` |
| `ListLookup → ListRepository → MemoryLists` | `findOwned` برای کلید ناموجود یا بیگانه خالی است. `byOwner` تصویر تغییرناپذیر به ترتیب ثبت می‌دهد. `create` زوج مالک و نام را یکتا می‌گیرد. `delete` پس از کنترل مالک و تهی بودن فراخوانی می‌شود. | `R.lists, R.failedUpdate` |
| `TaskLookup → TaskRepository → MemoryTasks` | `byList` تمام وضعیت‌ها را به ترتیب ثبت در یک تصویر تغییرناپذیر می‌دهد. `find` ممکن است خالی باشد. `create` شناسهٔ تازه می‌دهد. `replace` شناسه و فهرست را حفظ می‌کند. `delete` پس از تأیید مجاز است. | `R.tasks, R.failedUpdate, A.taskRules` |

در جست‌وجوی موفقِ بدون رکورد، خروجی `Optional.empty()` یا مجموعهٔ خالی است. قرارداد شکست خواندن و نوشتن با `RepositoryException` مشخص شده است. در آزمایش خطا، جست‌وجوی کاربر، پیمایش کارها و جایگزینی کار عمداً شکست خوردند. تمام خطاهای فرضی مخزن به‌صورت جداگانه تزریق نشده‌اند. حفظ وضعیت در این برنامه به یک نشست و اجرای تک‌ریسمانی مربوط است.
