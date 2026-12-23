package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfilActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    private LinearLayout layoutBelumLogin, layoutSudahLogin;
    private TextView tvNamaProfil, tvUsernameProfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        sessionManager = new SessionManager(this);

        layoutBelumLogin = findViewById(R.id.layoutBelumLogin);
        layoutSudahLogin = findViewById(R.id.layoutSudahLogin);

        tvNamaProfil = findViewById(R.id.tvNamaProfil);
        tvUsernameProfil = findViewById(R.id.tvUsernameProfil);

        Button btnMasukLogin = findViewById(R.id.btnMasukLogin);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnMasukLogin.setOnClickListener(v -> {
            startActivity(new Intent(ProfilActivity.this, LoginActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(this, "Anda telah logout.", Toast.LENGTH_SHORT).show();
            tampilkanStatusProfil();
        });

        // Bottom Navigation (Standardized)
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navKategori).setOnClickListener(v -> {
            startActivity(new Intent(this, Kategori.class));
        });

        findViewById(R.id.navKeranjang).setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(this, Keranjang.class));
            } else {
                Toast.makeText(this, "Silakan login terlebih dahulu untuk mengakses keranjang.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        findViewById(R.id.navPesanan).setOnClickListener(v -> {
            startActivity(new Intent(ProfilActivity.this, PesananActivity.class));
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            Toast.makeText(this, "Kamu sedang di halaman Profil", Toast.LENGTH_SHORT).show();
        });

        tampilkanStatusProfil();
    }

    @Override
    protected void onResume() {
        super.onResume();
        tampilkanStatusProfil();
    }

    private void tampilkanStatusProfil() {
        if (sessionManager.isLoggedIn()) {
            layoutBelumLogin.setVisibility(View.GONE);
            layoutSudahLogin.setVisibility(View.VISIBLE);

            tvNamaProfil.setText(sessionManager.getUsername());
            tvUsernameProfil.setText("@" + sessionManager.getUsername());
        } else {
            layoutBelumLogin.setVisibility(View.VISIBLE);
            layoutSudahLogin.setVisibility(View.GONE);
        }
    }
}
