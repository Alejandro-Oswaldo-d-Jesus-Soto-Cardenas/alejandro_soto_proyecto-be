package pe.edu.vallegrande.vinumaw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@ComponentScan(basePackages = {"pe.edu.vallegrande.vinumaw", "pe.edu.vallegrande.vinumaw.rest", "pe.edu.vallegrande.vinumaw.service", "pe.edu.vallegrande.vinumaw.service.impl", "pe.edu.vallegrande.vinumaw.repository"})
@OpenAPIDefinition(info = @Info(title = "Vinumaw API", version = "1.0", description = "API para gestionar productos y otras entidades"))
public class VinumawApplication {

    public static void main(String[] args) {
        SpringApplication.run(VinumawApplication.class, args);
    }
}