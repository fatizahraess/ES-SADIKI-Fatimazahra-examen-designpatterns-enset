package net.essadiki.expedition.observer;

import net.essadiki.expedition.model.Expedition;

public class ServiceInformationClient
        implements Observateur {

    @Override
    public void actualiser(Expedition e) {
        System.out.println(
                "[Information client] Votre colis "
                        + e.getColis().getReference()
                        + " est maintenant : " + e.getEtat()
        );
    }
}