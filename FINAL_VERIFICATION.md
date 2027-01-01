# نتیجهٔ نهایی بررسی پروژهٔ مدیریت کارهای روزانه

ملیکا طاهری صوفی، ۴۰۱۱۳۰۱۷، دانشگاه صنعتی امیرکبیر

**نتیجهٔ فنی** برای ۱۲ داستان کاربری، در کد [شاخهٔ اصلی در زمان بازبینی](https://github.com/sooofi2004/AUT_TODO/commit/f28930924d5cb47c1d197d602919210582d94249) خطای کارکردی تازه‌ای بازتولید نشد. برنامه، سه مجموعهٔ آزمون، فایل اجرا و `.gitignore` با نسخهٔ عمومی یکسان‌اند. مستندات کامل در پوشهٔ `docs/` و راهنمای تکمیلی در `README.md` قرار دارند. بسته برای استفادهٔ محلی آماده است. انتشار مدارک و تحویل در کورسز انجام نشده‌اند.

پیوندهای نسبی این سند در محل اصلی آن، `AUT_TODO/docs/verification/`، باز می‌شوند. [ماتریس نیازمندی‌ها](REQUIREMENTS_TRACEABILITY.md)، [پاسخ مستند به ۱۵ مورد](FINDINGS_CLOSURE.md) و [فهرست تغییرات](CHANGELOG_FINAL.md) جزئیات هر تصمیم را نشان می‌دهند.

## ۱. بررسی فنی

هر اجرای تمیز در Linux 6.18.64 روی x86_64 از همان فایل‌های منبع آغاز شد. اجرای `sh todo build` و `sh todo test` در هر شش حالت کد خروج صفر داشت. تنظیم زبان جدول به JVM مربوط است. تنظیم محیط سیستم‌عامل در خروجی هر اجرا ثبت شده است.

| زبان JVM | منطقهٔ زمانی | OpenJDK 17.0.19 | OpenJDK 21.0.13.1 |
|---|---|---|---|
| en_US | UTC | [۲۲۴ موفق](runtime/jdk-17-en_US.txt) | [۲۲۴ موفق](runtime/jdk-21-en_US.txt) |
| fa_IR | Asia/Tehran | [۲۲۴ موفق](runtime/jdk-17-fa_IR.txt) | [۲۲۴ موفق](runtime/jdk-21-fa_IR.txt) |
| ar_EG | America/New_York | [۲۲۴ موفق](runtime/jdk-17-ar_EG.txt) | [۲۲۴ موفق](runtime/jdk-21-ar_EG.txt) |

- `AcceptanceTest` برای ۱۲ داستان به ترتیب ۱۰، ۹، ۱۴، ۱۱، ۷، ۱۱، ۲۴، ۷، ۱۸، ۱۱، ۱۰ و ۱۱ بررسی موفق داشت. مجموع ۱۴۳ است.
- `RepositoryTest` شامل ۴۳ بررسی از جمله نتیجهٔ خالی، خطای خواندن، شکست جایگزینی، جدایی تصویر قبلی از دادهٔ جدید و پایان ورودی در میانهٔ دستور بود.
- `RegressionTest` شامل ۳۸ بررسی برای مرز نیمه‌شب تهران، ورودی فارسی و عربی، اعتبار تاریخ، حذف صریح مهلت و دسترسی بین دو حساب بود. هر شش اجرا بدون شکست پایان یافتند. تعداد ۲۲۴، شمار بررسی‌ها در یک اجراست.
- [مدل مستقل پایتون](independent/README.md) برای دو حساب و سه بذر، با تزریق ساعت از بیرون برنامه، در هر یک از دو محیط [جاوای ۱۷](independent/jdk-17.txt) و [جاوای ۲۱](independent/jdk-21.txt) ۴۸۶۳ پاسخ مطابق انتظار داشت. از این شمار، ۷۲۰ پاسخ عملیات تولیدشده، ۳۶۰۰ پاسخ نمایش پس از عملیات و ۵۴۳ پاسخ آماده‌سازی و کنترل بودند. این آزمون برچسب‌های ورودی و متن تکراری منو را کنار می‌گذارد.
- [آزمون مستقیم فایل اجرایی](independent/jar_smoke.py) بدون ساعت آزمایشی از نقطهٔ ورود واقعی برنامه استفاده کرد. پنج شناسهٔ خالی، صفر، منفی، خارج از بازه و غیرعددی، وضعیت نامعتبر، لغو و تأیید حذف با `Y` و `YeS`، و دنبالهٔ شمارنده‌های ۲، ۱، ۰ در [۱۷](independent/smoke-17.txt) و [۲۱](independent/smoke-21.txt) کنترل شدند.

### سه نسخهٔ واقعی

| نسخه | شناسهٔ کامل | نتیجهٔ اجرای همان نسخه |
|---|---|---|
| اولیهٔ قابل اجرا با آزمون پذیرش | [93dfcca9bf360de106b994fd0e0819a1bf18e5b6](https://github.com/sooofi2004/AUT_TODO/commit/93dfcca9bf360de106b994fd0e0819a1bf18e5b6) | [۱۴۳ بررسی مشترک](comparison/initial.tests.txt) |
| پس از جداسازی مخزن‌ها | [2edc8292d6cb05236b5af13db97ce9cf15c8f1ae](https://github.com/sooofi2004/AUT_TODO/commit/2edc8292d6cb05236b5af13db97ce9cf15c8f1ae) | [۱۴۳ بررسی مشترک](comparison/layered.tests.txt) |
| نسخهٔ نهایی عمومی | [f28930924d5cb47c1d197d602919210582d94249](https://github.com/sooofi2004/AUT_TODO/commit/f28930924d5cb47c1d197d602919210582d94249) | [۲۲۴ بررسی](comparison/final.tests.txt) |

ساعت اجرای مقایسه در ظهر ۲۸ فوریهٔ ۲۰۲۸ به وقت UTC ثابت شد. ورودی هر ردیف میان سه نسخه یکسان است. عددهای زیر اندازهٔ خروجی خام بر حسب بایت‌اند.

| ورودی | اولیه | لایه‌ای | نهایی | تفسیر |
|---|---:|---:|---:|---|
| [عملیات متداول](comparison/baseline.in) | [۷۵۹۵](comparison/baseline-initial.out) | [۷۵۹۵](comparison/baseline-layered.out) | [۷۵۹۵](comparison/baseline-final.out) | هر سه فایل یکسان‌اند. |
| [مهلت فقط با فاصله](comparison/whitespace.in) | [۲۷۹۴](comparison/whitespace-initial.out) | [۲۷۹۴](comparison/whitespace-layered.out) | [۲۷۹۳](comparison/whitespace-final.out) | [در نسخهٔ نهایی کل ویرایش رد شد.](comparison/whitespace-layered-final.diff) |
| [ارقام فارسی](comparison/digits.in) | [۲۴۶۰](comparison/digits-initial.out) | [۲۴۶۰](comparison/digits-layered.out) | [۲۴۵۶](comparison/digits-final.out) | [شناسه و تعداد با رقم لاتین چاپ شد.](comparison/digits-layered-final.diff) |

در [خروجی فرمان‌ها](comparison/comparison.txt)، `cmp -s` با کد صفر برابری و با کد یک تفاوت را نشان می‌دهد. از ۹ مقایسه، ۵ مورد برابر و ۴ مورد متفاوت بود. سه مقایسهٔ اولیه با لایه‌ای همگی برابرند. اختلاف‌ها به مقایسهٔ نسخهٔ نهایی با دو نسخهٔ قبلی در دو ردیف آخر مربوط‌اند. [هش همهٔ فایل‌ها](comparison/SHA256SUMS) امکان بازبینی مستقل را فراهم می‌کند. ادعای برابری بایتی محدود به همین ورودی‌هاست.

## ۲. تطبیق کد، شکل‌ها، گزارش و تاریخچه

[کنترل ساختاری](cross-check.txt) شامل تطبیق ۲۹ فایل عمومی تغییرنیافته، ۲۷ نوع برنامه در نمای یکپارچه، امضاهای سرویس‌ها و واسط‌های مخزن، ۱۲ نمودار اصلی، ۱۱۹ مسیر جایگزین مستقل و ۱۰ نمودار UML است. برای هر نمودار، فایل SVG قابل ویرایش و PDF برداری موجود است. ۲۲ شکل مورد استفاده در منبع گزارش با نسخه‌های مستقلشان یکسان‌اند. شرح همهٔ مسیرها و شناسهٔ مستقل آن‌ها در [فهرست مسیرها](../domain-stories/manifest.md) ثبت شده است.

[گزارش ۴۶ صفحه‌ای](../report/AUT_TODO_Report_40113017.pdf) با کلاس `AUTthesis` در سه گذر XeLaTeX ساخته شد. نخستین صفحه جلد و آخرین صفحه منابع است. ۲۲ شکل و ۱۱ جدول، مقصد پیوندهای فهرست‌ها و ارجاع‌های کد و درخواست‌های ادغام بررسی شدند. گزارش نحوهٔ انتخاب نسخه‌های تاریخی، مرحله‌های آزمون و حدود نتیجه‌گیری را توضیح می‌دهد.

[مخزن](https://github.com/sooofi2004/AUT_TODO) در زمان بررسی ۲۲ کامیت و ۸ شاخه داشت. هر ۸ درخواست ادغام بسته و ادغام شده‌اند. شش شاخهٔ مرحله‌ای در `develop` و دو بار `develop` در `main` ادغام شده است. دو شاخه شناسهٔ متفاوت و درخت فایل یکسان دارند. هر ۲۲ عنوان از قالب و فعل امری پیروی می‌کنند، بلندترین عنوان ۶۹ نویسه است. [جدول عنوان‌ها](git/commits.tsv) و [جدول شاخه‌ها](git/branches.tsv) قابل بررسی‌اند.

پس از اصلاح قبلی عنوان نخستین کامیت، شناسه‌های کامیت‌ها و زمان ثبت مجدد تغییر کردند. امضاهای قدیمی روی کامیت‌های جدید منتقل نشدند. در [سوابق درخواست‌ها](git/pulls.json) مقدار `merge_commit_sha` مربوط به ادغام تاریخی و `current_merge` متناظر فعلی آن است. برای هر هشت جفت، یکسان بودن درخت فایل‌ها احراز شد. در این دور، خواندن مخزن و مقایسهٔ تاریخچه هیچ تغییری در گیت‌هاب ایجاد نکرد.

## ۳. بازسازی بسته و کنترل تحویل

بسته از پوشهٔ مستقل استخراج و محتوا با فهرست منابع تطبیق داده شد. ساخت و آزمون تمیز، اجرای مستقل و بازکردن PDF از نسخهٔ استخراج‌شده مراحل کنترل نهایی هستند. برای تکرار، دستورهای زیر را از ریشهٔ `AUT_TODO` اجرا کنید. در macOS می‌توان برای بررسی هش به‌جای `sha256sum -c` از `shasum -a 256 -c` استفاده کرد.

```sh
java -version
sha256sum -c docs/verification/git/source.sha256
(cd docs/verification/comparison && sha256sum -c SHA256SUMS)
sh todo build
sh todo test
python3 docs/verification/independent/jar_smoke.py build/todo.jar
python3 docs/verification/independent/terminal_check.py build/todo.jar
```

برای تکرار یک اجرای فارسی با جاوای ۲۱، پس از انتخاب همان JDK در `PATH` دستور زیر را اجرا کنید.

```sh
python3 docs/verification/run_checks.py 21 fa_IR Asia/Tehran build/tehran-21.txt
```

برای مقایسهٔ تاریخی، کپی کامل Git لازم است. دستورهای زیر فقط مخزن را می‌خوانند و در مسیر تازه فایل می‌سازند.

```sh
git clone --bare https://github.com/sooofi2004/AUT_TODO.git build/history.git
python3 docs/verification/comparison/replay.py build/history.git build/replay-final
```

دامنهٔ نتیجه به اجرای محلی تک‌نشستی و ذخیره‌سازی در حافظه محدود است. آزمون‌های چندزبانه روی لینوکس اجرا شدند. بررسی برابری خروجی به سناریوهای ثبت‌شده محدود است و هر مسیر ترسیم‌شده الزاماً یک تزریق خطای مستقل ندارد.

## ۴. انتشار اختیاری پس از تصمیم صاحب حساب

**فعلاً هیچ‌یک از فرمان‌های انتشار اجرا نشده است.** انتشار این بسته در مخزن عمومی، نام و شمارهٔ دانشجویی داخل گزارش و مستندات را برای عموم قابل مشاهده می‌کند. فقط در صورت تصمیم به انتشار، از یک پوشهٔ تازه در کنار `AUT_TODO/` استخراج‌شده و دست‌نخورده استفاده کنید. به Git و GitHub CLI واردشده به حساب صاحب مخزن نیاز است. دستورات زیر وضعیت شاخه‌ها را با نسخهٔ بررسی‌شده تطبیق می‌دهند. اگر مخزن در این فاصله تغییر کرده است، ابتدا تفاوت‌ها را بررسی کنید.

```sh
git clone https://github.com/sooofi2004/AUT_TODO.git todo-publish
cd todo-publish
test "$(git rev-parse origin/main)" = f28930924d5cb47c1d197d602919210582d94249 || exit 1
test "$(git rev-parse origin/develop)" = 2b27d81f16313dcc883be0baae6b727553a66f57 || exit 1
git switch -c docs/final-delivery origin/develop
cp -R ../AUT_TODO/docs .
cp ../AUT_TODO/README.md .
git add -- README.md docs
git diff --cached --stat
git diff --cached --name-only
sh todo test
```

فهرست تغییرات باید فقط `README.md` و محتوای `docs/domain-stories/`، `docs/uml/`، `docs/report/` و `docs/verification/` را نشان دهد. بعد از بازبینی فایل‌ها و پذیرش انتشار عمومی، درخواست نخست را ایجاد کنید.

```sh
git commit -m "docs: Add the report, diagrams and verification results"
git push -u origin docs/final-delivery
gh pr create --base develop --head docs/final-delivery --title "docs: Add the report, diagrams and verification results" --body "Include editable diagrams, the report and reproducible verification."
```

بعد از بررسی و ادغام درخواست اول در `develop`، برای انتقال به شاخهٔ اصلی از درخواست دوم استفاده کنید. برای عنوان کامیت ادغام نیز عنوان انگلیسی همان درخواست را انتخاب کنید.

```sh
git fetch origin
git merge-base --is-ancestor origin/docs/final-delivery origin/develop || exit 1
gh pr create --base main --head develop --title "docs: Publish the final project documentation" --body "Deliver the reviewed documentation and verification files."
```

دستور کنترل والد در بالا برای ادغام معمولی با حفظ تاریخچه و باقی‌ماندن شاخهٔ مستندات است. پس از ادغام دوم، وجود PDF و فایل‌های اصلی شکل‌ها را در `main` کنترل کنید. طبق بند ۶ صفحهٔ آخر صورت تمرین، ارسال PDF و پیوند مخزن در کورسز مرحلهٔ جداگانهٔ تحویل است.
