package net.essadiki.expedition.state;

import net.essadiki.expedition.model.Expedition;
import net.essadiki.expedition.model.Troncon;

public class EtatEnTransit implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition e, Troncon t) {
        throw new IllegalStateException(
                "Modification de l'itineraire interdite"
        );
    }

    @Override
    public void expedier(Expedition e) {
        throw new IllegalStateException(
                "Expedition deja en transit"
        );
    }

    @Override
    public void confirmerLivraison(Expedition e) {
        e.changerEtat(new EtatLivree());
    }

    @Override
    public String toString() {
        return "En transit";
    }
}