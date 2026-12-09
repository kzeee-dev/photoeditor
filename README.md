# PhotoEditor (clone editor foto, lokal)

Build lewat GitHub Actions:
1. Buat repo kosong di GitHub, lalu push folder ini ke branch `main`.
2. Buka tab **Actions** > **Build APK** (berjalan otomatis setelah push; bisa juga **Run workflow**).
3. Jika hijau: unduh artifact `photoeditor-debug-apk` dari halaman run, ekstrak, pasang `app-debug.apk` di HP.
4. Jika merah: buka run > step **Build debug APK**, salin error-nya; atau unduh artifact `build-log`.
