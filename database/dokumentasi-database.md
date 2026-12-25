# Dokumentasi Database — FrozenFood (`frozenfood_db`)

## 1. Informasi Umum

| Properti | Nilai |
|---|---|
| DBMS | SQLite 3 (database lokal Android) |
| Nama Database | `frozenfood_db` (nama database yang digunakan pada dokumentasi) |
| Versi Skema | Tidak dicantumkan pada file SQL (`PRAGMA user_version` tidak ditetapkan) |
| Integritas Referensi | Tidak diaktifkan pada file SQL (`PRAGMA foreign_keys=OFF`); tidak ada deklarasi Foreign Key |
| Kelas Pengelola | Tidak dapat dipastikan dari file SQL saja |
| File SQL | `database/frozenfood_db.sql` |

File database FrozenFood menggunakan SQLite untuk menyimpan data aplikasi secara lokal. File SQL yang diperiksa berisi empat tabel utama, yaitu `tbl_user`, `tbl_produk`, `tbl_keranjang`, dan `tbl_pesanan`, serta tabel metadata Android `android_metadata`.

## 2. Diagram Relasi Entitas (ERD)

Diagram berikut menunjukkan hubungan logis berdasarkan kolom ID yang tersedia. Hubungan ini bukan Foreign Key yang ditegakkan oleh SQLite karena file SQL tidak mendefinisikan constraint Foreign Key.

```mermaid
erDiagram
    tbl_user ||--o{ tbl_pesanan : "user_id (relasi logis)"
    tbl_produk ||--o{ tbl_keranjang : "produk_id (relasi logis)"
    tbl_user {
        INTEGER id PK
        TEXT username UK
        TEXT password
        TEXT role
    }
    tbl_produk {
        INTEGER id PK
        TEXT nama
        INTEGER harga
        TEXT gambar_uri
        TEXT kategori
        TEXT deskripsi
        TEXT berat
        INTEGER stok_jumlah
    }
    tbl_keranjang {
        INTEGER id PK
        INTEGER produk_id
        TEXT nama
        INTEGER harga
        TEXT gambar_uri
        INTEGER jumlah
    }
    tbl_pesanan {
        INTEGER id PK
        INTEGER user_id
        TEXT nama_penerima
        TEXT telepon
        TEXT alamat
        INTEGER total_harga
        TEXT tanggal
        TEXT status
    }
```

## 3. Struktur Tabel

### A. Tabel `tbl_user`

Menyimpan data akun pengguna aplikasi, meliputi username, password, dan role.

| Kolom | Tipe | Null | Default | Keterangan |
|---|---|:---:|---|---|
| `id` | `INTEGER` | NO | `AUTOINCREMENT` | Primary Key dengan AUTOINCREMENT. |
| `username` | `TEXT` | NO | — | Nama pengguna; wajib diisi dan memiliki constraint UNIQUE. |
| `password` | `TEXT` | NO | — | Kata sandi akun; wajib diisi. |
| `role` | `TEXT` | NO | — | Peran pengguna; wajib diisi. |

### B. Tabel `tbl_produk`

Menyimpan data produk frozen food yang ditampilkan pada katalog aplikasi.

| Kolom | Tipe | Null | Default | Keterangan |
|---|---|:---:|---|---|
| `id` | `INTEGER` | NO | `AUTOINCREMENT` | Primary Key dengan AUTOINCREMENT. |
| `nama` | `TEXT` | NO | — | Nama produk; wajib diisi. |
| `harga` | `INTEGER` | NO | — | Harga produk; wajib diisi. |
| `gambar_uri` | `TEXT` | YES | — | URI atau lokasi gambar produk. |
| `kategori` | `TEXT` | YES | — | Kategori produk. |
| `deskripsi` | `TEXT` | YES | — | Deskripsi produk. |
| `berat` | `TEXT` | YES | — | Informasi berat produk. |
| `stok_jumlah` | `INTEGER` | YES | `0` | Jumlah stok produk; nilai default 0. |

### C. Tabel `tbl_keranjang`

Menyimpan produk yang dimasukkan pengguna ke keranjang belanja beserta jumlahnya.

