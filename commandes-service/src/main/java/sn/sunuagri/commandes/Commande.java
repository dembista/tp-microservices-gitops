package sn.sunuagri.commandes;

public record Commande(String produit, int quantiteKg, int prixKgXof,
                       long montantXof, String prixFourniPar) { }
