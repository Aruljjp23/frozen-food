
# Frozen Food — Aplikasi Pemesanan Produk Frozen Food

## Identitas Mahasiswa

- **Nama:** Arul Jeconiah Jaya Pratama
- **NIM:** 2305101002
- **Kelas:** 7B
- **Program Studi:** Teknik Informatika
- **Mata Kuliah:** Pemrograman Mobile
- **Tahun Akademik:** 2026/2027

---

## Deskripsi Proyek

FrozenFood merupakan aplikasi mobile berbasis Android yang dikembangkan untuk membantu pengguna dalam melihat dan melakukan pemesanan produk frozen food. Aplikasi ini menyediakan berbagai pilihan produk seperti nugget ayam, sosis sapi, kentang goreng, dan dimsum ayam.

Aplikasi ini memiliki fitur untuk melihat daftar produk, mencari produk, memilih kategori, melihat detail produk, menambahkan produk ke keranjang, serta melanjutkan proses checkout. Selain itu, tersedia fitur login dan register serta halaman profil dan pesanan pengguna.

Aplikasi FrozenFood juga menyediakan halaman khusus admin untuk mengelola data produk, data pengguna, pesanan, dan pembayaran. Aplikasi dikembangkan menggunakan Android Studio dengan bahasa pemrograman Java, XML, serta database SQLite sebagai penyimpanan data lokal.

## Latar Belakang Dan Permasalahan

Produk frozen food menjadi salah satu pilihan makanan yang praktis karena mudah disimpan dan dapat diolah sesuai kebutuhan. Seiring dengan banyaknya pilihan produk, pengguna membutuhkan informasi yang jelas mengenai nama produk, harga, stok, kategori, dan deskripsi sebelum melakukan pembelian.

Pengelolaan data produk, pengguna, dan pesanan juga membutuhkan proses yang teratur agar informasi dapat dilihat dan diperbarui dengan lebih mudah. Tanpa adanya sistem pengelolaan yang terpusat dalam aplikasi, proses pencatatan dan pemantauan pesanan dapat menjadi kurang praktis.

Berdasarkan permasalahan tersebut, dikembangkan aplikasi FrozenFood berbasis Android yang menyediakan katalog produk, keranjang belanja, checkout, serta fitur pengelolaan data bagi admin. Dengan adanya aplikasi ini, pengguna dapat melihat dan memesan produk, sedangkan admin dapat mengelola informasi produk, pengguna, pesanan, dan pembayaran melalui aplikasi.

## Tujuan Pengembangan

- Mengembangkan aplikasi mobile berbasis Android untuk pemesanan produk frozen food.
- Memudahkan pengguna melihat, mencari, dan memilih produk berdasarkan kategori.
- Menyediakan informasi detail produk berupa nama, harga, stok, gambar, dan deskripsi.
- Memudahkan pengguna melakukan pemesanan melalui fitur keranjang dan checkout.
- Menyediakan fitur login dan register untuk membedakan akses pengguna dan admin.
- Memudahkan admin dalam mengelola data produk dan data pengguna.
- Membantu admin melihat serta mengelola pesanan dan pembayaran.
- Menyediakan fitur perubahan status pesanan agar proses pemesanan dapat dipantau.

## Fitur Aplikasi

1. **Autentikasi Pengguna (Login & Register):** Menyediakan halaman login dan registrasi untuk pengguna sebelum mengakses fitur aplikasi sesuai hak akses yang tersedia.
2. **Dashboard Admin:** Menampilkan halaman dashboard khusus admin sebagai halaman utama untuk mengakses pengelolaan data pada aplikasi FrozenFood.
3. **Manajemen Produk (CRUD):** Mengelola data produk frozen food melalui fitur tambah, lihat, edit, dan hapus produk. Informasi produk meliputi nama, kategori, harga, stok, gambar, dan deskripsi.
4. **Kategori Produk:** Menampilkan pilihan kategori untuk membantu pengguna melihat produk frozen food berdasarkan kategori yang tersedia.
5. **Keranjang Belanja:** Menampilkan produk yang dipilih pengguna sebelum melanjutkan ke proses checkout.
6. **Checkout dan Pembayaran:** Menyediakan halaman checkout untuk melanjutkan proses pembelian produk yang telah dipilih pengguna.
7. **Manajemen Pesanan dan Pembayaran:** Menyediakan halaman admin untuk melihat serta mengelola data pesanan dan pembayaran yang masuk.
8. **Pengelolaan Status Pesanan:** Memungkinkan admin mengubah status pesanan sesuai proses pengelolaan pesanan pada aplikasi.
9. **Manajemen Data Pengguna:** Menyediakan halaman admin untuk melihat dan mengelola data pengguna yang terdaftar.
10. **Konfirmasi Penghapusan Data:** Menampilkan dialog konfirmasi sebelum menghapus data produk, pengguna, maupun pesanan agar penghapusan tidak dilakukan secara tidak sengaja.
11. **Halaman Profil Pengguna:** Menampilkan halaman profil dalam kondisi sebelum dan sesudah pengguna login.
12. **Halaman Pesanan:** Menyediakan halaman untuk menampilkan informasi pesanan pengguna.

