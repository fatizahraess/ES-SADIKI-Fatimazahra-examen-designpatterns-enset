package net.essadiki.expedition.model;

import net.essadiki.expedition.state.*;
import net.essadiki.expedition.observer.Observateur;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Expedition {

    private final Colis colis;

    private final List<Troncon> itineraire =
            new ArrayList<>();

    private EtatExpedition etat;

    private final List<Observateur> observateurs =
            new ArrayList<>();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
        this.etat = new EtatPreparation();
    }

    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void ajouterTronconInterne(Troncon troncon) {

        if (!(etat instanceof EtatPreparation)) {
            throw new IllegalStateException(
                    "Modification interdite"
            );
        }

        Objects.requireNonNull(troncon);

        if (!itineraire.isEmpty()) {

            Troncon dernier =
                    itineraire.get(itineraire.size() - 1);

            if (!dernier.getArrivee()
                    .equals(troncon.getDepart())) {

                throw new IllegalArgumentException(
                        "Itineraire non continu"
                );
            }
        }

        itineraire.add(troncon);
    }

    public boolean itineraireValide() {

        if (itineraire.isEmpty()) {
            return false;
        }

        for (int i = 0; i < itineraire.size() - 1; i++) {

            if (!itineraire.get(i).getArrivee()
                    .equals(itineraire.get(i + 1)
                            .getDepart())) {
                return false;
            }
        }

        return true;
    }

    public double estimerCout() {

        if (!itineraireValide()) {
            throw new IllegalStateException(
                    "Itineraire invalide"
            );
        }

        double total = 0;

        for (Troncon troncon : itineraire) {
            total += troncon.calculerCout(
                    colis.getPoids()
            );
        }

        return total;
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void changerEtat(EtatExpedition nouvelEtat) {

        boolean transitionValide =
                (etat instanceof EtatPreparation
                        && nouvelEtat instanceof EtatEnTransit
                        && itineraireValide())
                        ||
                        (etat instanceof EtatEnTransit
                                && nouvelEtat instanceof EtatLivree);

        if (!transitionValide) {
            throw new IllegalStateException(
                    "Transition interdite"
            );
        }

        this.etat = nouvelEtat;

        notifierObservateurs();
    }

    // Pattern Observer

    public void abonner(Observateur o) {

        Objects.requireNonNull(o);

        if (!observateurs.contains(o)) {
            observateurs.add(o);
        }
    }

    public void desabonner(Observateur o) {
        observateurs.remove(o);
    }

    private void notifierObservateurs() {

        for (Observateur o : List.copyOf(observateurs)) {
            try {
                o.actualiser(this);
            } catch (RuntimeException ex) {
                System.err.println(
                        "Erreur de notification : "
                                + ex.getMessage()
                );
            }
        }
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return List.copyOf(itineraire);
    }
}