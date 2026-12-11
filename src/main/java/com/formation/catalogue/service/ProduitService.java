package com.formation.catalogue.service;

import com.formation.catalogue.model.Produit;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProduitService {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProduitService() {
        ajouter(new Produit(null, "Clavier", 29.90));
        ajouter(new Produit(null, "Souris", 19.90));
        ajouter(new Produit(null, "Ecran 24 pouces", 149.00));
    }

    public List<Produit> lister() {
        List<Produit> resultat = new ArrayList<>(produits.values());
        resultat.sort((a, b) -> a.id().compareTo(b.id()));
        return resultat;
    }

    public Optional<Produit> trouver(Long id) {
        return Optional.ofNullable(produits.get(id));
    }

    public Produit ajouter(Produit produit) {
        Produit cree = produit.avecId(sequence.incrementAndGet());
        produits.put(cree.id(), cree);
        return cree;
    }

    public boolean supprimer(Long id) {
        return produits.remove(id) != null;
    }

    public double prixTTC(Produit produit, double tauxTva) {
        if (tauxTva < 0) {
            throw new IllegalArgumentException("Le taux de TVA ne peut pas etre negatif");
        }
        return Math.round(produit.prix() * (1 + tauxTva) * 100.0) / 100.0;
    }
}
