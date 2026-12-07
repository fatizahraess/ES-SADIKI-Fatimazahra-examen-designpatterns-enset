package net.essadiki.expedition.observer;

import net.essadiki.expedition.model.Expedition;

public class TableauDeBord implements Observateur {

    @Override
    public void actualiser(Expedition e) {
        System.out.println(
                "[Tableau de bord] Colis "
                        + e.getColis().getReference()
                        + " : " + e.getEtat()
        );
    }
}