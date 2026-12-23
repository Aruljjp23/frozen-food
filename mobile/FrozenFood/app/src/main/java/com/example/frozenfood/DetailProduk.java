package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailProduk extends AppCompatActivity {

    private TextView tvJumlah;
    private int jumlah = 1;
    private String namaProduk;
    private int hargaProduk;
    private int produkId;
    private String gambarUri;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_produk);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        ImageView imgProduk = findViewById(R.id.imgDetailProduk);
        TextView tvNama = findViewById(R.id.tvNamaProduk);
        TextView tvHarga = findViewById(R.id.tvHargaProduk);
        TextView tvKategori = findViewById(R.id.tvKategoriProduk);
        TextView tvDeskripsi = findViewById(R.id.tvDeskripsiProduk);
        TextView tvStok = findViewById(R.id.tvStokProduk);

        TextView btnKembali = findViewById(R.id.btnKembaliDetail);
        TextView btnKurang = findViewById(R.id.btnKurang);
        TextView btnTambah = findViewById(R.id.btnTambah);
        tvJumlah = findViewById(R.id.tvJumlah);

        Button btnKeranjang = findViewById(R.id.btnTambahKeranjang);
        Button btnBeli = findViewById(R.id.btnBeliSekarang);

        produkId = getIntent().getIntExtra("id", 1);
        namaProduk = getIntent().getStringExtra("nama");
        hargaProduk = getIntent().getIntExtra("harga", 0);
        gambarUri = getIntent().getStringExtra("gambarUri");
        String kategori = getIntent().getStringExtra("kategori");
        String deskripsi = getIntent().getStringExtra("deskripsi");
        String stok = getIntent().getStringExtra("stok");

        Produk tempProduk = new Produk();
        tempProduk.setGambarUri(gambarUri);
        AdminActivity.loadProdukImage(imgProduk, tempProduk);

        tvNama.setText(namaProduk != null ? namaProduk : "Produk");
        tvHarga.setText("Rp" + String.format("%,d", hargaProduk).replace(',', '.'));
        tvKategori.setText(kategori != null ? kategori : "Frozen Food");
        tvDeskripsi.setText(deskripsi != null ? deskripsi : "Deskripsi produk.");
        tvStok.setText(stok != null ? stok : "Tersedia");

        btnKembali.setOnClickListener(v -> finish());

        btnKurang.setOnClickListener(v -> {
            if (jumlah > 1) {
                jumlah--;
                tvJumlah.setText(String.valueOf(jumlah));
            }
        });

        btnTambah.setOnClickListener(v -> {
            jumlah++;
            tvJumlah.setText(String.valueOf(jumlah));
        });

        btnKeranjang.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Silakan login terlebih dahulu untuk memasukkan produk ke keranjang!", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, LoginActivity.class));
                return;
            }

            dbHelper.tambahKeranjang(produkId, namaProduk, hargaProduk, gambarUri, jumlah);
            KeranjangHelper.tambahProduk(this, String.valueOf(produkId), namaProduk, hargaProduk, gambarUri, jumlah);

            Toast.makeText(this, jumlah + " " + namaProduk + " ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Keranjang.class));
        });

        btnBeli.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Silakan login terlebih dahulu untuk membeli produk!", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, LoginActivity.class));
                return;
            }

            dbHelper.tambahKeranjang(produkId, namaProduk, hargaProduk, gambarUri, jumlah);
            KeranjangHelper.tambahProduk(this, String.valueOf(produkId), namaProduk, hargaProduk, gambarUri, jumlah);

            startActivity(new Intent(this, Checkout.class));
        });
    }
}
