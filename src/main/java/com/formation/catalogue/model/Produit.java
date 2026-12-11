package com.formation.catalogue.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record Produit(
        Long id,
        @NotBlank String nom,
        @PositiveOrZero double prix) {

    public Produit avecId(Long nouvelId) {
        return new Produit(nouvelId, nom, prix);
    }
}
