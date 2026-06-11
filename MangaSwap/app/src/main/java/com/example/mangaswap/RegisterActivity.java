package com.example.mangaswap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etPhone, etCity, etPassword;
    Button btnRegister;
    TextView tvGoLogin;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etCity = findViewById(R.id.etCity);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> creerCompte());

        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void creerCompte() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Nom
        if (name.isEmpty()) {
            etName.setError("Entre ton nom");
            etName.requestFocus();
            return;
        }
        if (name.length() < 2) {
            etName.setError("Nom trop court");
            etName.requestFocus();
            return;
        }

        // Téléphone
        if (phone.isEmpty()) {
            etPhone.setError("Entre ton numéro");
            etPhone.requestFocus();
            return;
        }
        if (chiffres(phone).length() < 9) {
            etPhone.setError("Numéro invalide (au moins 9 chiffres)");
            etPhone.requestFocus();
            return;
        }

        // Ville
        if (city.isEmpty()) {
            etCity.setError("Entre ta ville");
            etCity.requestFocus();
            return;
        }

        // Mot de passe
        if (password.isEmpty()) {
            etPassword.setError("Choisis un mot de passe");
            etPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Au moins 6 caractères");
            etPassword.requestFocus();
            return;
        }

        // Sauvegarde du compte
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("userName", name);
        editor.putString("userPhone", phone);
        editor.putString("userCity", city);
        editor.putString("userPassword", password);
        editor.putBoolean("isLoggedIn", true);
        editor.apply();

        Toast.makeText(this, "Compte créé ! Bienvenue " + name,
                Toast.LENGTH_SHORT).show();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    // Garde uniquement les chiffres (pour valider le numéro malgré les espaces)
    private String chiffres(String s) {
        return s.replaceAll("[^0-9]", "");
    }
}