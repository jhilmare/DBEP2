package com.perutravel.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class PeruTravelBackendApplication {

    public static void main(String[] args) throws Exception {
        // Garantiza que la carpeta ./data exista antes de abrir la BD SQLite
        Files.createDirectories(Path.of("data"));
        SpringApplication.run(PeruTravelBackendApplication.class, args);
    }
}
