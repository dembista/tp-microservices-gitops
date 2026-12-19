package sn.sunuagri.produits;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "produits")
public class ProduitEntity {
    @Id
    private String nom;
    private int prixKgXof;

    public ProduitEntity() {
    }

    public ProduitEntity(String nom, int prixKgXof) {
        this.nom = nom;
        this.prixKgXof = prixKgXof;
    }

    public String getNom() { return nom; }
    public int getPrixKgXof() { return prixKgXof; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrixKgXof(int prixKgXof) { this.prixKgXof = prixKgXof; }
}
