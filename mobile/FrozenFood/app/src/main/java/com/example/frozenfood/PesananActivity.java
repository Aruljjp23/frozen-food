package com.example.frozenfood;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PesananActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private LinearLayout layoutDaftarPesanan;
    private TextView tvPesananKosong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pesanan);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        layoutDaftarPesanan = findViewById(R.id.layoutDaftarPesanan);
        tvPesananKosong = findViewById(R.id.tvPesananKosong);

        // Atur warna status bar dan navigation bar
        getWindow().setStatusBarColor(Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(Color.rgb(247, 248, 245));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        // Setup Bottom Navigation (Tab Pesanan aktif)
        setupBottomNavigation();

        // Muat daftar pesanan dari SQLite
        tampilkanDaftarPesanan();
    }

    @Override
    protected void onResume() {
        super.onResume();
        tampilkanDaftarPesanan();
    }

    private void tampilkanDaftarPesanan() {
        layoutDaftarPesanan.removeAllViews();

        if (!sessionManager.isLoggedIn()) {
            tvPesananKosong.setText("Silakan login terlebih dahulu untuk melihat daftar pesanan Anda.");
            tvPesananKosong.setVisibility(View.VISIBLE);
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        // Jika admin, bisa lihat semua pesanan. Jika customer, lihat pesanan miliknya sendiri.
        if (sessionManager.isAdmin()) {
            cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PESANAN + " ORDER BY " + DatabaseHelper.COL_PESANAN_ID + " DESC", null);
        } else {
            cursor = db.query(DatabaseHelper.TABLE_PESANAN, null,
                    DatabaseHelper.COL_PESANAN_USER_ID + "=?",
                    new String[]{String.valueOf(sessionManager.getUserId())},
                    null, null, DatabaseHelper.COL_PESANAN_ID + " DESC");
        }

        if (cursor == null || cursor.getCount() == 0) {
            tvPesananKosong.setText("Belum ada pesanan yang dibuat.\nSilakan lakukan checkout belanjaan Anda.");
            tvPesananKosong.setVisibility(View.VISIBLE);
            if (cursor != null) cursor.close();
            db.close();
            return;
        }

        tvPesananKosong.setVisibility(View.GONE);

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_ID));
            String namaPenerima = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_NAMA));
            String telepon = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TELEPON));
            String alamat = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_ALAMAT));
            int totalHarga = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TOTAL));
            String tanggal = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TANGGAL));
            String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_STATUS));

            View item = LayoutInflater.from(this).inflate(R.layout.item_pesanan, layoutDaftarPesanan, false);

            TextView tvId = item.findViewById(R.id.tvIdPesanan);
            TextView tvStatus = item.findViewById(R.id.tvStatusPesanan);
            TextView tvTanggal = item.findViewById(R.id.tvTanggalPesanan);
            TextView tvPenerima = item.findViewById(R.id.tvPenerimaPesanan);
            TextView tvAlamat = item.findViewById(R.id.tvAlamatPesanan);
            TextView tvTotal = item.findViewById(R.id.tvTotalPesanan);

            tvId.setText("Pesanan #" + id);
            tvStatus.setText(status != null ? status : "Menunggu Pembayaran");
            applyStatusStyle(tvStatus, status);

            tvTanggal.setText("Tanggal: " + (tanggal != null ? tanggal : "-"));
            tvPenerima.setText("Penerima: " + namaPenerima + " (" + telepon + ")");
            tvAlamat.setText("Alamat: " + alamat);
            tvTotal.setText("Rp" + String.format("%,d", totalHarga).replace(',', '.'));

            layoutDaftarPesanan.addView(item);
        }

        cursor.close();
        db.close();
    }

    public static void applyStatusStyle(TextView tvStatus, String status) {
        if (status == null) status = "Menunggu Pembayaran";

        int textColor;
        int bgColor;

        switch (status.toLowerCase()) {
            case "sudah dibayar":
            case "cod - diproses":
                textColor = Color.parseColor("#1D4ED8"); // Blue
                bgColor = Color.parseColor("#DBEAFE");
                break;
            case "sedang dikirim":
                textColor = Color.parseColor("#7C3AED"); // Purple
                bgColor = Color.parseColor("#EDE9FE");
                break;
            case "selesai":
                textColor = Color.parseColor("#16834A"); // Green
                bgColor = Color.parseColor("#DCFCE7");
                break;
            case "dibatalkan":
                textColor = Color.parseColor("#DC2626"); // Red
                bgColor = Color.parseColor("#FEE2E2");
                break;
            case "menunggu pembayaran":
            default:
                textColor = Color.parseColor("#D97706"); // Orange/Amber
                bgColor = Color.parseColor("#FEF3C7");
                break;
        }

        tvStatus.setTextColor(textColor);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(16);
        drawable.setColor(bgColor);
        tvStatus.setBackground(drawable);
    }

    private void setupBottomNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(PesananActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navKategori).setOnClickListener(v -> {
            startActivity(new Intent(PesananActivity.this, Kategori.class));
            finish();
        });

        findViewById(R.id.navKeranjang).setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(PesananActivity.this, Keranjang.class));
                finish();
            } else {
                Toast.makeText(this, "Silakan login terlebih dahulu.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(PesananActivity.this, LoginActivity.class));
            }
        });

        findViewById(R.id.navPesanan).setOnClickListener(v -> {
            Toast.makeText(this, "Kamu sedang di halaman Pesanan", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            startActivity(new Intent(PesananActivity.this, ProfilActivity.class));
            finish();
        });
    }
}
