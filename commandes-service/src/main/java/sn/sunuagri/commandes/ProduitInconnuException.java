package sn.sunuagri.commandes;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ProduitInconnuException extends RuntimeException {
    public ProduitInconnuException(String nom) {
        super("Produit inconnu : " + nom);
    }
}
