package sn.sunuagri.commandes;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "produits-service")
public interface ProduitsFeignClient {

    @GetMapping("/api/produits/{nom}")
    ProduitDetail trouver(@PathVariable("nom") String nom);
}
