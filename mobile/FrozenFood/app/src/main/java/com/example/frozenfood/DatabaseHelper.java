package com.example.frozenfood;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "frozenfood.db";
    private static final int DATABASE_VERSION = 9;

    // Table User
    public static final String TABLE_USER = "tbl_user";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role";

    // Table Produk (hanya 1 sumber gambar: gambar_uri)
    public static final String TABLE_PRODUK = "tbl_produk";
    public static final String COL_PRODUK_ID = "id";
    public static final String COL_PRODUK_NAMA = "nama";
    public static final String COL_PRODUK_HARGA = "harga";
    public static final String COL_PRODUK_GAMBAR_URI = "gambar_uri";
    public static final String COL_PRODUK_KATEGORI = "kategori";
    public static final String COL_PRODUK_DESKRIPSI = "deskripsi";
    public static final String COL_PRODUK_BERAT = "berat";
    public static final String COL_PRODUK_STOK_JUMLAH = "stok_jumlah";

    // Table Keranjang
    public static final String TABLE_KERANJANG = "tbl_keranjang";
    public static final String COL_KERANJANG_ID = "id";
    public static final String COL_KERANJANG_PRODUK_ID = "produk_id";
    public static final String COL_KERANJANG_NAMA = "nama";
    public static final String COL_KERANJANG_HARGA = "harga";
    public static final String COL_KERANJANG_GAMBAR_URI = "gambar_uri";
    public static final String COL_KERANJANG_JUMLAH = "jumlah";

    // Table Pesanan / Order
    public static final String TABLE_PESANAN = "tbl_pesanan";
    public static final String COL_PESANAN_ID = "id";
    public static final String COL_PESANAN_USER_ID = "user_id";
    public static final String COL_PESANAN_NAMA = "nama_penerima";
    public static final String COL_PESANAN_TELEPON = "telepon";
    public static final String COL_PESANAN_ALAMAT = "alamat";
    public static final String COL_PESANAN_TOTAL = "total_harga";
    public static final String COL_PESANAN_TANGGAL = "tanggal";
    public static final String COL_PESANAN_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableUser = "CREATE TABLE " + TABLE_USER + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL, "
                + COL_USER_ROLE + " TEXT NOT NULL)";

        String createTableProduk = "CREATE TABLE " + TABLE_PRODUK + " ("
                + COL_PRODUK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PRODUK_NAMA + " TEXT NOT NULL, "
                + COL_PRODUK_HARGA + " INTEGER NOT NULL, "
                + COL_PRODUK_GAMBAR_URI + " TEXT, "
                + COL_PRODUK_KATEGORI + " TEXT, "
                + COL_PRODUK_DESKRIPSI + " TEXT, "
                + COL_PRODUK_BERAT + " TEXT, "
                + COL_PRODUK_STOK_JUMLAH + " INTEGER DEFAULT 0)";

        String createTableKeranjang = "CREATE TABLE " + TABLE_KERANJANG + " ("
                + COL_KERANJANG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_KERANJANG_PRODUK_ID + " INTEGER, "
                + COL_KERANJANG_NAMA + " TEXT NOT NULL, "
                + COL_KERANJANG_HARGA + " INTEGER NOT NULL, "
                + COL_KERANJANG_GAMBAR_URI + " TEXT, "
                + COL_KERANJANG_JUMLAH + " INTEGER NOT NULL)";

        String createTablePesanan = "CREATE TABLE " + TABLE_PESANAN + " ("
                + COL_PESANAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PESANAN_USER_ID + " INTEGER, "
                + COL_PESANAN_NAMA + " TEXT NOT NULL, "
                + COL_PESANAN_TELEPON + " TEXT NOT NULL, "
                + COL_PESANAN_ALAMAT + " TEXT NOT NULL, "
                + COL_PESANAN_TOTAL + " INTEGER NOT NULL, "
                + COL_PESANAN_TANGGAL + " TEXT, "
                + COL_PESANAN_STATUS + " TEXT)";

        db.execSQL(createTableUser);
        db.execSQL(createTableProduk);
        db.execSQL(createTableKeranjang);
        db.execSQL(createTablePesanan);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUK);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KERANJANG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PESANAN);
        onCreate(db);
    }

    // Helper untuk mereset ID auto-increment kembali ke 1 jika tabel kosong
    private void resetSequenceIfEmpty(SQLiteDatabase db, String tableName) {
        try {
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + tableName, null);
            if (cursor != null) {
                if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                    db.execSQL("DELETE FROM sqlite_sequence WHERE name='" + tableName + "'");
                }
                cursor.close();
            }
        } catch (Exception ignored) {}
    }

    // --- USER AUTH & CRUD ---
    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_USERNAME, user.getUsername());
        cv.put(COL_USER_PASSWORD, user.getPassword());
        cv.put(COL_USER_ROLE, user.getRole() != null ? user.getRole() : "customer");

        long result = db.insert(TABLE_USER, null, cv);
        return result != -1;
    }

    public User checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, null,
                COL_USER_USERNAME + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID));
            String uName = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USERNAME));
            String pwd = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD));
            String role = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE));

            user = new User(id, uName, pwd, role);
            cursor.close();
        }
        return user;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " ORDER BY " + COL_USER_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USERNAME));
                String password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD));
                String role = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE));

                list.add(new User(id, username, password, role));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USER, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public int deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_USER, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        resetSequenceIfEmpty(db, TABLE_USER);
        return rows;
    }

    public int updateUserRole(int userId, String newRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ROLE, newRole);
        return db.update(TABLE_USER, cv, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    // --- CRUD PRODUK ---
    public long insertProduk(Produk produk) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PRODUK_NAMA, produk.getNama());
        cv.put(COL_PRODUK_HARGA, produk.getHarga());
        cv.put(COL_PRODUK_GAMBAR_URI, produk.getGambarUri());
        cv.put(COL_PRODUK_KATEGORI, produk.getKategori());
        cv.put(COL_PRODUK_DESKRIPSI, produk.getDeskripsi());
        cv.put(COL_PRODUK_BERAT, produk.getBerat());
        cv.put(COL_PRODUK_STOK_JUMLAH, produk.getStokJumlah());

        return db.insert(TABLE_PRODUK, null, cv);
    }

    public List<Produk> getAllProduk() {
        List<Produk> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PRODUK + " ORDER BY " + COL_PRODUK_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Produk p = cursorToProduk(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Produk> searchProduk(String keyword) {
        List<Produk> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUK +
                " WHERE " + COL_PRODUK_NAMA + " LIKE ? OR " + COL_PRODUK_KATEGORI + " LIKE ?" +
                " ORDER BY " + COL_PRODUK_ID + " DESC";
        String wildKeyword = "%" + keyword + "%";
        Cursor cursor = db.rawQuery(query, new String[]{wildKeyword, wildKeyword});

        if (cursor.moveToFirst()) {
            do {
                Produk p = cursorToProduk(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Produk> getProdukByKategori(String kategori) {
        if (kategori == null || kategori.equalsIgnoreCase("Semua")) {
            return getAllProduk();
        }

        List<Produk> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUK +
                " WHERE " + COL_PRODUK_KATEGORI + " LIKE ?" +
                " ORDER BY " + COL_PRODUK_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + kategori + "%"});

        if (cursor.moveToFirst()) {
            do {
                Produk p = cursorToProduk(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Produk getProdukById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUK, null, COL_PRODUK_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Produk produk = null;
        if (cursor != null && cursor.moveToFirst()) {
            produk = cursorToProduk(cursor);
            cursor.close();
        }
        return produk;
    }

    public int updateProduk(Produk produk) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PRODUK_NAMA, produk.getNama());
        cv.put(COL_PRODUK_HARGA, produk.getHarga());
        cv.put(COL_PRODUK_GAMBAR_URI, produk.getGambarUri());
        cv.put(COL_PRODUK_KATEGORI, produk.getKategori());
        cv.put(COL_PRODUK_DESKRIPSI, produk.getDeskripsi());
        cv.put(COL_PRODUK_BERAT, produk.getBerat());
        cv.put(COL_PRODUK_STOK_JUMLAH, produk.getStokJumlah());

        return db.update(TABLE_PRODUK, cv, COL_PRODUK_ID + "=?",
                new String[]{String.valueOf(produk.getId())});
    }

    public int deleteProduk(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PRODUK, COL_PRODUK_ID + "=?", new String[]{String.valueOf(id)});
        resetSequenceIfEmpty(db, TABLE_PRODUK);
        return rows;
    }

    public void kurangiStokProduk(int produkId, int jumlahBeli) {
        SQLiteDatabase dbRead = this.getReadableDatabase();
        Cursor cursor = dbRead.query(TABLE_PRODUK, new String[]{COL_PRODUK_STOK_JUMLAH},
                COL_PRODUK_ID + "=?", new String[]{String.valueOf(produkId)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int stokLama = cursor.getInt(0);
            cursor.close();

            int stokBaru = Math.max(0, stokLama - jumlahBeli);

            SQLiteDatabase dbWrite = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_PRODUK_STOK_JUMLAH, stokBaru);
            dbWrite.update(TABLE_PRODUK, cv, COL_PRODUK_ID + "=?", new String[]{String.valueOf(produkId)});
        } else {
            if (cursor != null) cursor.close();
        }
    }

    private Produk cursorToProduk(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUK_ID));
        String nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUK_NAMA));
        int harga = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUK_HARGA));
        String gambarUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUK_GAMBAR_URI));
        String kategori = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUK_KATEGORI));
        String deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUK_DESKRIPSI));
        String berat = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUK_BERAT));
        int stokJumlah = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUK_STOK_JUMLAH));

        return new Produk(id, nama, harga, gambarUri, kategori, deskripsi, berat, stokJumlah);
    }

    // --- CRUD KERANJANG ---
    public void tambahKeranjang(int produkId, String nama, int harga, String gambarUri, int jumlah) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.query(TABLE_KERANJANG, null, COL_KERANJANG_PRODUK_ID + "=?",
                new String[]{String.valueOf(produkId)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int currentJumlah = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KERANJANG_JUMLAH));
            int cartId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KERANJANG_ID));
            cursor.close();

            ContentValues cv = new ContentValues();
            cv.put(COL_KERANJANG_JUMLAH, currentJumlah + jumlah);
            db.update(TABLE_KERANJANG, cv, COL_KERANJANG_ID + "=?", new String[]{String.valueOf(cartId)});
        } else {
            if (cursor != null) cursor.close();

            ContentValues cv = new ContentValues();
            cv.put(COL_KERANJANG_PRODUK_ID, produkId);
            cv.put(COL_KERANJANG_NAMA, nama);
            cv.put(COL_KERANJANG_HARGA, harga);
            cv.put(COL_KERANJANG_GAMBAR_URI, gambarUri);
            cv.put(COL_KERANJANG_JUMLAH, jumlah);
            db.insert(TABLE_KERANJANG, null, cv);
        }
    }

    public Cursor getKeranjangCursor() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_KERANJANG + " ORDER BY " + COL_KERANJANG_ID + " DESC", null);
    }

    public void ubahJumlahKeranjang(int cartId, int jumlah) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (jumlah <= 0) {
            db.delete(TABLE_KERANJANG, COL_KERANJANG_ID + "=?", new String[]{String.valueOf(cartId)});
            resetSequenceIfEmpty(db, TABLE_KERANJANG);
        } else {
            ContentValues cv = new ContentValues();
            cv.put(COL_KERANJANG_JUMLAH, jumlah);
            db.update(TABLE_KERANJANG, cv, COL_KERANJANG_ID + "=?", new String[]{String.valueOf(cartId)});
        }
    }

    public void hapusItemKeranjang(int cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_KERANJANG, COL_KERANJANG_ID + "=?", new String[]{String.valueOf(cartId)});
        resetSequenceIfEmpty(db, TABLE_KERANJANG);
    }

    public void bersihkanKeranjang() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_KERANJANG, null, null);
        resetSequenceIfEmpty(db, TABLE_KERANJANG);
    }

    // --- CRUD PESANAN ---
    public long tambahPesanan(int userId, String namaPenerima, String telepon, String alamat, int totalHarga, String tanggal, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PESANAN_USER_ID, userId);
        cv.put(COL_PESANAN_NAMA, namaPenerima);
        cv.put(COL_PESANAN_TELEPON, telepon);
        cv.put(COL_PESANAN_ALAMAT, alamat);
        cv.put(COL_PESANAN_TOTAL, totalHarga);
        cv.put(COL_PESANAN_TANGGAL, tanggal);
        cv.put(COL_PESANAN_STATUS, status != null ? status : "Menunggu Pembayaran");

        return db.insert(TABLE_PESANAN, null, cv);
    }

    public int updateStatusPesanan(long pesananId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PESANAN_STATUS, status);
        return db.update(TABLE_PESANAN, cv, COL_PESANAN_ID + "=?", new String[]{String.valueOf(pesananId)});
    }

    public int deletePesanan(long pesananId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PESANAN, COL_PESANAN_ID + "=?", new String[]{String.valueOf(pesananId)});
        resetSequenceIfEmpty(db, TABLE_PESANAN);
        return rows;
    }
}
