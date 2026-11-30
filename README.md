# Device ID Manager

Aplikasi Android sederhana untuk melihat dan mengubah Android ID di HP sendiri
yang sudah root. Dibuat untuk keperluan **privasi dan testing**.

## Fitur
- Menampilkan Android ID saat ini
- Membuat ID acak (16 karakter heksadesimal)
- Menerapkan ID baru lewat root (`su -c "settings put secure android_id ..."`)
- Backup ID asli dan mengembalikannya
- Reboot HP dari aplikasi

## Yang TIDAK dilakukan aplikasi ini
Aplikasi ini **bukan** alat untuk melewati ban (game/aplikasi/layanan).
Jangan pakai untuk mengakali pembatasan.

## Cara build (GitHub Actions, tanpa PC)
1. Buat repo baru di GitHub (misalnya `device-id-manager`).
2. Upload semua file proyek ini ke repo itu (termasuk folder `.github/`).
3. Di repo GitHub, buka tab **Actions** > **Build Device ID Manager APK** > **Run workflow**.
4. Tunggu sampai hijau, lalu download artifact `device-id-manager-apk`.
   Di dalamnya ada `app-debug.apk`.
5. Install APK di HP (izinkan "Install unknown apps" kalau diminta),
   buka aplikasi, dan beri akses root saat KernelSU Manager bertanya.

## Cara pakai
1. Buka aplikasi, Android ID saat ini tampil di atas.
2. Tekan **Backup ID Asli** dulu (menyimpan ID asli supaya bisa dikembalikan).
3. Tekan **Buat ID Acak** atau ketik ID sendiri (16 karakter 0-9, a-f).
4. Tekan **Terapkan ID Baru (butuh root)** dan izinkan akses root.
5. Tekan **Reboot HP** supaya perubahan diterapkan penuh.
6. Untuk kembali ke ID asli, tekan **Kembalikan ID dari Backup** lalu reboot.

## Catatan
- Butuh root (KernelSU/Magisk). Tanpa root, tombol terapkan akan gagal.
- Min SDK 24 (Android 7.0), target SDK 34 (Android 14).
- Setelah ganti Android ID, sebagian aplikasi mungkin meminta login ulang.
