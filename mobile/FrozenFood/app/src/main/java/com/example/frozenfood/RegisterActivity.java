package com.example.frozenfood;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etUsernameRegister);
        etPassword = findViewById(R.id.etPasswordRegister);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView btnKeLogin = findViewById(R.id.btnKeLogin);

        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            int userCount = dbHelper.getUserCount();
            String role = (userCount == 0) ? "admin" : "customer";

            User userBaru = new User(username, password, role);
            boolean success = dbHelper.registerUser(userBaru);

            if (success) {
                String roleMsg = role.equalsIgnoreCase("admin") ? "sebagai Admin" : "sebagai Customer";
                Toast.makeText(this, "Registrasi berhasil (" + roleMsg + ")! Silakan login.", Toast.LENGTH_LONG).show();

                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                intent.putExtra("username", username);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Username sudah digunakan, coba username lain.", Toast.LENGTH_SHORT).show();
            }
        });

        btnKeLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }
}
