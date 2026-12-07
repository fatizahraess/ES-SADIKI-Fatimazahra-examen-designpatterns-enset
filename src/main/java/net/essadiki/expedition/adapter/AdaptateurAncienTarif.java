package net.essadiki.expedition.adapter;

import net.essadiki.expedition.strategy.PolitiqueTarifaire;

public class AdaptateurAncienTarif
        implements PolitiqueTarifaire {

    private final AncienCalculateur calculateur;

    public AdaptateurAncienTarif(
            AncienCalculateur calculateur) {

        this.calculateur = calculateur;
    }

    @Override
    public double calculerPrix(double poids,
                               double distance) {

        int poidsGrammes =
                Math.toIntExact(Math.round(poids * 1000));

        int prixCentimes =
                calculateur.prixCentimes(
                        poidsGrammes, distance
                );

        return prixCentimes / 100.0;
    }
}