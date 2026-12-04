
package com.example.firebaseprobe;

import com.example.backend.config.FirebaseConfig;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.repository.FirestoreAccess;
import com.example.backend.dto.CatalogueDtos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Configuration
@EnableAutoConfiguration
@Import({
    FirebaseConfig.class,
    FirestoreAccess.class,
    CategorieRepository.class,
    FirebaseApiApplication.CategorieController.class
})
public class FirebaseApiApplication {

    public static void main(String[] args) {

        SpringApplication.run(
            FirebaseApiApplication.class, args
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth
            .requestMatchers(
                HttpMethod.GET, "/api/categories"
            ).permitAll()
            .anyRequest().denyAll()
        );

        return http.build();
    }

    @RestController
    public static class CategorieController {

        private final CategorieRepository repository;

        public CategorieController(
                CategorieRepository repository) {

            this.repository = repository;
        }

        @GetMapping(value = "/api/categories", produces = "application/json")
        public List<CatalogueDtos.CategorieDto> categories() {

            return repository.findAll()
                .stream()
                .map(c -> new CatalogueDtos.CategorieDto(
                    c.getIdCategorie(),
                    c.getNom(),
                    c.getDescription(),
                    c.getIcone()
                ))
                .toList();
        }
    }
}
