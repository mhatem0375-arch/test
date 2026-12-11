package com.formation.catalogue.controller;

import com.formation.catalogue.model.Produit;
import com.formation.catalogue.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProduitController {

    private final ProduitService service;
    private final String version;

    public ProduitController(ProduitService service, @Value("${app.version:dev}") String version) {
        this.service = service;
        this.version = version;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Bienvenue sur le catalogue DevOps", "version", version);
    }

    @GetMapping("/produits")
    public List<Produit> lister() {
        return service.lister();
    }

    @GetMapping("/produits/{id}")
    public ResponseEntity<Produit> trouver(@PathVariable Long id) {
        return service.trouver(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/produits")
    public ResponseEntity<Produit> ajouter(@Valid @RequestBody Produit produit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajouter(produit));
    }

    @DeleteMapping("/produits/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        return service.supprimer(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
