package sn.sunuagri.produits;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(servers = {
        @Server(url = "/", description = "Gateway"),
        @Server(url = "http://localhost:8081", description = "produits-service 8081"),
        @Server(url = "http://localhost:8083", description = "produits-service 8083")
})
@SpringBootApplication
public class ProduitsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProduitsServiceApplication.class, args);
    }
}
