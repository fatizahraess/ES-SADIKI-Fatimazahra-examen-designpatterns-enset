package net.essadiki.expedition.model;

import net.essadiki.expedition.strategy.PolitiqueTarifaire;
import java.util.Objects;

public class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distance;

    private PolitiqueTarifaire politique;

    public Troncon(Site depart, Site arrivee,
                   double distance,
                   PolitiqueTarifaire politique) {

        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException(
                    "La distance doit être strictement positive"
            );
        }

        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        this.distance = distance;
        this.politique = Objects.requireNonNull(politique);
    }

    public double calculerCout(double poids) {
        return politique.calculerPrix(poids, distance);
    }

    public void setPolitique(PolitiqueTarifaire politique) {
        this.politique = Objects.requireNonNull(politique);
    }

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistance() {
        return distance;
    }

}