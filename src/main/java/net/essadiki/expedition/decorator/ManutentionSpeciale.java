package net.essadiki.expedition.decorator;

import net.essadiki.expedition.strategy.PolitiqueTarifaire;

public class ManutentionSpeciale extends OptionTarifaire {

    public ManutentionSpeciale(PolitiqueTarifaire politique) {
        super(politique);
    }

    @Override
    public double calculerPrix(double poids, double distance) {
        return politique.calculerPrix(poids, distance) + 7;
    }
}