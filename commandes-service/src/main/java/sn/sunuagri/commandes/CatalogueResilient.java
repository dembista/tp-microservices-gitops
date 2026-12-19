package sn.sunuagri.commandes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class CatalogueResilient {

    private final CatalogueProduits catalogue;
    private final Map<String, ProduitDetail> dernierPrixConnu = new ConcurrentHashMap<>();

    public CatalogueResilient(CatalogueProduits catalogue) {
        this.catalogue = catalogue;
    }

    @Retry(name = "produits", fallbackMethod = "secours")
    @CircuitBreaker(name = "produits")
    public ProduitDetail trouver(String nom) {
        ProduitDetail produit = catalogue.trouver(nom);
        dernierPrixConnu.put(nom.toLowerCase(), produit);
        return produit;
    }

    private ProduitDetail secours(String nom, ProduitInconnuException e) {
        throw e;
    }

    private ProduitDetail secours(String nom, Throwable e) {
        ProduitDetail connu = dernierPrixConnu.get(nom.toLowerCase());
        if (connu == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Catalogue indisponible et aucun prix connu pour " + nom);
        }
        return new ProduitDetail(connu.nom(), connu.prixKgXof(), "secours");
    }
}
