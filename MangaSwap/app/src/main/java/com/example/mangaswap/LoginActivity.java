package com.example.mangaswap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etPhone, etPassword;
    Button btnLogin;
    TextView tvGoRegister;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        // Si déjà connecté → aller direct à MainActivity
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        btnLogin.setOnClickListener(v -> tenterConnexion());

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void tenterConnexion() {
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 1. Champs vides (message précis + focus sur le bon champ)
        if (phone.isEmpty()) {
            etPhone.setError("Entre ton téléphone");
            etPhone.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Entre ton mot de passe");
            etPassword.requestFocus();
            return;
        }

        // 2. Aucun compte créé pour l'instant
        String savedPhone = prefs.getString("userPhone", "");
        String savedPassword = prefs.getString("userPassword", "");

        if (savedPhone.isEmpty()) {
            Toast.makeText(this,
                    "Aucun compte trouvé. Crée d'abord ton compte.",
                    Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, RegisterActivity.class));
            return;
        }

        // 3. Vérification (téléphone tolérant aux espaces)
        boolean phoneOk = chiffres(phone).equals(chiffres(savedPhone));
        boolean passOk  = password.equals(savedPassword);

        if (phoneOk && passOk) {
            prefs.edit().putBoolean("isLoggedIn", true).apply();
            Toast.makeText(this, "Connexion réussie ✅", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else if (!phoneOk) {
            etPhone.setError("Ce numéro ne correspond à aucun compte");
            etPhone.requestFocus();
        } else {
            etPassword.setError("Mot de passe incorrect");
            etPassword.requestFocus();
        }
    }

    // Garde uniquement les chiffres (pour comparer les numéros malgré les espaces)
    private String chiffres(String s) {
        return s.replaceAll("[^0-9]", "");
    }
}