## Teknologi Yang Digunakan

### Mobile
- **Bahasa Pemrograman:** Java.
- **Framework:** Android SDK (Native Android).
- **Layout Antarmuka:** XML.
- **IDE:** Android Studio.
- **Build System:** Gradle (Kotlin DSL).
- **Version Control:** GitHub.

### Backend 
- **Bahasa Pemrograman:** Tidak ada backend server terpisah.
- **Framework:** Tidak menggunakan framework backend.
- **API:** Tidak menggunakan REST API eksternal.

### Database
- **DBMS:** SQLite.
- **Jenis Penyimpanan:** Database lokal pada perangkat Android.
- **Pengelolaan Database:** SQLite digunakan untuk menyimpan dan mengelola data yang dibutuhkan aplikasi FrozenFood.

## Arsitektur Aplikasi

Aplikasi FrozenFood menggunakan pendekatan pengembangan aplikasi Android berbasis Java dan XML. Pengelolaan data dilakukan secara lokal menggunakan database SQLite tanpa menggunakan backend server atau REST API eksternal.

Arsitektur aplikasi terdiri dari beberapa bagian:

- **Presentation Layer:** Menampilkan antarmuka aplikasi menggunakan XML, seperti halaman utama, kategori produk, keranjang, login dan halaman admin.
- **Activity Layer:** Mengatur proses aplikasi dan interaksi pengguna menggunakan Java, termasuk navigasi halaman serta pengelolaan fitur aplikasi.
- **Data Layer:** Mengelola proses penyimpanan, pengambilan, perubahan dan penghapusan data aplikasi menggunakan database SQLite.

Dengan pendekatan tersebut, aplikasi FrozenFood dapat mengelola data secara langsung melalui perangkat Android tanpa memerlukan server eksternal.


## Struktur Repository

```text
frozen-food/
├── mobile/
│   └── FrozenFood/                         # Source code aplikasi Android Studio (Java + XML)
│       ├── app/
│       │   └── src/
│       │       └── main/
│       │           ├── java/
│       │           │   └── com/example/frozenfood/
│       │           │       ├── MainActivity.java
│       │           │       ├── Kategori.java
│       │           │       ├── DetailProduk.java
│       │           │       ├── Keranjang.java
│       │           │       ├── Profil.java
│       │           │       ├── database/  # Pengelolaan database lokal
│       │           │       └── model/     # Model data aplikasi
│       │           └── res/
│       │               ├── drawable/      # Gambar dan ikon aplikasi
│       │               ├── layout/        # Layout antarmuka XML
│       │               ├── values/        # Warna, string, dan tema
│       │               └── mipmap/        # Ikon aplikasi
│       ├── gradle/
│       │   └── wrapper/
│       ├── build.gradle.kts
│       ├── settings.gradle.kts
│       └── gradlew.bat
├── database/                               # Folder pendukung database aplikasi
├── screenshot/                             # Dokumentasi hasil implementasi aplikasi
│   ├── edit-produk.jpeg
│   ├── halaman-checkout.jpeg
│   ├── halaman-dashboard-admin.jpeg
│   ├── halaman-kategori.jpeg
│   ├── halaman-kedua.jpeg
│   ├── halaman-kelola-data-user.jpeg
│   ├── halaman-kelola-pesanan-dan-pembayaran.jpeg
│   ├── halaman-kelola-produk.jpeg
│   ├── halaman-keranjang.jpeg
│   ├── halaman-login.jpeg
│   ├── halaman-pesanan.jpeg
│   ├── halaman-profil-sebelum-login.jpeg
│   ├── halaman-profil-sesudah-login.jpeg
│   ├── halaman-register.jpeg
│   ├── halaman-utama.jpeg
│   ├── konfirmasi-hapus-pesanan.jpeg
│   ├── konfirmasi-hapus-produk.jpeg
│   ├── konfirmasi-hapus-user.jpeg
│   ├── tambah-produk.jpeg
│   └── ubah-status-pesanan.jpeg
├── .gitignore
└── README.md
```

