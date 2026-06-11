package com.example.mangaswap;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ModifierProfilActivity extends AppCompatActivity {

    TextView tvRetour;
    EditText etNom, etTelephone, etVille;
    Button btnEnregistrer;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modifier_profil);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        tvRetour       = findViewById(R.id.tvRetour);
        etNom          = findViewById(R.id.etNom);
        etTelephone    = findViewById(R.id.etTelephone);
        etVille        = findViewById(R.id.etVille);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        // Pré-remplir avec les infos actuelles
        etNom.setText(prefs.getString("userName", ""));
        etTelephone.setText(prefs.getString("userPhone", ""));
        etVille.setText(prefs.getString("userCity", ""));

        tvRetour.setOnClickListener(v -> finish());
        btnEnregistrer.setOnClickListener(v -> enregistrer());
    }

    private void enregistrer() {
        String nom   = etNom.getText().toString().trim();
        String tel   = etTelephone.getText().toString().trim();
        String ville = etVille.getText().toString().trim();

        if (nom.isEmpty() || tel.isEmpty() || ville.isEmpty()) {
            Toast.makeText(this, "Remplis tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String ancienNom = prefs.getString("userName", "");

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("userName", nom);
        editor.putString("userPhone", tel);
        editor.putString("userCity", ville);
        editor.apply();

        // Mettre à jour le nom dans les annonces déjà publiées
        if (!ancienNom.equals(nom)) {
            mettreAJourNomAnnonces(ancienNom, nom);
        }

        Toast.makeText(this, "Profil mis à jour ✅",
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void mettreAJourNomAnnonces(String ancienNom, String nouveauNom) {
        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);

            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);
                if (obj.getString("utilisateur").equals(ancienNom)) {
                    obj.put("utilisateur", nouveauNom);
                }
            }
            prefs.edit().putString("annonces", tableau.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}