package net.essadiki.expedition.state;

import net.essadiki.expedition.model.Expedition;
import net.essadiki.expedition.model.Troncon;

public interface EtatExpedition {

    void ajouterTroncon(Expedition e, Troncon t);

    void expedier(Expedition e);

    void confirmerLivraison(Expedition e);
}