package sn.sunuagri.commandes;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Component
@ConditionalOnProperty(name = "commandes.client", havingValue = "resttemplate")
public class CatalogueRestTemplate implements CatalogueProduits {

    private final RestTemplate restTemplate;

    public CatalogueRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ProduitDetail trouver(String nom) {
        try {
            return restTemplate.getForObject(
                    "http://produits-service/api/produits/{nom}", ProduitDetail.class, nom);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProduitInconnuException(nom);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le catalogue des produits ne répond pas");
        }
    }
}
