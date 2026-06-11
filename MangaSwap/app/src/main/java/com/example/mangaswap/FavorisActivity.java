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

public class FavorisActivity extends AppCompatActivity {

    ListView lvFavoris;
    TextView tvRetour, tvAucunFavori;
    SharedPreferences prefs;
    List<JSONObject> listeFavoris;
    FavoriAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoris);

        prefs         = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);
        lvFavoris     = findViewById(R.id.lvFavoris);
        tvRetour      = findViewById(R.id.tvRetour);
        tvAucunFavori = findViewById(R.id.tvAucunFavori);

        tvRetour.setOnClickListener(v -> finish());

        chargerFavoris();
    }

    private void chargerFavoris() {
        listeFavoris = new ArrayList<>();

        try {
            String favorisJson = prefs.getString("favorisJson", "[]");
            JSONArray tableau  = new JSONArray(favorisJson);

            for (int i = 0; i < tableau.length(); i++) {
                listeFavoris.add(tableau.getJSONObject(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        if (listeFavoris.isEmpty()) {
            tvAucunFavori.setVisibility(View.VISIBLE);
            lvFavoris.setVisibility(View.GONE);
        } else {
            tvAucunFavori.setVisibility(View.GONE);
            lvFavoris.setVisibility(View.VISIBLE);
        }

        adapter = new FavoriAdapter();
        lvFavoris.setAdapter(adapter);

        // Clic sur un favori → détail
        lvFavoris.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject obj = listeFavoris.get(position);
                Intent intent  = new Intent(FavorisActivity.this,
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
                startActivity(intent);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }

    // Adapter interne
    class FavoriAdapter extends ArrayAdapter<JSONObject> {

        FavoriAdapter() {
            super(FavorisActivity.this, 0, listeFavoris);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_favori, parent, false);
            }

            try {
                JSONObject obj = listeFavoris.get(position);

                TextView tvTitre = convertView.findViewById(R.id.tvTitreFavori);
                TextView tvType  = convertView.findViewById(R.id.tvTypeOffreFavori);
                TextView tvVille = convertView.findViewById(R.id.tvVilleFavori);
                TextView tvSuppr = convertView.findViewById(R.id.tvSupprimerFavori);

                tvTitre.setText(obj.getString("titre"));
                tvVille.setText(obj.getString("utilisateur")
                        + " · " + obj.getString("ville"));

                String type = obj.getString("typeOffre");
                tvType.setText(type);
                switch (type) {
                    case "Vente":
                        tvType.setTextColor(Color.parseColor("#e94560"));
                        break;
                    case "Prêt":
                        tvType.setTextColor(Color.parseColor("#f39c12"));
                        break;
                    default:
                        tvType.setTextColor(Color.parseColor("#27ae60"));
                        break;
                }

                // Supprimer favori
                tvSuppr.setOnClickListener(v -> {
                    listeFavoris.remove(position);
                    sauvegarderFavoris();
                    notifyDataSetChanged();

                    if (listeFavoris.isEmpty()) {
                        tvAucunFavori.setVisibility(View.VISIBLE);
                        lvFavoris.setVisibility(View.GONE);
                    }

                    Toast.makeText(FavorisActivity.this,
                            "Retiré des favoris", Toast.LENGTH_SHORT).show();
                });

            } catch (JSONException e) {
                e.printStackTrace();
            }

            return convertView;
        }
    }

    private void sauvegarderFavoris() {
        JSONArray tableau = new JSONArray();
        for (JSONObject obj : listeFavoris) {
            tableau.put(obj);
        }
        prefs.edit().putString("favorisJson", tableau.toString()).apply();
    }
}