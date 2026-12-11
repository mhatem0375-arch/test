package com.formation.catalogue;

import com.formation.catalogue.model.Produit;
import com.formation.catalogue.service.ProduitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProduitServiceTest {

    private ProduitService service;

    @BeforeEach
    void setUp() {
        service = new ProduitService();
    }

    @Test
    void listeInitialeContientTroisProduits() {
        assertEquals(3, service.lister().size());
    }

    @Test
    void ajouterAttribueUnNouvelId() {
        Produit cree = service.ajouter(new Produit(null, "Casque", 59.0));
        assertEquals(4L, cree.id());
        assertTrue(service.trouver(4L).isPresent());
    }

    @Test
    void supprimerUnProduitInexistantRetourneFaux() {
        assertFalse(service.supprimer(999L));
    }

    @Test
    void prixTTCAvecTva20() {
        assertEquals(120.0, service.prixTTC(new Produit(1L, "Test", 100.0), 0.20));
    }

    @Test
    void prixTTCRefuseUneTvaNegative() {
        Produit p = new Produit(1L, "Test", 100.0);
        assertThrows(IllegalArgumentException.class, () -> service.prixTTC(p, -0.1));
    }
}
