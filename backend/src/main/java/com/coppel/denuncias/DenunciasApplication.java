package com.coppel.denuncias;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API REST del portal de denuncias.
 */
@SpringBootApplication
public class DenunciasApplication {

    public static void main(String[] args) {
        SpringApplication.run(DenunciasApplication.class, args);
    }
}
