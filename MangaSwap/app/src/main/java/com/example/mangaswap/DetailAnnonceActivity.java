package com.example.mangaswap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DetailAnnonceActivity extends AppCompatActivity {

    TextView tvRetour, tvTypeOffre, tvTitre, tvAuteur;
    TextView tvEtat, tvPrix, tvCherche, tvStatutDetail;
    TextView tvInitiales, tvNomVendeur, tvVilleVendeur, tvEmojiDetail;
    TextView tvPrecedent, tvSuivant, tvCompteur;
    TextView btnWhatsapp, btnSMS, btnFavori, btnStatut;
    ImageView imgDetail;
    LinearLayout layoutPrix, layoutCherche;

    SharedPreferences prefs;
    String titre, auteur, ville, typeOffre, utilisateur, prix, etat, telephone, image, statut;

    List<String> photos = new ArrayList<>();
    int indexPhoto = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_annonce);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        Intent intent = getIntent();
        titre       = intent.getStringExtra("titre");
        auteur      = intent.getStringExtra("auteur");
        ville       = intent.getStringExtra("ville");
        typeOffre   = intent.getStringExtra("typeOffre");
        utilisateur = intent.getStringExtra("utilisateur");
        prix        = intent.getStringExtra("prix");
        etat        = intent.getStringExtra("etat");
        telephone   = intent.getStringExtra("telephone");
        image       = intent.getStringExtra("image");
        statut      = intent.getStringExtra("statut");
        if (statut == null || statut.isEmpty()) statut = "Disponible";

        tvRetour       = findViewById(R.id.tvRetour);
        tvTypeOffre    = findViewById(R.id.tvTypeOffre);
        tvTitre        = findViewById(R.id.tvTitre);
        tvAuteur       = findViewById(R.id.tvAuteur);
        tvEtat         = findViewById(R.id.tvEtat);
        tvPrix         = findViewById(R.id.tvPrix);
        tvCherche      = findViewById(R.id.tvCherche);
        tvStatutDetail = findViewById(R.id.tvStatutDetail);
        tvInitiales    = findViewById(R.id.tvInitiales);
        tvNomVendeur   = findViewById(R.id.tvNomVendeur);
        tvVilleVendeur = findViewById(R.id.tvVilleVendeur);
        tvEmojiDetail  = findViewById(R.id.tvEmojiDetail);
        tvPrecedent    = findViewById(R.id.tvPrecedent);
        tvSuivant      = findViewById(R.id.tvSuivant);
        tvCompteur     = findViewById(R.id.tvCompteur);
        imgDetail      = findViewById(R.id.imgDetail);
        layoutPrix     = findViewById(R.id.layoutPrix);
        layoutCherche  = findViewById(R.id.layoutCherche);
        btnWhatsapp    = findViewById(R.id.btnWhatsapp);
        btnSMS         = findViewById(R.id.btnSMS);
        btnFavori      = findViewById(R.id.btnFavori);
        btnStatut      = findViewById(R.id.btnStatut);

        tvTitre.setText(titre);
        tvAuteur.setText(auteur);
        tvEtat.setText(etat);
        tvNomVendeur.setText(utilisateur);
        tvVilleVendeur.setText(ville + " · Membre depuis 2024");

        if (image != null && !image.isEmpty()) {
            for (String p : image.split("\\|\\|")) {
                if (!p.trim().isEmpty()) photos.add(p.trim());
            }
        }
        if (photos.isEmpty()) {
            tvEmojiDetail.setVisibility(View.VISIBLE);
            imgDetail.setVisibility(View.GONE);
        } else {
            afficherPhoto(0);
            if (photos.size() > 1) {
                tvPrecedent.setVisibility(View.VISIBLE);
                tvSuivant.setVisibility(View.VISIBLE);
                tvCompteur.setVisibility(View.VISIBLE);
            }
        }
        tvPrecedent.setOnClickListener(v -> {
            indexPhoto = (indexPhoto - 1 + photos.size()) % photos.size();
            afficherPhoto(indexPhoto);
        });
        tvSuivant.setOnClickListener(v -> {
            indexPhoto = (indexPhoto + 1) % photos.size();
            afficherPhoto(indexPhoto);
        });

        String initiales = utilisateur != null && utilisateur.length() >= 2
                ? utilisateur.substring(0, 2).toUpperCase() : "??";
        tvInitiales.setText(initiales);

        tvTypeOffre.setText(typeOffre);
        switch (typeOffre) {
            case "Vente":
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_vente);
                layoutPrix.setVisibility(View.VISIBLE);
                tvPrix.setText(prix);
                break;
            case "Prêt":
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_pret);
                break;
            default:
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_echange);
                layoutCherche.setVisibility(View.VISIBLE);
                tvCherche.setText("À négocier");
                break;
        }

        majAffichageStatut();
        String moi = prefs.getString("userName", "");
        if (moi != null && moi.equals(utilisateur)) {
            btnStatut.setVisibility(View.VISIBLE);
            btnStatut.setOnClickListener(v -> changerStatut());
        }

        if (estDejaFavori()) {
            btnFavori.setText("❤️ Déjà dans les favoris");
            btnFavori.setBackgroundResource(R.drawable.bg_bouton);
            btnFavori.setTextColor(Color.WHITE);
        }

        tvRetour.setOnClickListener(v -> finish());

        btnWhatsapp.setOnClickListener(v -> {
            if (telephone == null || telephone.trim().isEmpty()) {
                Toast.makeText(this, "Numéro du vendeur indisponible",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String numero  = formaterNumero(telephone);
            String message = "Bonjour, je suis intéressé par votre annonce : " + titre;
            String url     = "https://wa.me/" + numero + "?text=" + Uri.encode(message);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        });

        btnSMS.setOnClickListener(v -> {
            String message = "Bonjour, je suis intéressé par : " + titre;
            String num     = telephone == null ? "" : telephone;
            Intent i = new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("smsto:" + num));
            i.putExtra("sms_body", message);
            startActivity(i);
        });

        btnFavori.setOnClickListener(v -> {
            if (estDejaFavori()) {
                Toast.makeText(this, "Déjà dans vos favoris",
                        Toast.LENGTH_SHORT).show();
            } else {
                ajouterAuxFavoris();
            }
        });
    }

    private void afficherPhoto(int i) {
        Bitmap bmp = ImageUtils.decoder(photos.get(i), 1000);
        if (bmp != null) {
            imgDetail.setImageBitmap(bmp);
            imgDetail.setVisibility(View.VISIBLE);
            tvEmojiDetail.setVisibility(View.GONE);
        }
        tvCompteur.setText((i + 1) + " / " + photos.size());
    }

    private void majAffichageStatut() {
        if (statut.equals("Échangé")) {
            tvStatutDetail.setText("● Échangé");
            tvStatutDetail.setTextColor(Color.parseColor("#8D8B9E"));
            btnStatut.setText("Marquer comme disponible");
        } else {
            tvStatutDetail.setText("● Disponible");
            tvStatutDetail.setTextColor(getResources().getColor(R.color.vert));
            btnStatut.setText("Marquer comme échangé");
        }
    }

    private void changerStatut() {
        String nouveau = statut.equals("Échangé") ? "Disponible" : "Échangé";
        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject obj = tableau.getJSONObject(i);
                if (obj.getString("utilisateur").equals(utilisateur)
                        && obj.getString("titre").equals(titre)) {
                    obj.put("statut", nouveau);
                    break;
                }
            }
            prefs.edit().putString("annonces", tableau.toString()).apply();
            statut = nouveau;
            majAffichageStatut();
            Toast.makeText(this, "Statut : " + nouveau, Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private String formaterNumero(String brut) {
        String chiffres = brut.replaceAll("[^0-9]", "");
        if (!chiffres.startsWith("221") && chiffres.length() <= 9) {
            chiffres = "221" + chiffres;
        }
        return chiffres;
    }

    private boolean estDejaFavori() {
        try {
            String favorisJson = prefs.getString("favorisJson", "[]");
            JSONArray tableau  = new JSONArray(favorisJson);
            for (int i = 0; i < tableau.length(); i++) {
                if (tableau.getJSONObject(i).getString("titre").equals(titre)) {
                    return true;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void ajouterAuxFavoris() {
        try {
            String favorisJson = prefs.getString("favorisJson", "[]");
            JSONArray tableau  = new JSONArray(favorisJson);

            JSONObject favori = new JSONObject();
            favori.put("titre",       titre);
            favori.put("auteur",      auteur);
            favori.put("ville",       ville);
            favori.put("typeOffre",   typeOffre);
            favori.put("utilisateur", utilisateur);
            favori.put("prix",        prix);
            favori.put("etat",        etat);
            favori.put("telephone",   telephone == null ? "" : telephone);
            favori.put("image",       image == null ? "" : image);
            favori.put("statut",      statut);

            tableau.put(favori);
            prefs.edit().putString("favorisJson", tableau.toString()).apply();

            Toast.makeText(this, "Ajouté aux favoris ❤️", Toast.LENGTH_SHORT).show();
            btnFavori.setText("❤️ Déjà dans les favoris");
            btnFavori.setBackgroundResource(R.drawable.bg_bouton);
            btnFavori.setTextColor(Color.WHITE);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}