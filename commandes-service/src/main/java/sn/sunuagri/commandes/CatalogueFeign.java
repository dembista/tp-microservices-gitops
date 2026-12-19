package sn.sunuagri.commandes;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import feign.RetryableException;

@Component
@ConditionalOnProperty(name = "commandes.client", havingValue = "feign")
public class CatalogueFeign implements CatalogueProduits {

    private final ProduitsFeignClient client;

    public CatalogueFeign(ProduitsFeignClient client) {
        this.client = client;
    }

    @Override
    public ProduitDetail trouver(String nom) {
        try {
            return client.trouver(nom);
        } catch (FeignException.NotFound e) {
            throw new ProduitInconnuException(nom);
        } catch (RetryableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le catalogue des produits ne répond pas");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le catalogue des produits ne répond pas");
        }
    }
}
