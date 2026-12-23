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

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private LinearLayout layoutDaftarProduk;
    private TextView tvProdukKosong;

    private String kategoriAktif = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        etSearch = findViewById(R.id.etSearch);
        layoutDaftarProduk = findViewById(R.id.layoutDaftarProduk);
        tvProdukKosong = findViewById(R.id.tvProdukKosong);

        // Pencarian Customer
        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            loadProdukFromDatabase(keyword, kategoriAktif);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadProdukFromDatabase(s.toString().trim(), kategoriAktif);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Filter Kategori Langsung di Halaman Home
        findViewById(R.id.btnNugget).setOnClickListener(v -> filterKategori("Nugget"));
        findViewById(R.id.btnSosis).setOnClickListener(v -> filterKategori("Sosis"));
        findViewById(R.id.btnSeafood).setOnClickListener(v -> filterKategori("Seafood"));
        findViewById(R.id.btnKentang).setOnClickListener(v -> filterKategori("Kentang"));
        findViewById(R.id.btnAyam).setOnClickListener(v -> filterKategori("Olahan Ayam"));

        // "Lihat semua" di samping kanan tulisan Kategori -> Buka Halaman Kategori
        findViewById(R.id.btnLihatSemuaKategori).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, Kategori.class));
        });

        // "Lihat semua" di samping kanan tulisan Produk Pilihan -> Tampilkan semua produk di Home
        findViewById(R.id.btnLihatSemua).setOnClickListener(v -> filterKategori(null));

        // Bottom Navigation
        findViewById(R.id.navHome).setOnClickListener(v ->
                Toast.makeText(this, "Kamu sedang di halaman Home", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.navKategori).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, Kategori.class));
        });

        findViewById(R.id.navKeranjang).setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(MainActivity.this, Keranjang.class));
            } else {
                Toast.makeText(this, "Silakan login terlebih dahulu untuk melihat keranjang.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        findViewById(R.id.navPesanan).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, PesananActivity.class));
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfilActivity.class));
        });

        // Load data produk dari database SQLite
        loadProdukFromDatabase(null, null);
    }

    private void filterKategori(String kategori) {
        kategoriAktif = kategori;
        if (kategori == null) {
            Toast.makeText(this, "Menampilkan semua produk", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Filter Kategori: " + kategori, Toast.LENGTH_SHORT).show();
        }
        loadProdukFromDatabase(etSearch.getText().toString().trim(), kategoriAktif);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProdukFromDatabase(etSearch.getText().toString().trim(), kategoriAktif);
    }

    // Tampilkan daftar produk customer dari SQLite
    private void loadProdukFromDatabase(String keyword, String kategori) {
        layoutDaftarProduk.removeAllViews();

        List<Produk> listProduk;
        if (keyword != null && !keyword.isEmpty()) {
            listProduk = dbHelper.searchProduk(keyword);
        } else if (kategori != null && !kategori.isEmpty()) {
            listProduk = dbHelper.getProdukByKategori(kategori);
        } else {
            listProduk = dbHelper.getAllProduk();
        }

        if (listProduk == null || listProduk.isEmpty()) {
            tvProdukKosong.setText("Belum ada produk yang tersedia saat ini.\n(Admin belum menambahkan produk)");
            tvProdukKosong.setVisibility(View.VISIBLE);
            return;
        }

        tvProdukKosong.setVisibility(View.GONE);

        // Render Produk Customer (2 kolom per baris)
        LinearLayout rowLayout = null;
        for (int i = 0; i < listProduk.size(); i++) {
            if (i % 2 == 0) {
                rowLayout = new LinearLayout(this);
                rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                layoutDaftarProduk.addView(rowLayout);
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

            // Click Card -> Open DetailProduk
            itemView.setOnClickListener(v -> bukaDetail(produk));

            // Click "+" -> Cek Login dulu sebelum Tambah ke Keranjang
            btnTambahKeranjang.setOnClickListener(v -> {
                if (!sessionManager.isLoggedIn()) {
                    Toast.makeText(this, "Silakan login terlebih dahulu untuk memasukkan produk ke keranjang!", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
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

        // Dummy view jika ganjil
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
        Intent intent = new Intent(MainActivity.this, DetailProduk.class);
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
