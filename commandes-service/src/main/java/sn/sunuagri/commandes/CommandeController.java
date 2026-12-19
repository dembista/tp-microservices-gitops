package sn.sunuagri.commandes;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class CommandeController {

    private final CatalogueResilient catalogue;
    private final CommandeRepository repository;

    public CommandeController(CatalogueResilient catalogue, CommandeRepository repository) {
        this.catalogue = catalogue;
        this.repository = repository;
    }

    @Operation(summary = "Passer une commande", description = "Exemple body: {\"produit\":\"arachide\",\"quantiteKg\":100}")
    @PostMapping("/api/commandes")
    public Commande passer(@RequestBody NouvelleCommande demande) {
        ProduitDetail produit = catalogue.trouver(demande.produit());
        long montant = (long) produit.prixKgXof() * demande.quantiteKg();
        Commande commande = new Commande(produit.nom(), demande.quantiteKg(),
                produit.prixKgXof(), montant, produit.instance());
        repository.save(new CommandeEntity(commande.produit(), commande.quantiteKg(),
                commande.prixKgXof(), commande.montantXof(), commande.prixFourniPar()));
        return commande;
    }

    @Operation(summary = "Lister les commandes enregistrees")
    @GetMapping("/api/commandes")
    public List<CommandeEntity> lister() {
        return repository.findAll();
    }
}
