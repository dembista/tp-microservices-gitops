package sn.sunuagri.meteo;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class MeteoController {

    public record Meteo(String ville, int temperature, String ciel) { }

    @Value("${meteo.temperature:31}")
    private int temperature;

    @Value("${meteo.ciel:ensoleille}")
    private String ciel;

    @Operation(summary = "Meteo d'une ville")
    @GetMapping("/api/meteo/{ville}")
    public Meteo meteo(@PathVariable String ville) {
        return new Meteo(ville, temperature, ciel);
    }

    @Operation(summary = "Exemples de meteo (villes)")
    @GetMapping("/api/meteo")
    public List<Meteo> meteoExemples() {
        return List.of(
                new Meteo("Dakar", temperature, ciel),
                new Meteo("Thies", temperature, ciel),
                new Meteo("Saint-Louis", temperature, ciel)
        );
    }
}
