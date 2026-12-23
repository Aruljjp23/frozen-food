package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

public class Checkout extends AppCompatActivity {

    private EditText etNamaCustomer;
    private EditText etNomorTelepon;
    private EditText etAlamat;

    private TextView tvCheckoutSubtotal;
    private TextView tvCheckoutTotal;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;
    private int totalBelanja = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Silakan login terlebih dahulu untuk membuat pesanan!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        etNamaCustomer = findViewById(R.id.etNamaCustomer);
        etNomorTelepon = findViewById(R.id.etNomorTelepon);
        etAlamat = findViewById(R.id.etAlamat);

        if (sessionManager.getUsername() != null && !sessionManager.getUsername().isEmpty()) {
            etNamaCustomer.setText(sessionManager.getUsername());
        }

        tvCheckoutSubtotal = findViewById(R.id.tvCheckoutSubtotal);
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);

        tampilkanRingkasan();

        findViewById(R.id.btnKembaliCheckout).setOnClickListener(v -> finish());

        findViewById(R.id.btnLanjutPembayaran).setOnClickListener(v -> {
            String nama = etNamaCustomer.getText().toString().trim();
            String telepon = etNomorTelepon.getText().toString().trim();
            String alamat = etAlamat.getText().toString().trim();

            if (nama.isEmpty()) {
                etNamaCustomer.setError("Nama penerima harus diisi");
                etNamaCustomer.requestFocus();
                return;
            }

            if (telepon.isEmpty()) {
                etNomorTelepon.setError("Nomor telepon harus diisi");
                etNomorTelepon.requestFocus();
                return;
            }

            if (alamat.isEmpty()) {
                etAlamat.setError("Alamat harus diisi");
                etAlamat.requestFocus();
                return;
            }

            String tanggal = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            long idPesanan = dbHelper.tambahPesanan(
                    sessionManager.getUserId(),
                    nama,
                    telepon,
                    alamat,
                    totalBelanja,
                    tanggal,
                    "Menunggu Pembayaran"
            );

            if (idPesanan != -1) {
                // Kurangi stok produk di database SQLite sesuai jumlah yang dipesan customer di keranjang
                JSONObject keranjang = KeranjangHelper.ambilKeranjang(this);
                Iterator<String> keys = keranjang.keys();
                while (keys.hasNext()) {
                    String idStr = keys.next();
                    JSONObject produkObj = keranjang.optJSONObject(idStr);
                    if (produkObj != null) {
                        int produkId = 0;
                        try {
                            produkId = Integer.parseInt(idStr);
                        } catch (Exception ignored) {}
                        int jumlahBeli = produkObj.optInt("jumlah", 1);
                        if (produkId > 0) {
                            dbHelper.kurangiStokProduk(produkId, jumlahBeli);
                        }
                    }
                }

                // Lanjut ke Halaman Pembayaran
                Intent intent = new Intent(Checkout.this, PembayaranActivity.class);
                intent.putExtra("idPesanan", idPesanan);
                intent.putExtra("totalHarga", totalBelanja);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Gagal memproses pesanan, coba lagi.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tampilkanRingkasan() {
        JSONObject keranjang = KeranjangHelper.ambilKeranjang(this);

        totalBelanja = 0;
        Iterator<String> keys = keranjang.keys();

        while (keys.hasNext()) {
            String id = keys.next();
            JSONObject produk = keranjang.optJSONObject(id);

            if (produk != null) {
                int harga = produk.optInt("harga", 0);
                int jumlah = produk.optInt("jumlah", 0);

                totalBelanja += harga * jumlah;
            }
        }

        tvCheckoutSubtotal.setText(formatRupiah(totalBelanja));
        tvCheckoutTotal.setText(formatRupiah(totalBelanja));
    }

    private String formatRupiah(int angka) {
        return "Rp" + String.format("%,d", angka).replace(',', '.');
    }
}
