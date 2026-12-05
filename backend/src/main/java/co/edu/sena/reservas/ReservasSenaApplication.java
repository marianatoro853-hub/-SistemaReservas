package co.edu.sena.reservas;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Clase principal de inicio para el Sistema de Gestión de Reservas
 * Escuela Gastronómica SENA Risaralda.
 * 
 * @author Mariana Toro
 */
@SpringBootApplication
public class ReservasSenaApplication {

    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Bogota"));
    }

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Bogota"));
        SpringApplication.run(ReservasSenaApplication.class, args);
    }
}