| Kolom | Tipe | Null | Default | Keterangan |
|---|---|:---:|---|---|
| `id` | `INTEGER` | NO | `AUTOINCREMENT` | Primary Key dengan AUTOINCREMENT. |
| `produk_id` | `INTEGER` | YES | — | ID produk yang dipilih; tidak didefinisikan sebagai Foreign Key. |
| `nama` | `TEXT` | NO | — | Nama produk; wajib diisi. |
| `harga` | `INTEGER` | NO | — | Harga produk; wajib diisi. |
| `gambar_uri` | `TEXT` | YES | — | URI atau lokasi gambar produk. |
| `jumlah` | `INTEGER` | NO | — | Jumlah produk; wajib diisi. |

### D. Tabel `tbl_pesanan`

Menyimpan informasi pesanan, data penerima, alamat pengiriman, total harga, tanggal, dan status.

| Kolom | Tipe | Null | Default | Keterangan |
|---|---|:---:|---|---|
| `id` | `INTEGER` | NO | `AUTOINCREMENT` | Primary Key dengan AUTOINCREMENT. |
| `user_id` | `INTEGER` | YES | — | ID pengguna yang membuat pesanan; tidak didefinisikan sebagai Foreign Key. |
| `nama_penerima` | `TEXT` | NO | — | Nama penerima pesanan; wajib diisi. |
| `telepon` | `TEXT` | NO | — | Nomor telepon penerima; wajib diisi. |
| `alamat` | `TEXT` | NO | — | Alamat pengiriman; wajib diisi. |
| `total_harga` | `INTEGER` | NO | — | Total harga pesanan; wajib diisi. |
| `tanggal` | `TEXT` | YES | — | Tanggal atau waktu pesanan. |
| `status` | `TEXT` | YES | — | Status pesanan. |

### E. Tabel `android_metadata`

Menyimpan metadata locale yang digunakan oleh database Android. Tabel ini merupakan tabel pendukung, bukan tabel utama fitur FrozenFood.

| Kolom | Tipe | Null | Default | Keterangan |
|---|---|:---:|---|---|
| `locale` | `TEXT` | YES | — | Pengaturan locale database Android. |

## 4. Migrasi Skema & Backup/Restore

File `frozenfood_db.sql` yang diberikan berisi definisi tabel dan data awal (`CREATE TABLE` dan `INSERT`). File tersebut tidak memuat kode `SQLiteOpenHelper.onUpgrade()`, perintah migrasi versi skema, ataupun implementasi fitur Backup/Restore.

Karena informasi migrasi dan Backup/Restore tidak tersedia di dalam file SQL, proses seperti `ALTER TABLE`, penentuan versi database, ekspor JSON, maupun pemulihan data tidak dapat dinyatakan sebagai fitur yang sudah diterapkan hanya berdasarkan file ini.

## 5. Cara Import & Verifikasi `frozenfood_db.sql`

### Menggunakan SQLite CLI

Jalankan perintah berikut dari direktori utama proyek:

```bash
sqlite3 frozenfood_db.db < database/frozenfood_db.sql
```

Untuk memeriksa struktur, isi tabel, dan konsistensi referensi:

```bash
sqlite3 -header -column frozenfood_db.db "SELECT * FROM tbl_user; SELECT * FROM tbl_produk; SELECT * FROM tbl_keranjang; SELECT * FROM tbl_pesanan;"
sqlite3 frozenfood_db.db "PRAGMA table_info(tbl_produk); PRAGMA foreign_key_check;"
```

### Menggunakan DB Browser for SQLite (GUI)

1. Buka aplikasi **DB Browser for SQLite**.
2. Pilih **New Database**, lalu buat file database dengan nama `frozenfood_db.db`.
3. Buka tab **Execute SQL**.
4. Buka file `database/frozenfood_db.sql`, kemudian salin seluruh perintah SQL ke editor.
5. Klik **Execute All** untuk menjalankan perintah SQL.
6. Klik **Write Changes** untuk menyimpan perubahan.
7. Periksa tab **Database Structure** untuk melihat struktur tabel.
8. Periksa tab **Browse Data** untuk melihat isi tabel `tbl_user`, `tbl_produk`, `tbl_keranjang`, dan `tbl_pesanan`.

## 6. Bukti Screenshot Struktur & Isi Tabel

- **Struktur tabel** (kolom, tipe data, Null, Default, dan Primary Key): `database/screenshots/struktur-tabel.png`
- **Isi data tabel** (`tbl_user`, `tbl_produk`, `tbl_keranjang`, dan `tbl_pesanan`): `database/screenshots/isi-tabel.png`
