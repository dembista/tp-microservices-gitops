package sn.sunuagri.produits;

import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class ProduitController {

    public record Produit(String nom, int prixKgXof) { }
    public record ProduitDetail(String nom, int prixKgXof, String instance) { }

    private final ProduitRepository repository;
    private final Environment env;

    public ProduitController(ProduitRepository repository, Environment env) {
        this.repository = repository;
        this.env = env;
    }

    @Operation(summary = "Lister tous les produits")
    @GetMapping("/api/produits")
    public List<Produit> produits() {
        return repository.findAll().stream()
                .map(p -> new Produit(p.getNom(), p.getPrixKgXof()))
                .toList();
    }

    @Operation(summary = "Ajouter un produit", description = "Exemple body: {\"nom\":\"tomate\",\"prixKgXof\":600}")
    @PostMapping("/api/produits")
    public Produit ajouter(@RequestBody Produit produit) {
        if (produit.nom() == null || produit.nom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom du produit est obligatoire");
        }
        ProduitEntity saved = repository.save(new ProduitEntity(produit.nom().toLowerCase(), produit.prixKgXof()));
        return new Produit(saved.getNom(), saved.getPrixKgXof());
    }

    @Operation(summary = "Detail d'un produit par nom")
    @GetMapping("/api/produits/{nom}")
    public ProduitDetail detail(@PathVariable String nom) {
        return repository.findById(nom.toLowerCase())
                .map(p -> new ProduitDetail(p.getNom(), p.getPrixKgXof(),
                        env.getProperty("local.server.port")))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produit inconnu : " + nom));
    }

    @Operation(summary = "Voir l'instance qui repond")
    @GetMapping("/api/produits/instance")
    public String instance() {
        return "Instance sur le port " + env.getProperty("local.server.port");
    }

    @Operation(summary = "Voir la configuration chargee")
    @GetMapping("/api/produits/config")
    public String config() {
        return env.getProperty("message.bienvenue",
                "message.bienvenue non charge (config-server injoignable)");
    }
}
