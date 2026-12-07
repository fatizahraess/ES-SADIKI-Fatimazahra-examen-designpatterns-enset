package net.essadiki.expedition.state;

import net.essadiki.expedition.model.Expedition;
import net.essadiki.expedition.model.Troncon;

public class EtatLivree implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition e, Troncon t) {
        throw new IllegalStateException(
                "Modification de l'itineraire interdite"
        );
    }

    @Override
    public void expedier(Expedition e) {
        throw new IllegalStateException(
                "Expedition deja livree"
        );
    }

    @Override
    public void confirmerLivraison(Expedition e) {
        throw new IllegalStateException(
                "Livraison deja confirmee"
        );
    }

    @Override
    public String toString() {
        return "Livree";
    }
}