## Persyaratan Menjalankan Aplikasi

- **Android Studio** versi terbaru yang mendukung konfigurasi Android Gradle Plugin pada project.
- **JDK 17** atau JDK yang kompatibel dengan konfigurasi Gradle project.
- **Android SDK** sesuai dengan nilai `compileSdk`, `targetSdk`, dan `minSdk` yang ditentukan pada konfigurasi project.
- **Android Emulator** atau perangkat Android fisik yang memenuhi versi minimum Android pada konfigurasi aplikasi.
- **Koneksi internet** diperlukan saat melakukan clone repository dan sinkronisasi dependensi Gradle pertama kali.
- **Git** untuk mengunduh source code dari repository GitHub.
- **DB Browser for SQLite** (opsional) untuk memeriksa struktur dan isi database SQLite apabila diperlukan.

## Cara Menjalankan Aplikasi

1. Clone repository ini:

   ```bash
   git clone https://github.com/Aruljjp23/frozen-food.git
   ```

2. Buka Android Studio, pilih **File > Open**, lalu arahkan ke folder `mobile/FrozenFood`.

3. Tunggu proses *Gradle Sync* sampai selesai.

4. Jalankan Android Emulator atau hubungkan perangkat Android fisik menggunakan USB Debugging.

5. Klik tombol **Run (`▶`)** pada Android Studio, atau jalankan melalui terminal:

   ```bash
   cd mobile/FrozenFood
   ```

   **Windows:**
   ```bash
   gradlew.bat installDebug
   ```

   **Linux / macOS:**
   ```bash
   ./gradlew installDebug
   ```

6. Setelah proses instalasi selesai, aplikasi FrozenFood dapat dibuka melalui perangkat Android atau emulator.

### Menjalankan Pengujian Otomatis

Pengujian otomatis dapat dijalankan melalui terminal Android Studio menggunakan Gradle.

Masuk terlebih dahulu ke direktori project:

```bash
cd mobile/FrozenFood
```

Menjalankan unit test:

```bash
gradlew.bat test
```

Menjalankan instrumented test menggunakan emulator atau perangkat Android:

```bash
gradlew.bat connectedDebugAndroidTest
```

## Konfigurasi Database

Aplikasi FrozenFood menggunakan SQLite sebagai penyimpanan data lokal pada perangkat Android. Database digunakan untuk membantu pengelolaan informasi produk dan data yang diperlukan oleh aplikasi.

Penyimpanan database dilakukan secara lokal sehingga aplikasi tidak memerlukan koneksi ke server database eksternal.

Untuk memeriksa database SQLite melalui Android Studio:

1. Jalankan aplikasi FrozenFood pada emulator atau perangkat Android.
2. Buka menu **View > Tool Windows > Device Explorer**.
3. Pilih perangkat Android yang sedang menjalankan aplikasi.
4. Arahkan ke direktori:

   ```text
   /data/data/com.example.frozenfood/databases/
   ```

5. Periksa file database yang tersedia pada direktori tersebut.

Untuk memeriksa struktur dan isi database secara terpisah, pengguna dapat menggunakan aplikasi **DB Browser for SQLite** apabila file database sudah berhasil diekspor dari perangkat Android.

Folder database pada repository dapat dilihat melalui tautan berikut:

