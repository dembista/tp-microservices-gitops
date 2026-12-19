package sn.sunuagri.commandes;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "commandes")
public class CommandeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String produit;
    private int quantiteKg;
    private int prixKgXof;
    private long montantXof;
    private String prixFourniPar;

    public CommandeEntity() {
    }

    public CommandeEntity(String produit, int quantiteKg, int prixKgXof, long montantXof, String prixFourniPar) {
        this.produit = produit;
        this.quantiteKg = quantiteKg;
        this.prixKgXof = prixKgXof;
        this.montantXof = montantXof;
        this.prixFourniPar = prixFourniPar;
    }

    public Long getId() { return id; }
    public String getProduit() { return produit; }
    public int getQuantiteKg() { return quantiteKg; }
    public int getPrixKgXof() { return prixKgXof; }
    public long getMontantXof() { return montantXof; }
    public String getPrixFourniPar() { return prixFourniPar; }
}
