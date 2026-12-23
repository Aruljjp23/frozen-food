package com.example.frozenfood;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class AdminUserActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private LinearLayout layoutDaftarUserAdmin;
    private TextView tvKosongUserAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        layoutDaftarUserAdmin = findViewById(R.id.layoutDaftarUserAdmin);
        tvKosongUserAdmin = findViewById(R.id.tvKosongUserAdmin);

        findViewById(R.id.btnKembaliAdminUser).setOnClickListener(v -> finish());

        loadDaftarUser();
    }

    private void loadDaftarUser() {
        layoutDaftarUserAdmin.removeAllViews();

        List<User> listUser = dbHelper.getAllUsers();

        if (listUser == null || listUser.isEmpty()) {
            tvKosongUserAdmin.setVisibility(View.VISIBLE);
            return;
        }

        tvKosongUserAdmin.setVisibility(View.GONE);

        for (final User user : listUser) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_user_admin, layoutDaftarUserAdmin, false);

            TextView tvNama = itemView.findViewById(R.id.tvNamaUserAdmin);
            TextView tvUsername = itemView.findViewById(R.id.tvUsernameUserAdmin);
            TextView tvRole = itemView.findViewById(R.id.tvRoleUserAdmin);

            TextView btnUbahRole = itemView.findViewById(R.id.btnUbahRoleUserAdmin);
            TextView btnHapus = itemView.findViewById(R.id.btnHapusUserAdmin);

            tvNama.setText(user.getUsername());
            tvUsername.setText("@" + user.getUsername());
            tvRole.setText("Role: " + user.getRole().toUpperCase());

            // Ubah Role
            btnUbahRole.setOnClickListener(v -> showDialogUbahRole(user));

            // Hapus User
            btnHapus.setOnClickListener(v -> showDialogHapusUser(user));

            layoutDaftarUserAdmin.addView(itemView);
        }
    }

    private void showDialogUbahRole(final User user) {
        final String currentRole = user.getRole();
        final String newRole = "admin".equalsIgnoreCase(currentRole) ? "customer" : "admin";

        new AlertDialog.Builder(this)
                .setTitle("Ubah Role User")
                .setMessage("Ubah role '" + user.getUsername() + "' dari " + currentRole.toUpperCase() + " menjadi " + newRole.toUpperCase() + "?")
                .setPositiveButton("Ya, Ubah", (dialog, which) -> {
                    int rows = dbHelper.updateUserRole(user.getId(), newRole);
                    if (rows > 0) {
                        Toast.makeText(AdminUserActivity.this, "Role " + user.getUsername() + " diubah menjadi " + newRole.toUpperCase(), Toast.LENGTH_SHORT).show();
                        loadDaftarUser();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDialogHapusUser(final User user) {
        // Cegah admin menghapus dirinya sendiri
        if (sessionManager.getUserId() == user.getId()) {
            Toast.makeText(this, "Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif!", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Hapus User")
                .setMessage("Apakah Anda yakin ingin menghapus user '" + user.getUsername() + "'?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    int rows = dbHelper.deleteUser(user.getId());
                    if (rows > 0) {
                        Toast.makeText(AdminUserActivity.this, "User '" + user.getUsername() + "' berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        loadDaftarUser();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
