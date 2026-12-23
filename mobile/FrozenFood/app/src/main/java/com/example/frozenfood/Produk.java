package com.example.frozenfood;

public class Produk {
    private int id;
    private String nama;
    private int harga;
    private String gambarUri; // 1 sumber gambar dari penyimpanan galeri HP / PC
    private String kategori;
    private String deskripsi;
    private String berat; // Contoh: "500 gram", "1 kg"
    private int stokJumlah; // Jumlah angka stok inventaris, contoh: 50

    public Produk() {
    }

    public Produk(int id, String nama, int harga, String gambarUri, String kategori, String deskripsi, String berat, int stokJumlah) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.gambarUri = gambarUri;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.berat = berat;
        this.stokJumlah = stokJumlah;
    }

    public Produk(String nama, int harga, String gambarUri, String kategori, String deskripsi, String berat, int stokJumlah) {
        this.nama = nama;
        this.harga = harga;
        this.gambarUri = gambarUri;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.berat = berat;
        this.stokJumlah = stokJumlah;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public String getGambarUri() {
        return gambarUri;
    }

    public void setGambarUri(String gambarUri) {
        this.gambarUri = gambarUri;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getBerat() {
        return berat;
    }

    public void setBerat(String berat) {
        this.berat = berat;
    }

    public int getStokJumlah() {
        return stokJumlah;
    }

    public void setStokJumlah(int stokJumlah) {
        this.stokJumlah = stokJumlah;
    }
}
