package net.essadiki.expedition.decorator;

import net.essadiki.expedition.strategy.PolitiqueTarifaire;

public abstract class OptionTarifaire
        implements PolitiqueTarifaire {

    protected final PolitiqueTarifaire politique;

    public OptionTarifaire(PolitiqueTarifaire politique) {
        this.politique = politique;
    }
}