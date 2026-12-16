# CakeKaching! 🍰💰

**Kewangan Bijak, Hidup Tenang.**

**CakeKaching!** ialah aplikasi pengurusan kewangan peribadi pintar untuk pengguna di Malaysia. Aplikasi ini membantu anda mencatat perbelanjaan harian dengan mudah, memantau had bajet, merancang simpanan masa depan, mengira potongan gaji Malaysia secara automatik, dan menyusun pelepasan cukai **LHDN (e-Filing)**.

---

## ✨ Apa Yang Aplikasi Ini Boleh Buat?

### 1. Rekod Belanja Pantas & Penasihat Bajet (`Chat AI`)
- Taip perbelanjaan anda dalam bahasa santai (contoh: *"Beli kopi Zus RM 10"* atau *"Grab RM 15"*) untuk direkodkan mengikut kategori secara automatik pada peranti.
- Pantau **Baki Had Hari Ini** supaya perbelanjaan harian sentiasa terkawal.
- Terima **Nasihat Hari Ini** untuk cadangan penjimatan yang praktikal.

### 2. Laporan & Analisis Hujung Bulan (`Laporan`)
- Lihat ringkasan **Pendapatan**, **Belanja**, dan **Baki** bulanan dalam satu paparan yang jelas.
- Semak pecahan perbelanjaan mengikut kategori (Makanan, Bil, Shopee/TikTok Shop, Pengangkutan) melalui carta dan graf ringkas.
- Dapatkan amaran awal jika perbelanjaan melebihi bajet.

### 3. Simpanan & Pelan Masa Depan (`Simpanan`)
- Tetapkan sasaran simpanan seperti *Tabung Kecemasan* atau *Percutian* dan pantau kemajuan dari semasa ke semasa.
- Terima cadangan pintar untuk memindahkan lebihan bajet terus ke tabung simpanan anda.

### 4. Akaun & Slip Gaji Malaysia (`Akaun`)
- Kiraan **Slip Gaji Malaysia** secara automatik daripada gaji kasar termasuk anggaran **KWSP, SOCSO & EIS, dan PCB**.
- Dapatkan paparan **Gaji Bersih** dan **Cadangan Had Harian**.
- Pilihan suis sambungan akaun bank dan e-dompet (CIMB Bank, Touch 'n Go eWallet, Shopee, dan TikTok Shop).

### 5. Penjejak Cukai LHDN (`Cukai LHDN`)
- Pantau jumlah potongan **PCB** tahunan dan anggaran lebihan bayaran yang layak dituntut semula daripada LHDN.
- Jejaki kategori pelepasan cukai utama seperti **Gaya Hidup**, **KWSP & Insurans Nyawa**, **Perubatan & Pergigian**, dan **SSPN**.
- Sediakan ringkasan untuk memudahkan urusan **e-Filing Borang BE**.

---

## 🛠️ Ringkasan Teknologi

- **Platform:** Android (Kotlin & Jetpack Compose, Material Design 3)
- **Storan Tempatan:** Room SQLite (berfungsi sepenuhnya di dalam peranti tanpa kunci API awan)
- **Bahasa Antara Muka:** Bahasa Melayu (fokus konteks kewangan Malaysia)
- **Seni Bina:** MVVM bersama Navigation Compose

---

## 📲 Muat Turun & Akses Aplikasi (Android APK)

Repositori ini dilengkapi dengan **GitHub Actions** (`.github/workflows/build-apk.yml`) yang akan membina fail pemasangan **Android APK** secara automatik setiap kali kod dikemas kini ke `main` / `master`:

1. Buka tab **Releases** di bahagian kanan halaman repositori GitHub ini (atau gunakan pautan terus di bawah selepas menggantikan `<USERNAME>/<REPO>` dengan nama repo anda):
   - 👉 **[Muat Turun CakeKaching-debug.apk (Releases Terkini)](https://github.com/<USERNAME>/<REPO>/releases/latest/download/CakeKaching-debug.apk)**
2. Muat turun fail `CakeKaching-debug.apk` ke telefon Android anda dan pasang *(benarkan "Install unknown apps" jika diminta)*.
3. **Nota untuk GitHub:** Jika anda baru sahaja *push* kod buat kali pertama, pastikan **Workflow permissions** di **Settings → Actions → General** ditetapkan kepada **Read and write permissions** supaya GitHub boleh menerbitkan fail APK ke **Releases** secara automatik.

---

## 🚀 Cara Menjalankan atau Memindahkan Projek

### Pilihan A: Import ke Akaun Google AI Studio Lain
1. Log masuk ke Google AI Studio menggunakan akaun Google peribadi anda.
2. Pilih **Import from GitHub** dan pilih repositori ini untuk melancarkan pratonton emulator.

### Pilihan B: Jalankan Secara Tempatan di Android Studio
1. Klon repositori ini ke komputer anda:
   ```bash
   git clone https://github.com/<USERNAME>/<REPO>.git
   ```
2. Buka projek menggunakan **Android Studio**.
3. Pastikan konfigurasi SDK Android dan sambungan projek telah disegerakkan melalui **Gradle**.
4. Tekan **Run** untuk melancarkan aplikasi pada emulator atau peranti Android.

