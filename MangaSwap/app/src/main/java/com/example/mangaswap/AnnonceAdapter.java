package com.example.mangaswap;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class AnnonceAdapter extends ArrayAdapter<Annonce> {

    Context context;
    List<Annonce> annonces;

    public AnnonceAdapter(Context context, List<Annonce> annonces) {
        super(context, 0, annonces);
        this.context = context;
        this.annonces = annonces;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_annonce, parent, false);
        }

        Annonce annonce = annonces.get(position);

        TextView tvTitre            = convertView.findViewById(R.id.tvTitre);
        TextView tvTypeOffre        = convertView.findViewById(R.id.tvTypeOffre);
        TextView tvPrixOuType       = convertView.findViewById(R.id.tvPrixOuType);
        TextView tvUtilisateurVille = convertView.findViewById(R.id.tvUtilisateurVille);
        TextView tvEmoji            = convertView.findViewById(R.id.tvEmoji);
        TextView tvStatut           = convertView.findViewById(R.id.tvStatut);
        ImageView imgAnnonce        = convertView.findViewById(R.id.imgAnnonce);

        tvTitre.setText(annonce.getTitre());
        tvUtilisateurVille.setText(
                annonce.getUtilisateur() + " · " + annonce.getVille());

        String images = annonce.getImage();
        String premiere = "";
        if (images != null && !images.isEmpty()) {
            premiere = images.split("\\|\\|")[0];
        }
        Bitmap bmp = ImageUtils.decoder(premiere, 400);
        if (bmp != null) {
            imgAnnonce.setImageBitmap(bmp);
            imgAnnonce.setVisibility(View.VISIBLE);
            tvEmoji.setVisibility(View.GONE);
        } else {
            imgAnnonce.setVisibility(View.GONE);
            tvEmoji.setVisibility(View.VISIBLE);
        }

        String statut = annonce.getStatut();
        if (statut != null && statut.equals("Échangé")) {
            tvStatut.setText("● Échangé");
            tvStatut.setTextColor(Color.parseColor("#8D8B9E"));
        } else {
            tvStatut.setText("● Disponible");
            tvStatut.setTextColor(context.getResources().getColor(R.color.vert));
        }

        String type = annonce.getTypeOffre();
        tvTypeOffre.setText(type);

        switch (type) {
            case "Vente":
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_vente);
                tvPrixOuType.setText(annonce.getPrix());
                tvPrixOuType.setTextColor(context.getResources().getColor(R.color.vente));
                break;
            case "Prêt":
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_pret);
                tvPrixOuType.setText("Prêt gratuit");
                tvPrixOuType.setTextColor(context.getResources().getColor(R.color.pret));
                break;
            default:
                tvTypeOffre.setBackgroundResource(R.drawable.bg_badge_echange);
                tvPrixOuType.setText("Échange");
                tvPrixOuType.setTextColor(context.getResources().getColor(R.color.vert));
                break;
        }

        return convertView;
    }
}