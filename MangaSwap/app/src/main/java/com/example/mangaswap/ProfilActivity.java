package com.example.mangaswap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProfilActivity extends AppCompatActivity {

    TextView tvRetour, tvInitiales, tvNom, tvTelephone, tvVille;
    TextView tvModifier, tvAucuneAnnonce, btnDeconnexion;
    ListView lvMesAnnonces;

    SharedPreferences prefs;

    List<JSONObject> mesAnnonces;
    List<Integer> indicesReels;
    MesAnnoncesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        tvRetour        = findViewById(R.id.tvRetour);
        tvInitiales     = findViewById(R.id.tvInitiales);
        tvNom           = findViewById(R.id.tvNom);
        tvTelephone     = findViewById(R.id.tvTelephone);
        tvVille         = findViewById(R.id.tvVille);
        tvModifier      = findViewById(R.id.tvModifier);
        tvAucuneAnnonce = findViewById(R.id.tvAucuneAnnonce);
        lvMesAnnonces   = findViewById(R.id.lvMesAnnonces);
        btnDeconnexion  = findViewById(R.id.btnDeconnexion);

        tvRetour.setOnClickListener(v -> finish());

        tvModifier.setOnClickListener(v ->
                startActivity(new Intent(ProfilActivity.this,
                        ModifierProfilActivity.class)));

        btnDeconnexion.setOnClickListener(v -> {
            prefs.edit().putBoolean("isLoggedIn", false).apply();
            Intent i = new Intent(ProfilActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherInfos();
        chargerMesAnnonces();
    }

    private void afficherInfos() {
        String nom   = prefs.getString("userName", "Utilisateur");
        String tel   = prefs.getString("userPhone", "—");
        String ville = prefs.getString("userCity", "—");

        tvNom.setText(nom);
        tvTelephone.setText(tel);
        tvVille.setText(ville);

        String initiales = nom != null && nom.length() >= 2
                ? nom.substring(0, 2).toUpperCase() : "??";
        tvInitiales.setText(initiales);
    }

    private void chargerMesAnnonces() {
        mesAnnonces  = new ArrayList<>();
        indicesReels = new ArrayList<>();

        String monNom = prefs.getString("userName", "");

        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);

            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);
                if (obj.getString("utilisateur").equals(monNom)) {
                    mesAnnonces.add(obj);
                    indicesReels.add(i);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        if (mesAnnonces.isEmpty()) {
            tvAucuneAnnonce.setVisibility(View.VISIBLE);
            lvMesAnnonces.setVisibility(View.GONE);
        } else {
            tvAucuneAnnonce.setVisibility(View.GONE);
            lvMesAnnonces.setVisibility(View.VISIBLE);
        }

        adapter = new MesAnnoncesAdapter();
        lvMesAnnonces.setAdapter(adapter);

        lvMesAnnonces.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject obj = mesAnnonces.get(position);
                Intent intent  = new Intent(ProfilActivity.this,
                        DetailAnnonceActivity.class);
                intent.putExtra("titre",       obj.getString("titre"));
                intent.putExtra("auteur",      obj.getString("auteur"));
                intent.putExtra("ville",       obj.getString("ville"));
                intent.putExtra("typeOffre",   obj.getString("typeOffre"));
                intent.putExtra("utilisateur", obj.getString("utilisateur"));
                intent.putExtra("prix",        obj.getString("prix"));
                intent.putExtra("etat",        obj.getString("etat"));
                intent.putExtra("telephone",   obj.optString("telephone", ""));
                intent.putExtra("image",       obj.optString("image", ""));
                intent.putExtra("statut",      obj.optString("statut", "Disponible"));
                startActivity(intent);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }

    private void supprimerAnnonce(int positionFiltre) {
        int indexReel = indicesReels.get(positionFiltre);
        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);
            tableau.remove(indexReel);
            prefs.edit().putString("annonces", tableau.toString()).apply();

            Toast.makeText(this, "Annonce supprimée", Toast.LENGTH_SHORT).show();
            chargerMesAnnonces();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    class MesAnnoncesAdapter extends ArrayAdapter<JSONObject> {

        MesAnnoncesAdapter() {
            super(ProfilActivity.this, 0, mesAnnonces);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_mon_annonce, parent, false);
            }

            try {
                JSONObject obj = mesAnnonces.get(position);

                TextView tvTitre = convertView.findViewById(R.id.tvTitreMonAnnonce);
                TextView tvType  = convertView.findViewById(R.id.tvTypeMonAnnonce);
                TextView tvSuppr = convertView.findViewById(R.id.tvSupprimerMonAnnonce);

                tvTitre.setText(obj.getString("titre"));

                String type = obj.getString("typeOffre");
                String prix = obj.getString("prix");

                switch (type) {
                    case "Vente":
                        tvType.setText(prix.isEmpty() ? "Vente" : prix);
                        tvType.setTextColor(Color.parseColor("#FF6B81"));
                        break;
                    case "Prêt":
                        tvType.setText("Prêt gratuit");
                        tvType.setTextColor(Color.parseColor("#F39C12"));
                        break;
                    default:
                        tvType.setText("Échange");
                        tvType.setTextColor(Color.parseColor("#3DDC97"));
                        break;
                }

                tvSuppr.setOnClickListener(v -> supprimerAnnonce(position));

            } catch (JSONException e) {
                e.printStackTrace();
            }

            return convertView;
        }
    }
}