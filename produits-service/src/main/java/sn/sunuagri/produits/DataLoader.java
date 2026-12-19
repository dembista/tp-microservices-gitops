package sn.sunuagri.produits;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadProduits(ProduitRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new ProduitEntity("arachide", 500),
                        new ProduitEntity("mil", 300),
                        new ProduitEntity("oignon", 400)
                ));
            }
        };
    }
}
