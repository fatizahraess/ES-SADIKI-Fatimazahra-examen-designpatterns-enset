package net.essadiki.expedition.decorator;

import net.essadiki.expedition.strategy.PolitiqueTarifaire;

public class SuiviRenforce extends OptionTarifaire {

    public SuiviRenforce(PolitiqueTarifaire politique) {
        super(politique);
    }

    @Override
    public double calculerPrix(double poids, double distance) {
        return politique.calculerPrix(poids, distance) + 3;
    }
}