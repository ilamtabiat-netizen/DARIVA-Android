# پوسته اندرویدی DARIVA

این پروژه یک پوسته ساده اندرویدی است که پنل کاربران DARIVA را در WebView نمایش می‌دهد.
پنل مدیریت عمداً در اپلیکیشن قرار داده نشده است.

## ساخت
ساخت APK آزمایشی از طریق GitHub Actions و فایل `.github/workflows/android.yml` انجام می‌شود.
خروجی: `app/build/outputs/apk/debug/app-debug.apk`

آدرس پنل کاربران را در `app/src/main/java/com/dariva/app/MainActivity.java` تنظیم کنید.
