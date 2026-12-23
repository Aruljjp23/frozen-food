package com.example.frozenfood;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AdminPesananActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout layoutDaftarPesananAdmin;
    private TextView tvKosongPesananAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_pesanan);

        dbHelper = new DatabaseHelper(this);

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));

        layoutDaftarPesananAdmin = findViewById(R.id.layoutDaftarPesananAdmin);
        tvKosongPesananAdmin = findViewById(R.id.tvKosongPesananAdmin);

        findViewById(R.id.btnKembaliAdminPesanan).setOnClickListener(v -> finish());

        loadDaftarPesanan();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        loadDaftarPesanan();
    }

    private void loadDaftarPesanan() {
        if (isFinishing() || isDestroyed()) return;
        layoutDaftarPesananAdmin.removeAllViews();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PESANAN + " ORDER BY " + DatabaseHelper.COL_PESANAN_ID + " DESC", null);

        if (cursor == null || cursor.getCount() == 0) {
            tvKosongPesananAdmin.setVisibility(View.VISIBLE);
            if (cursor != null) cursor.close();
            return;
        }

        tvKosongPesananAdmin.setVisibility(View.GONE);

        while (cursor.moveToNext()) {
            final long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_ID));
            String namaPenerima = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_NAMA));
            String telepon = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TELEPON));
            String alamat = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_ALAMAT));
            int totalHarga = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TOTAL));
            String tanggal = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_TANGGAL));
            final String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PESANAN_STATUS));

            View item = LayoutInflater.from(this).inflate(R.layout.item_pesanan_admin, layoutDaftarPesananAdmin, false);

            TextView tvId = item.findViewById(R.id.tvIdPesananAdmin);
            TextView tvStatus = item.findViewById(R.id.tvStatusPesananAdmin);
            TextView tvTanggal = item.findViewById(R.id.tvTanggalPesananAdmin);
            TextView tvPenerima = item.findViewById(R.id.tvPenerimaPesananAdmin);
            TextView tvAlamat = item.findViewById(R.id.tvAlamatPesananAdmin);
            TextView tvTotal = item.findViewById(R.id.tvTotalPesananAdmin);

            TextView btnUbahStatus = item.findViewById(R.id.btnUbahStatusPesananAdmin);
            TextView btnHapus = item.findViewById(R.id.btnHapusPesananAdmin);

            tvId.setText("Pesanan #" + id);
            tvStatus.setText(status != null ? status : "Menunggu Pembayaran");
            PesananActivity.applyStatusStyle(tvStatus, status);

            tvTanggal.setText("Tanggal: " + (tanggal != null ? tanggal : "-"));
            tvPenerima.setText("Penerima: " + namaPenerima + " (" + telepon + ")");
            tvAlamat.setText("Alamat: " + alamat);
            tvTotal.setText("Total: Rp" + String.format("%,d", totalHarga).replace(',', '.'));

            // Action Ubah Status
            btnUbahStatus.setOnClickListener(v -> showDialogUbahStatus(id, status));

            // Action Hapus Pesanan
            btnHapus.setOnClickListener(v -> showDialogHapusPesanan(id));

            layoutDaftarPesananAdmin.addView(item);
        }

        cursor.close();
    }

    private void showDialogUbahStatus(final long pesananId, String currentStatus) {
        if (isFinishing() || isDestroyed()) return;

        final String[] listStatus = new String[]{"Menunggu Pembayaran", "Sudah Dibayar", "Sedang Dikirim", "Selesai", "Dibatalkan"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ubah Status Pesanan #" + pesananId);

        builder.setItems(listStatus, (dialog, which) -> {
            if (isFinishing() || isDestroyed()) return;
            String statusDipilih = listStatus[which];
            int rows = dbHelper.updateStatusPesanan(pesananId, statusDipilih);
            if (rows > 0) {
                Toast.makeText(AdminPesananActivity.this, "Status Pesanan #" + pesananId + " diubah menjadi '" + statusDipilih + "'", Toast.LENGTH_SHORT).show();
                loadDaftarPesanan();
            }
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void showDialogHapusPesanan(final long pesananId) {
        if (isFinishing() || isDestroyed()) return;

        new AlertDialog.Builder(this)
                .setTitle("Hapus Pesanan")
                .setMessage("Apakah Anda yakin ingin menghapus data Pesanan #" + pesananId + " dari SQLite?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    if (isFinishing() || isDestroyed()) return;
                    int rows = dbHelper.deletePesanan(pesananId);
                    if (rows > 0) {
                        Toast.makeText(AdminPesananActivity.this, "Pesanan #" + pesananId + " berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        loadDaftarPesanan();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
