package com.example.mangaswap;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class PublierAnnonceActivity extends AppCompatActivity {

    TextView tvRetour, tvIconePhoto, tvTextePhoto;
    ImageView imgManga;
    RelativeLayout layoutPhoto;
    EditText etTitre, etAuteur, etTome, etPrix, etCherche, etVille;
    Spinner spinnerEtat, spinnerGenre;
    RadioGroup radioGroupOffre;
    RadioButton radioEchange, radioVente, radioPret;
    LinearLayout layoutPrix, layoutCherche;
    Button btnPublier;

    SharedPreferences prefs;
    List<String> cheminsImages = new ArrayList<>();

    ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    cheminsImages.clear();

                    if (data.getClipData() != null) {
                        int count = data.getClipData().getItemCount();
                        for (int i = 0; i < count; i++) {
                            Uri uri = data.getClipData().getItemAt(i).getUri();
                            String chemin = copierImageEnInterne(uri);
                            if (!chemin.isEmpty()) cheminsImages.add(chemin);
                        }
                    } else if (data.getData() != null) {
                        String chemin = copierImageEnInterne(data.getData());
                        if (!chemin.isEmpty()) cheminsImages.add(chemin);
                    }

                    majApercuPhotos();
                }
            }
    );

    ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    ouvrirGalerie();
                } else {
                    Toast.makeText(this,
                            "Permission refusée, impossible d'accéder aux photos",
                            Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publier_annonce);

        prefs = getSharedPreferences("MangaSwapPrefs", MODE_PRIVATE);

        tvRetour        = findViewById(R.id.tvRetour);
        tvIconePhoto    = findViewById(R.id.tvIconePhoto);
        tvTextePhoto    = findViewById(R.id.tvTextePhoto);
        imgManga        = findViewById(R.id.imgManga);
        layoutPhoto     = findViewById(R.id.layoutPhoto);
        etTitre         = findViewById(R.id.etTitre);
        etAuteur        = findViewById(R.id.etAuteur);
        etTome          = findViewById(R.id.etTome);
        etPrix          = findViewById(R.id.etPrix);
        etCherche       = findViewById(R.id.etCherche);
        etVille         = findViewById(R.id.etVille);
        spinnerEtat     = findViewById(R.id.spinnerEtat);
        spinnerGenre    = findViewById(R.id.spinnerGenre);
        radioGroupOffre = findViewById(R.id.radioGroupOffre);
        radioEchange    = findViewById(R.id.radioEchange);
        radioVente      = findViewById(R.id.radioVente);
        radioPret       = findViewById(R.id.radioPret);
        layoutPrix      = findViewById(R.id.layoutPrix);
        layoutCherche   = findViewById(R.id.layoutCherche);
        btnPublier      = findViewById(R.id.btnPublier);

        String[] etats = {"Neuf", "Très bon état", "Bon état",
                "État correct", "Mauvais état"};
        ArrayAdapter<String> adapterEtat = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, etats);
        adapterEtat.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerEtat.setAdapter(adapterEtat);

        String[] genres = {"Action", "Aventure", "Comédie", "Drame", "Fantastique",
                "Horreur", "Romance", "Science-fiction", "Thriller", "Autre"};
        ArrayAdapter<String> adapterGenre = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, genres);
        adapterGenre.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(adapterGenre);

        etVille.setText(prefs.getString("userCity", ""));

        layoutPhoto.setOnClickListener(v -> verifierPermissionEtOuvrir());

        radioGroupOffre.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioVente) {
                layoutPrix.setVisibility(View.VISIBLE);
                layoutCherche.setVisibility(View.GONE);
            } else if (checkedId == R.id.radioEchange) {
                layoutPrix.setVisibility(View.GONE);
                layoutCherche.setVisibility(View.VISIBLE);
            } else {
                layoutPrix.setVisibility(View.GONE);
                layoutCherche.setVisibility(View.GONE);
            }
        });

        tvRetour.setOnClickListener(v -> finish());
        btnPublier.setOnClickListener(v -> publierAnnonce());
    }

    private void verifierPermissionEtOuvrir() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED) {
            ouvrirGalerie();
        } else {
            permissionLauncher.launch(permission);
        }
    }

    private void ouvrirGalerie() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        galleryLauncher.launch(Intent.createChooser(intent, "Choisir des photos"));
    }

    private void majApercuPhotos() {
        if (cheminsImages.isEmpty()) return;
        Bitmap bmp = ImageUtils.decoder(cheminsImages.get(0), 600);
        if (bmp != null) {
            imgManga.setImageBitmap(bmp);
            imgManga.setVisibility(View.VISIBLE);
        }
        tvIconePhoto.setVisibility(View.GONE);
        tvTextePhoto.setVisibility(View.GONE);
        Toast.makeText(this,
                cheminsImages.size() + " photo(s) ajoutée(s)",
                Toast.LENGTH_SHORT).show();
    }

    private String copierImageEnInterne(Uri uri) {
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            String nomFichier = "manga_" + System.currentTimeMillis()
                    + "_" + (int) (Math.random() * 10000) + ".jpg";
            File fichier = new File(getFilesDir(), nomFichier);
            FileOutputStream out = new FileOutputStream(fichier);

            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            out.close();
            in.close();
            return fichier.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private void publierAnnonce() {
        String titre  = etTitre.getText().toString().trim();
        String auteur = etAuteur.getText().toString().trim();
        String tome   = etTome.getText().toString().trim();
        String ville  = etVille.getText().toString().trim();
        String etat   = spinnerEtat.getSelectedItem().toString();
        String genre  = spinnerGenre.getSelectedItem().toString();

        if (titre.isEmpty() || auteur.isEmpty() || ville.isEmpty()) {
            Toast.makeText(this,
                    "Remplis tous les champs obligatoires (*)",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedId = radioGroupOffre.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this,
                    "Choisis un type d'offre", Toast.LENGTH_SHORT).show();
            return;
        }

        String typeOffre = "";
        String prix      = "";
        String cherche   = "";

        if (selectedId == R.id.radioVente) {
            typeOffre = "Vente";
            prix = etPrix.getText().toString().trim();
            if (prix.isEmpty()) {
                Toast.makeText(this,
                        "Indique le prix", Toast.LENGTH_SHORT).show();
                return;
            }
            prix = prix + " FCFA";
        } else if (selectedId == R.id.radioEchange) {
            typeOffre = "Échange";
            cherche = etCherche.getText().toString().trim();
        } else {
            typeOffre = "Prêt";
        }

        String nomUser      = prefs.getString("userName", "Anonyme");
        String titreComplet = tome.isEmpty() ? titre : titre + " T." + tome;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cheminsImages.size(); i++) {
            if (i > 0) sb.append("||");
            sb.append(cheminsImages.get(i));
        }
        String imagesJointes = sb.toString();

        try {
            String annoncesJson = prefs.getString("annonces", "[]");
            JSONArray tableau   = new JSONArray(annoncesJson);

            JSONObject nouvelleAnnonce = new JSONObject();
            nouvelleAnnonce.put("titre",       titreComplet);
            nouvelleAnnonce.put("auteur",      auteur);
            nouvelleAnnonce.put("ville",       ville);
            nouvelleAnnonce.put("typeOffre",   typeOffre);
            nouvelleAnnonce.put("utilisateur", nomUser);
            nouvelleAnnonce.put("prix",        prix);
            nouvelleAnnonce.put("etat",        etat);
            nouvelleAnnonce.put("cherche",     cherche);
            nouvelleAnnonce.put("telephone",   prefs.getString("userPhone", ""));
            nouvelleAnnonce.put("image",       imagesJointes);
            nouvelleAnnonce.put("statut",      "Disponible");
            nouvelleAnnonce.put("genre",       genre);

            tableau.put(nouvelleAnnonce);
            prefs.edit().putString("annonces", tableau.toString()).apply();

            Toast.makeText(this,
                    "Annonce publiée avec succès ! ✅",
                    Toast.LENGTH_LONG).show();
            finish();

        } catch (JSONException e) {
            Toast.makeText(this,
                    "Erreur lors de la publication",
                    Toast.LENGTH_SHORT).show();
        }
    }
}