package net.essadiki.expedition.strategy;

public class TarifStandard implements PolitiqueTarifaire {

    @Override
    public double calculerPrix(double poids, double distance) {
        return 5 + 0.08 * distance + 1.50 * poids;
    }
}