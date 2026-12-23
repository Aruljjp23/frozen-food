package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PembayaranActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private TextView tvIdPesananBayar, tvTotalTagihanBayar, tvInstruksiPembayaran;
    private RadioGroup rgMetodePembayaran;
    private RadioButton rbTransferBank, rbQrisEwallet, rbCOD;
    private Button btnKonfirmasiBayarSekarang;

    private long idPesanan = -1;
    private int totalHarga = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pembayaran);

        dbHelper = new DatabaseHelper(this);

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));

        idPesanan = getIntent().getLongExtra("idPesanan", -1);
        totalHarga = getIntent().getIntExtra("totalHarga", 0);

        tvIdPesananBayar = findViewById(R.id.tvIdPesananBayar);
        tvTotalTagihanBayar = findViewById(R.id.tvTotalTagihanBayar);
        tvInstruksiPembayaran = findViewById(R.id.tvInstruksiPembayaran);

        rgMetodePembayaran = findViewById(R.id.rgMetodePembayaran);
        rbTransferBank = findViewById(R.id.rbTransferBank);
        rbQrisEwallet = findViewById(R.id.rbQrisEwallet);
        rbCOD = findViewById(R.id.rbCOD);

        btnKonfirmasiBayarSekarang = findViewById(R.id.btnKonfirmasiBayarSekarang);

        if (idPesanan != -1) {
            tvIdPesananBayar.setText("PESANAN #" + idPesanan);
        } else {
            tvIdPesananBayar.setText("PESANAN BARU");
        }

        tvTotalTagihanBayar.setText("Rp" + String.format("%,d", totalHarga).replace(',', '.'));

        findViewById(R.id.btnKembaliPembayaran).setOnClickListener(v -> finish());

        // Update instruksi pembayaran saat metode diubah
        rgMetodePembayaran.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTransferBank) {
                tvInstruksiPembayaran.setText("Transfer Bank: Silakan transfer Rp" + formatRupiah(totalHarga) + " ke No. Rekening BCA: 1234567890 a/n Frozen Food Official.");
            } else if (checkedId == R.id.rbQrisEwallet) {
                tvInstruksiPembayaran.setText("QRIS/E-Wallet: Scan QRIS toko menggunakan GoPay/OVO/Dana/ShopeePay untuk membayar Rp" + formatRupiah(totalHarga) + ".");
            } else if (checkedId == R.id.rbCOD) {
                tvInstruksiPembayaran.setText("COD: Siapkan uang tunai sebesar Rp" + formatRupiah(totalHarga) + " saat kurir mengantarkan pesanan Anda.");
            }
        });

        // Konfirmasi Pembayaran
        btnKonfirmasiBayarSekarang.setOnClickListener(v -> {
            if (isFinishing() || isDestroyed()) return;

            String statusPesanan = "Sudah Dibayar";
            int selectedRadioId = rgMetodePembayaran.getCheckedRadioButtonId();

            if (selectedRadioId == R.id.rbCOD) {
                statusPesanan = "COD - Diproses";
            }

            // Update status pesanan di SQLite database
            if (idPesanan != -1) {
                dbHelper.updateStatusPesanan(idPesanan, statusPesanan);
            }

            // Bersihkan keranjang belanja setelah pembayaran berhasil
            dbHelper.bersihkanKeranjang();
            getSharedPreferences("keranjang_frozenbox", MODE_PRIVATE).edit().clear().apply();

            Toast.makeText(PembayaranActivity.this, "Pembayaran Berhasil! Pesanan Anda sedang diproses.", Toast.LENGTH_LONG).show();

            // Redirect ke Halaman Pesanan
            Intent intent = new Intent(PembayaranActivity.this, PesananActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private String formatRupiah(int angka) {
        return String.format("%,d", angka).replace(',', '.');
    }
}
