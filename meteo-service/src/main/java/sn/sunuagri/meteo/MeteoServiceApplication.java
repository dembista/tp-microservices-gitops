package sn.sunuagri.meteo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(servers = {
        @Server(url = "/", description = "Gateway"),
        @Server(url = "http://localhost:8082", description = "meteo-service direct")
})
@SpringBootApplication
public class MeteoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MeteoServiceApplication.class, args);
    }
}