[Folder Database FrozenFood](https://github.com/Aruljjp23/frozen-food/tree/main/database)

### Screenshot Struktur & Isi Database

| **Dokumentasi Database** | **Berkas** |
| ------------------------ | ---------- |
| Struktur 4 tabel (`PRAGMA table_info`), meliputi `tbl_user`, `tbl_produk`, `tbl_keranjang`, dan `tbl_pesanan`. | [`database/screenshots/struktur-tabel.png`](https://github.com/Aruljjp23/frozen-food/blob/main/database/screenshots/struktur-tabel.png) |
| Isi data tabel `tbl_user`, `tbl_produk`, `tbl_keranjang`, dan `tbl_pesanan`. | [`database/screenshots/isi-tabel.png`](https://github.com/Aruljjp23/frozen-food/blob/main/database/screenshots/isi-tabel.png) |

## Screenshot Hasil Implementasi

Seluruh screenshot diambil dari tampilan aplikasi FrozenFood dan disimpan di folder [`screenshot/`](https://github.com/Aruljjp23/frozen-food/tree/main/screenshot).

| **Halaman / Fitur** | **Berkas** |
|---|---|
| Halaman Utama — Tampilan Daftar Produk Frozen Food | [`screenshot/halaman-utama.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-utama.jpeg) |
| Halaman Kedua — Tampilan Aplikasi | [`screenshot/halaman-kedua.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-kedua.jpeg) |
| Halaman Kategori Produk | [`screenshot/halaman-kategori.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-kategori.jpeg) |
| Halaman Keranjang Belanja | [`screenshot/halaman-keranjang.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-keranjang.jpeg) |
| Halaman Checkout | [`screenshot/halaman-checkout.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-checkout.jpeg) |
| Halaman Login Pengguna | [`screenshot/halaman-login.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-login.jpeg) |
| Halaman Register Pengguna | [`screenshot/halaman-register.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-register.jpeg) |
| Halaman Profil Sebelum Login | [`screenshot/halaman-profil-sebelum-login.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-profil-sebelum-login.jpeg) |
| Halaman Profil Sesudah Login | [`screenshot/halaman-profil-sesudah-login.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-profil-sesudah-login.jpeg) |
| Halaman Pesanan Pengguna | [`screenshot/halaman-pesanan.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-pesanan.jpeg) |
| Dashboard Admin | [`screenshot/halaman-dashboard-admin.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-dashboard-admin.jpeg) |
| Halaman Kelola Data Produk | [`screenshot/halaman-kelola-produk.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-kelola-produk.jpeg) |
| Form Tambah Produk | [`screenshot/tambah-produk.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/tambah-produk.jpeg) |
| Form Edit Produk | [`screenshot/edit-produk.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/edit-produk.jpeg) |
| Halaman Kelola Data Pengguna | [`screenshot/halaman-kelola-data-user.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-kelola-data-user.jpeg) |
| Halaman Kelola Pesanan dan Pembayaran | [`screenshot/halaman-kelola-pesanan-dan-pembayaran.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/halaman-kelola-pesanan-dan-pembayaran.jpeg) |
| Konfirmasi Hapus Produk | [`screenshot/konfirmasi-hapus-produk.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/konfirmasi-hapus-produk.jpeg) |
| Konfirmasi Hapus Pengguna | [`screenshot/konfirmasi-hapus-user.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/konfirmasi-hapus-user.jpeg) |
| Konfirmasi Hapus Pesanan | [`screenshot/konfirmasi-hapus-pesanan.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/konfirmasi-hapus-pesanan.jpeg) |
| Perubahan Status Pesanan | [`screenshot/ubah-status-pesanan.jpeg`](https://github.com/Aruljjp23/frozen-food/blob/main/screenshot/ubah-status-pesanan.jpeg) |

## File APK

File APK merupakan hasil build dari aplikasi FrozenFood yang dapat digunakan untuk menginstal aplikasi pada perangkat Android.

Untuk membuat file APK melalui Android Studio, ikuti langkah-langkah berikut:

1. Buka project FrozenFood yang berada di folder `mobile/FrozenFood`.
2. Tunggu sampai proses Gradle Sync selesai.
3. Pilih menu **Build** pada Android Studio.
4. Pilih **Build Bundle(s) / APK(s)**.
5. Klik **Build APK(s)**.
6. Tunggu proses build sampai selesai.
7. Setelah berhasil, klik notifikasi **Locate** untuk membuka lokasi file APK.

Lokasi hasil APK versi debug berada di dalam folder project:

```text
mobile/FrozenFood/app/build/outputs/apk/debug/
```

## Referensi

- **Repository GitHub FrozenFood:** https://github.com/Aruljjp23/frozen-food
- **Android Developers:** https://developer.android.com/
- **Dokumentasi Java:** https://docs.oracle.com/en/java/
- **Dokumentasi XML:** https://www.w3.org/XML/
- **Dokumentasi SQLite:** https://www.sqlite.org/docs.html
- **Dokumentasi Gradle:** https://docs.gradle.org/current/userguide/userguide.html
- **Dokumentasi GitHub:** https://docs.github.com/
