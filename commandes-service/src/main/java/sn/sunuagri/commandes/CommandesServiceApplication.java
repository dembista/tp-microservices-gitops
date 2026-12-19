package sn.sunuagri.commandes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(servers = {
        @Server(url = "/", description = "Gateway"),
        @Server(url = "http://localhost:8084", description = "commandes-service direct")
})
@SpringBootApplication
@EnableFeignClients
public class CommandesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommandesServiceApplication.class, args);
    }
}
