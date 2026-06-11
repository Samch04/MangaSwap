package com.example.mangaswap;

public class Annonce {

    private String titre;
    private String auteur;
    private String ville;
    private String typeOffre;
    private String utilisateur;
    private String prix;
    private String etat;
    private String telephone;
    private String image;
    private String statut;
    private String genre;

    public Annonce(String titre, String auteur, String ville,
                   String typeOffre, String utilisateur,
                   String prix, String etat, String telephone,
                   String image, String statut, String genre) {
        this.titre = titre;
        this.auteur = auteur;
        this.ville = ville;
        this.typeOffre = typeOffre;
        this.utilisateur = utilisateur;
        this.prix = prix;
        this.etat = etat;
        this.telephone = telephone;
        this.image = image;
        this.statut = statut;
        this.genre = genre;
    }

    public String getTitre()       { return titre; }
    public String getAuteur()      { return auteur; }
    public String getVille()       { return ville; }
    public String getTypeOffre()   { return typeOffre; }
    public String getUtilisateur() { return utilisateur; }
    public String getPrix()        { return prix; }
    public String getEtat()        { return etat; }
    public String getTelephone()   { return telephone; }
    public String getImage()       { return image; }
    public String getStatut()      { return statut; }
    public String getGenre()       { return genre; }
}