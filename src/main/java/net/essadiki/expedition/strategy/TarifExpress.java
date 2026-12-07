package net.essadiki.expedition.strategy;

public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double calculerPrix(double poids, double distance) {
        return 10 + 0.12 * distance + 2 * poids;
    }
}