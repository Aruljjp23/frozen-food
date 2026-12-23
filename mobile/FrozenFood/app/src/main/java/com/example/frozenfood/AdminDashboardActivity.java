package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        sessionManager = new SessionManager(this);

        // Keamanan: Cek apakah benar-benar admin
        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            Toast.makeText(this, "Akses ditolak! Khusus Admin.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView tvWelcomeAdmin = findViewById(R.id.tvWelcomeAdmin);
        Button btnLogout = findViewById(R.id.btnLogoutAdminDashboard);

        tvWelcomeAdmin.setText("Selamat Datang, " + sessionManager.getUsername() + "!");

        // Card 1: Kelola Data Produk (CRUD Produk)
        findViewById(R.id.cardKelolaProduk).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminActivity.class));
        });

        // Card 2: Kelola Pesanan & Pembayaran Admin
        findViewById(R.id.cardKelolaPesanan).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminPesananActivity.class));
        });

        // Card 3: Kelola Data User (CRUD User)
        findViewById(R.id.cardKelolaUser).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminUserActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(this, "Admin berhasil logout.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
            finish();
        });
    }
}
