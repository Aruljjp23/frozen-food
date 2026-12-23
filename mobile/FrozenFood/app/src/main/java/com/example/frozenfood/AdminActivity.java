package com.example.frozenfood;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etSearchAdmin;
    private LinearLayout layoutDaftarProdukAdmin;
    private TextView tvProdukKosongAdmin;

    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Uri currentSelectedImageUri = null;
    private ImageView imgPreviewForm;
    private TextView tvInfoGambarForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);

        getWindow().setStatusBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247, 248, 245));
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        etSearchAdmin = findViewById(R.id.etSearchAdmin);
        layoutDaftarProdukAdmin = findViewById(R.id.layoutDaftarProdukAdmin);
        tvProdukKosongAdmin = findViewById(R.id.tvProdukKosongAdmin);

        findViewById(R.id.btnKembaliAdmin).setOnClickListener(v -> finish());

        // Inisialisasi Image Picker untuk HP / Laptop / PC storage
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (Exception ignored) {}
                            currentSelectedImageUri = uri;
                            if (imgPreviewForm != null) {
                                imgPreviewForm.setImageURI(uri);
                                if (tvInfoGambarForm != null) {
                                    tvInfoGambarForm.setText("Gambar dipilih dari galeri/penyimpanan");
                                }
                            }
                        }
                    }
                }
        );

        // CREATE: Tombol + Tambah Produk
        findViewById(R.id.btnTambahProdukAdmin).setOnClickListener(v -> {
            if (isFinishing() || isDestroyed()) return;
            showDialogFormProduk(null);
        });

        // READ: Pencarian Admin
        findViewById(R.id.btnSearchAdmin).setOnClickListener(v -> {
            if (isFinishing() || isDestroyed()) return;
            loadProdukAdmin(etSearchAdmin.getText().toString().trim());
        });

        etSearchAdmin.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isFinishing() || isDestroyed()) return;
                loadProdukAdmin(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadProdukAdmin(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        loadProdukAdmin(etSearchAdmin.getText().toString().trim());
    }

    // READ (SQLite Database Query & Render UI Admin)
    private void loadProdukAdmin(String keyword) {
        if (isFinishing() || isDestroyed()) return;
        layoutDaftarProdukAdmin.removeAllViews();

        List<Produk> listProduk;
        if (keyword != null && !keyword.isEmpty()) {
            listProduk = dbHelper.searchProduk(keyword);
        } else {
            listProduk = dbHelper.getAllProduk();
        }

        if (listProduk == null || listProduk.isEmpty()) {
            tvProdukKosongAdmin.setVisibility(View.VISIBLE);
            return;
        }

        tvProdukKosongAdmin.setVisibility(View.GONE);

        for (final Produk produk : listProduk) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_produk_admin, layoutDaftarProdukAdmin, false);

            TextView tvNama = itemView.findViewById(R.id.tvNamaProdukAdmin);
            TextView tvKategoriStok = itemView.findViewById(R.id.tvKategoriStokAdmin);
            TextView tvHarga = itemView.findViewById(R.id.tvHargaProdukAdmin);

            TextView btnEdit = itemView.findViewById(R.id.btnEditProdukAdmin);
            TextView btnHapus = itemView.findViewById(R.id.btnHapusProdukAdmin);

            tvNama.setText(produk.getNama());
            String infoBeratStok = (produk.getKategori() != null ? produk.getKategori() : "Frozen Food")
                    + " • " + (produk.getBerat() != null && !produk.getBerat().isEmpty() ? produk.getBerat() : "500 gram")
                    + " • Stok: " + produk.getStokJumlah();
            tvKategoriStok.setText(infoBeratStok);
            tvHarga.setText("Rp" + String.format("%,d", produk.getHarga()).replace(',', '.'));

            // UPDATE
            btnEdit.setOnClickListener(v -> {
                if (isFinishing() || isDestroyed()) return;
                showDialogFormProduk(produk);
            });

            // DELETE
            btnHapus.setOnClickListener(v -> {
                if (isFinishing() || isDestroyed()) return;
                showDialogHapusProduk(produk);
            });

            layoutDaftarProdukAdmin.addView(itemView);
        }
    }

    // CREATE & UPDATE (Form Dialog Produk)
    private void showDialogFormProduk(final Produk produkEdit) {
        if (isFinishing() || isDestroyed()) return;
        final boolean isEdit = (produkEdit != null);

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_form_produk, null);

        imgPreviewForm = dialogView.findViewById(R.id.imgPreviewForm);
        tvInfoGambarForm = dialogView.findViewById(R.id.tvInfoGambarForm);
        Button btnPilihGambar = dialogView.findViewById(R.id.btnPilihGambarForm);
        EditText etNama = dialogView.findViewById(R.id.etNamaForm);
        EditText etHarga = dialogView.findViewById(R.id.etHargaForm);
        Spinner spinnerKategori = dialogView.findViewById(R.id.spinnerKategoriForm);
        EditText etBerat = dialogView.findViewById(R.id.etBeratForm);
        EditText etStokJumlah = dialogView.findViewById(R.id.etStokJumlahForm);
        EditText etDeskripsi = dialogView.findViewById(R.id.etDeskripsiForm);

        String[] listKategori = new String[]{"Nugget", "Sosis", "Kentang", "Dimsum", "Seafood", "Olahan Ayam"};
        ArrayAdapter<String> adapterKategori = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listKategori);
        spinnerKategori.setAdapter(adapterKategori);

        currentSelectedImageUri = null;

        if (isEdit) {
            etNama.setText(produkEdit.getNama());
            etHarga.setText(String.valueOf(produkEdit.getHarga()));
            etBerat.setText(produkEdit.getBerat());
            etStokJumlah.setText(String.valueOf(produkEdit.getStokJumlah()));
            etDeskripsi.setText(produkEdit.getDeskripsi());

            if (produkEdit.getGambarUri() != null && !produkEdit.getGambarUri().isEmpty()) {
                try {
                    currentSelectedImageUri = Uri.parse(produkEdit.getGambarUri());
                    imgPreviewForm.setImageURI(currentSelectedImageUri);
                    tvInfoGambarForm.setText("Gambar dipilih dari penyimpanan");
                } catch (Exception e) {
                    imgPreviewForm.setImageDrawable(null);
                    tvInfoGambarForm.setText("Gambar belum ada");
                }
            } else {
                imgPreviewForm.setImageDrawable(null);
                tvInfoGambarForm.setText("Gambar belum ada");
            }

            if (produkEdit.getKategori() != null) {
                for (int i = 0; i < listKategori.length; i++) {
                    if (listKategori[i].equalsIgnoreCase(produkEdit.getKategori())) {
                        spinnerKategori.setSelection(i);
                        break;
                    }
                }
            }
        } else {
            imgPreviewForm.setImageDrawable(null);
            tvInfoGambarForm.setText("Gambar belum ada");
        }

        btnPilihGambar.setOnClickListener(v -> {
            if (isFinishing() || isDestroyed()) return;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Produk" : "Tambah Produk Baru");
        builder.setView(dialogView);

        builder.setPositiveButton(isEdit ? "Simpan Perubahan" : "Tambah Produk", (dialog, which) -> {
            if (isFinishing() || isDestroyed()) return;
            String nama = etNama.getText().toString().trim();
            String hargaStr = etHarga.getText().toString().trim();
            String kategori = spinnerKategori.getSelectedItem().toString();
            String berat = etBerat.getText().toString().trim();
            String stokJumlahStr = etStokJumlah.getText().toString().trim();
            String deskripsi = etDeskripsi.getText().toString().trim();

            if (nama.isEmpty() || hargaStr.isEmpty()) {
                Toast.makeText(AdminActivity.this, "Nama dan harga wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            int harga = Integer.parseInt(hargaStr);
            int stokJumlah = stokJumlahStr.isEmpty() ? 10 : Integer.parseInt(stokJumlahStr);
            String gambarUriStr = (currentSelectedImageUri != null) ? currentSelectedImageUri.toString() : "";

            if (isEdit) {
                // UPDATE
                produkEdit.setNama(nama);
                produkEdit.setHarga(harga);
                produkEdit.setKategori(kategori);
                produkEdit.setBerat(berat.isEmpty() ? "500 gram" : berat);
                produkEdit.setStokJumlah(stokJumlah);
                produkEdit.setDeskripsi(deskripsi);
                produkEdit.setGambarUri(gambarUriStr);

                int rows = dbHelper.updateProduk(produkEdit);
                if (rows > 0) {
                    Toast.makeText(AdminActivity.this, "Produk '" + nama + "' berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // CREATE
                Produk produkBaru = new Produk(
                        nama,
                        harga,
                        gambarUriStr,
                        kategori,
                        deskripsi.isEmpty() ? "Produk Frozen Food berkualitas." : deskripsi,
                        berat.isEmpty() ? "500 gram" : berat,
                        stokJumlah
                );

                long result = dbHelper.insertProduk(produkBaru);
                if (result > 0) {
                    Toast.makeText(AdminActivity.this, "Produk '" + nama + "' berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                }
            }

            loadProdukAdmin(etSearchAdmin.getText().toString().trim());
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // DELETE (Konfirmasi Hapus Produk)
    private void showDialogHapusProduk(final Produk produk) {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Hapus Produk")
                .setMessage("Apakah Anda yakin ingin menghapus produk '" + produk.getNama() + "'?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    if (isFinishing() || isDestroyed()) return;
                    int rows = dbHelper.deleteProduk(produk.getId());
                    if (rows > 0) {
                        Toast.makeText(AdminActivity.this, "Produk '" + produk.getNama() + "' berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        loadProdukAdmin(etSearchAdmin.getText().toString().trim());
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    public static void loadProdukImage(ImageView imageView, Produk produk) {
        if (produk.getGambarUri() != null && !produk.getGambarUri().isEmpty()) {
            try {
                imageView.setImageURI(Uri.parse(produk.getGambarUri()));
                return;
            } catch (Exception ignored) {}
        }
        imageView.setImageResource(0); // Kosongkan (blank) jika belum ada gambar yang ditambahkan admin
    }
}
