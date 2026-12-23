package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class Kategori extends AppCompatActivity {

    private EditText Search;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private LinearLayout layoutDaftarProdukKategori;
    private TextView tvKategoriKosong;

    private String kategoriDipilih = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kategori);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        Search = findViewById(R.id.etSearchKategori);
        layoutDaftarProdukKategori = findViewById(R.id.layoutDaftarProdukKategori);
        tvKategoriKosong = findViewById(R.id.tvKategoriKosong);

        // Cek Intent Extra jika dibuka dari Home ("Lihat semua" atau Kategori Spesifik)
        String extraKat = getIntent().getStringExtra("kategori");
        if (extraKat != null && !extraKat.isEmpty()) {
            kategoriDipilih = extraKat;
        }

        Search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadProdukKategori(s.toString().trim(), kategoriDipilih);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnCariKategori).setOnClickListener(v -> {
            String keyword = Search.getText().toString().trim();
            loadProdukKategori(keyword, kategoriDipilih);
        });

        findViewById(R.id.kategoriNugget).setOnClickListener(v -> pilihKategori("Nugget"));
        findViewById(R.id.kategoriSosis).setOnClickListener(v -> pilihKategori("Sosis"));
        findViewById(R.id.kategoriKentang).setOnClickListener(v -> pilihKategori("Kentang"));
        findViewById(R.id.kategoriDimsum).setOnClickListener(v -> pilihKategori("Dimsum"));

        // Bottom Navigation (Standardized)
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(Kategori.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navKategori).setOnClickListener(v ->
                Toast.makeText(this, "Kamu sedang di halaman Kategori", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.navKeranjang).setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(Kategori.this, Keranjang.class));
            } else {
                Toast.makeText(this, "Silakan login terlebih dahulu untuk mengakses keranjang.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Kategori.this, LoginActivity.class));
            }
        });

        findViewById(R.id.navPesanan).setOnClickListener(v -> {
            startActivity(new Intent(Kategori.this, PesananActivity.class));
        });

        findViewById(R.id.navProfil).setOnClickListener(v ->
                startActivity(new Intent(Kategori.this, ProfilActivity.class))
        );

        loadProdukKategori(null, kategoriDipilih);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProdukKategori(Search.getText().toString().trim(), kategoriDipilih);
    }

    private void pilihKategori(String kategori) {
        if (kategoriDipilih.equalsIgnoreCase(kategori)) {
            kategoriDipilih = "Semua";
            Toast.makeText(this, "Menampilkan semua kategori", Toast.LENGTH_SHORT).show();
        } else {
            kategoriDipilih = kategori;
            Toast.makeText(this, "Kategori: " + kategori, Toast.LENGTH_SHORT).show();
        }
        loadProdukKategori(Search.getText().toString().trim(), kategoriDipilih);
    }

    private void loadProdukKategori(String keyword, String kategori) {
        layoutDaftarProdukKategori.removeAllViews();

        List<Produk> listProduk;
        if (keyword != null && !keyword.isEmpty()) {
            listProduk = dbHelper.searchProduk(keyword);
        } else if (kategori != null && !kategori.equalsIgnoreCase("Semua")) {
            listProduk = dbHelper.getProdukByKategori(kategori);
        } else {
            listProduk = dbHelper.getAllProduk();
        }

        if (listProduk == null || listProduk.isEmpty()) {
            tvKategoriKosong.setVisibility(View.VISIBLE);
            return;
        }

        tvKategoriKosong.setVisibility(View.GONE);

        LinearLayout rowLayout = null;
        for (int i = 0; i < listProduk.size(); i++) {
            if (i % 2 == 0) {
                rowLayout = new LinearLayout(this);
                rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                layoutDaftarProdukKategori.addView(rowLayout);
            }

            final Produk produk = listProduk.get(i);
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_produk_customer, rowLayout, false);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f
            );
            itemView.setLayoutParams(lp);

            ImageView imgProduk = itemView.findViewById(R.id.imgProdukCustomer);
            TextView tvNama = itemView.findViewById(R.id.tvNamaProdukCustomer);
            TextView tvKategori = itemView.findViewById(R.id.tvKategoriProdukCustomer);
            TextView tvStok = itemView.findViewById(R.id.tvStokProdukCustomer);
            TextView tvHarga = itemView.findViewById(R.id.tvHargaProdukCustomer);
            TextView btnTambahKeranjang = itemView.findViewById(R.id.btnTambahKeranjangCustomer);

            AdminActivity.loadProdukImage(imgProduk, produk);
            tvNama.setText(produk.getNama());
            tvKategori.setText(produk.getKategori() != null ? produk.getKategori() : "Frozen Food");
            tvStok.setText(produk.getBerat() != null && !produk.getBerat().isEmpty() ? produk.getBerat() : "Tersedia");
            tvHarga.setText("Rp" + String.format("%,d", produk.getHarga()).replace(',', '.'));

            itemView.setOnClickListener(v -> bukaDetail(produk));

            btnTambahKeranjang.setOnClickListener(v -> {
                if (!sessionManager.isLoggedIn()) {
                    Toast.makeText(this, "Silakan login terlebih dahulu untuk memasukkan produk ke keranjang!", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(Kategori.this, LoginActivity.class));
                    return;
                }

                dbHelper.tambahKeranjang(produk.getId(), produk.getNama(), produk.getHarga(), produk.getGambarUri(), 1);
                KeranjangHelper.tambahProduk(this, String.valueOf(produk.getId()),
                        produk.getNama(), produk.getHarga(), produk.getGambarUri(), 1);

                Toast.makeText(this, produk.getNama() + " ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
            });

            if (rowLayout != null) {
                rowLayout.addView(itemView);
            }
        }

        if (listProduk.size() % 2 != 0 && rowLayout != null) {
            View dummyView = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f
            );
            dummyView.setLayoutParams(lp);
            rowLayout.addView(dummyView);
        }
    }

    private void bukaDetail(Produk produk) {
        Intent intent = new Intent(Kategori.this, DetailProduk.class);
        intent.putExtra("id", produk.getId());
        intent.putExtra("nama", produk.getNama());
        intent.putExtra("harga", produk.getHarga());
        intent.putExtra("gambarUri", produk.getGambarUri());
        intent.putExtra("kategori", produk.getKategori());
        intent.putExtra("deskripsi", produk.getDeskripsi());
        intent.putExtra("stok", produk.getBerat() != null && !produk.getBerat().isEmpty() ? produk.getBerat() : "Tersedia");
        startActivity(intent);
    }
}
