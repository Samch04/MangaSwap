package com.example.mangaswap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    GridView gvAnnonces;
    EditText etRecherche;
    TextView chipTous, chipEchange, chipVente, chipPret, tvAvatar;
    LinearLayout navFavoris, navPublier, navMessages, navProfil, emptyFeed;
    Spinner spinnerTri;
    AnnonceAdapter adapter;
    List<Annonce> toutesLesAnnonces;
    SharedPreferences prefs;

    String filtreType = "Tous";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs       = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);
        gvAnnonces  = findViewById(R.id.gvAnnonces);
        emptyFeed   = findViewById(R.id.emptyFeed);
        etRecherche = findViewById(R.id.etRecherche);
        chipTous    = findViewById(R.id.chipTous);
        chipEchange = findViewById(R.id.chipEchange);
        chipVente   = findViewById(R.id.chipVente);
        chipPret    = findViewById(R.id.chipPret);
        spinnerTri  = findViewById(R.id.spinnerTri);
        tvAvatar    = findViewById(R.id.tvAvatar);
        navFavoris  = findViewById(R.id.navFavoris);
        navPublier  = findViewById(R.id.navPublier);
        navMessages = findViewById(R.id.navMessages);
        navProfil   = findViewById(R.id.navProfil);

        gvAnnonces.setEmptyView(emptyFeed);

        String nom = prefs.getString("userName", "");
        tvAvatar.setText(nom.length() >= 2 ? nom.substring(0, 2).toUpperCase() : "👤");

        String[] options = {"Trier par...", "Prix", "Lieu", "Genre"};
        ArrayAdapter<String> adapterTri = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, options);
        adapterTri.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerTri.setAdapter(adapterTri);

        spinnerTri.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                if (toutesLesAnnonces != null) appliquerFiltres();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                appliquerFiltres();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        chipTous.setOnClickListener(v    -> { filtreType = "Tous";    majChips(); appliquerFiltres(); });
        chipEchange.setOnClickListener(v -> { filtreType = "Échange"; majChips(); appliquerFiltres(); });
        chipVente.setOnClickListener(v   -> { filtreType = "Vente";   majChips(); appliquerFiltres(); });
        chipPret.setOnClickListener(v    -> { filtreType = "Prêt";    majChips(); appliquerFiltres(); });

        navPublier.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PublierAnnonceActivity.class)));
        navFavoris.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavorisActivity.class)));
        navProfil.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfilActivity.class)));
        tvAvatar.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfilActivity.class)));
        navMessages.setOnClickListener(v ->
                Toast.makeText(this, "Messagerie bientôt disponible", Toast.LENGTH_SHORT).show());

        gvAnnonces.setOnItemClickListener((parent, view, position, id) -> {
            Annonce annonce = adapter.getItem(position);
            if (annonce == null) return;
            Intent intent = new Intent(MainActivity.this, DetailAnnonceActivity.class);
            intent.putExtra("titre",       annonce.getTitre());
            intent.putExtra("auteur",      annonce.getAuteur());
            intent.putExtra("ville",       annonce.getVille());
            intent.putExtra("typeOffre",   annonce.getTypeOffre());
            intent.putExtra("utilisateur", annonce.getUtilisateur());
            intent.putExtra("prix",        annonce.getPrix());
            intent.putExtra("etat",        annonce.getEtat());
            intent.putExtra("telephone",   annonce.getTelephone());
            intent.putExtra("image",       annonce.getImage());
            intent.putExtra("statut",      annonce.getStatut());
            startActivity(intent);
        });

        majChips();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerAnnonces();
    }

    private void chargerAnnonces() {
        toutesLesAnnonces = new ArrayList<>();

        toutesLesAnnonces.add(new Annonce("One Piece T.1", "Eiichiro Oda",
                "Dakar", "Échange", "Ali", "", "Très bon état", "221770000001", "", "Disponible", "Aventure"));
        toutesLesAnnonces.add(new Annonce("Naruto T.5", "Kishimoto",
                "Thiès", "Vente", "Sara", "1500 FCFA", "Bon état", "221770000002", "", "Disponible", "Action"));
        toutesLesAnnonces.add(new Annonce("Dragon Ball T.3", "Toriyama",
                "Saint-Louis", "Prêt", "Karim", "", "Neuf", "221770000003", "", "Disponible", "Action"));
        toutesLesAnnonces.add(new Annonce("Bleach T.2", "Tite Kubo",
                "Dakar", "Échange", "Fatou", "", "Bon état", "221770000004", "", "Disponible", "Fantastique"));
        toutesLesAnnonces.add(new Annonce("Death Note T.1", "Ohba",
                "Ziguinchor", "Vente", "Moussa", "2000 FCFA", "Neuf", "221770000005", "", "Disponible", "Thriller"));

        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);
                toutesLesAnnonces.add(new Annonce(
                        obj.getString("titre"),
                        obj.getString("auteur"),
                        obj.getString("ville"),
                        obj.getString("typeOffre"),
                        obj.getString("utilisateur"),
                        obj.getString("prix"),
                        obj.getString("etat"),
                        obj.optString("telephone", ""),
                        obj.optString("image", ""),
                        obj.optString("statut", "Disponible"),
                        obj.optString("genre", "")
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        appliquerFiltres();
    }

    private void appliquerFiltres() {
        String texte = etRecherche.getText().toString().toLowerCase();
        List<Annonce> resultat = new ArrayList<>();

        for (Annonce a : toutesLesAnnonces) {
            boolean matchRecherche =
                    a.getTitre().toLowerCase().contains(texte) ||
                            a.getAuteur().toLowerCase().contains(texte) ||
                            a.getVille().toLowerCase().contains(texte);
            boolean matchType = filtreType.equals("Tous")
                    || a.getTypeOffre().equals(filtreType);
            if (matchRecherche && matchType) resultat.add(a);
        }

        int tri = spinnerTri.getSelectedItemPosition();
        if (tri == 1) {            // Prix
            Collections.sort(resultat, (a, b) -> prixEnNombre(a) - prixEnNombre(b));
        } else if (tri == 2) {     // Lieu
            Collections.sort(resultat, (a, b) ->
                    a.getVille().compareToIgnoreCase(b.getVille()));
        } else if (tri == 3) {     // Genre
            Collections.sort(resultat, (a, b) ->
                    a.getGenre().compareToIgnoreCase(b.getGenre()));
        }

        adapter = new AnnonceAdapter(this, resultat);
        gvAnnonces.setAdapter(adapter);
    }

    private int prixEnNombre(Annonce a) {
        String p = a.getPrix().replaceAll("[^0-9]", "");
        if (p.isEmpty()) return 0;
        try { return Integer.parseInt(p); } catch (Exception e) { return 0; }
    }

    private void majChips() {
        chipTous.setBackgroundResource(filtreType.equals("Tous")
                ? R.drawable.bg_chip_actif : R.drawable.bg_chip_inactif);
        chipEchange.setBackgroundResource(filtreType.equals("Échange")
                ? R.drawable.bg_chip_actif : R.drawable.bg_chip_inactif);
        chipVente.setBackgroundResource(filtreType.equals("Vente")
                ? R.drawable.bg_chip_actif : R.drawable.bg_chip_inactif);
        chipPret.setBackgroundResource(filtreType.equals("Prêt")
                ? R.drawable.bg_chip_actif : R.drawable.bg_chip_inactif);

        int blanc = 0xFFFFFFFF;
        int gris  = getResources().getColor(R.color.texte_gris);
        chipTous.setTextColor(filtreType.equals("Tous") ? blanc : gris);
        chipEchange.setTextColor(filtreType.equals("Échange") ? blanc : gris);
        chipVente.setTextColor(filtreType.equals("Vente") ? blanc : gris);
        chipPret.setTextColor(filtreType.equals("Prêt") ? blanc : gris);
    }
}