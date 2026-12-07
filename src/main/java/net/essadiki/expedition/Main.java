package net.essadiki.expedition;

import net.essadiki.expedition.model.*;
import net.essadiki.expedition.strategy.*;
import net.essadiki.expedition.adapter.*;
import net.essadiki.expedition.decorator.*;
import net.essadiki.expedition.observer.*;
import net.essadiki.expedition.security.*;

public class Main {

    public static void main(String[] args) {

        // Creation des sites et du colis

        Site s1 = new Site(
                "S1", "Casablanca", TypeSite.DEPOT);

        Site s2 = new Site(
                "S2", "Mohammedia", TypeSite.CENTRE_TRI);

        Site s3 = new Site(
                "S3", "Rabat", TypeSite.POINT_RELAIS);

        Colis colis = new Colis("C001", 2);

        Expedition expedition = new Expedition(colis);

        Troncon t1 = new Troncon(
                s1, s2, 100, new TarifStandard());

        Troncon t2 = new Troncon(
                s2, s3, 50, new TarifExpress());

        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);

        // TEST 1 : Strategy

        System.out.println("\n===== TEST 1 : STRATEGY =====");

        System.out.println("Tarif standard : "
                + t1.calculerCout(2) + " DH");

        t1.setPolitique(new TarifExpress());

        System.out.println("Tarif express : "
                + t1.calculerCout(2) + " DH");

        t1.setPolitique(new TarifStandard());

        // TEST 2 : Adapter

        System.out.println("\n===== TEST 2 : ADAPTER =====");

        t1.setPolitique(
                new AdaptateurAncienTarif(
                        new AncienCalculateur()));

        System.out.println("Ancien tarif : "
                + t1.calculerCout(2) + " DH");

        t1.setPolitique(new TarifStandard());

        // TEST 3 : Decorator

        System.out.println("\n===== TEST 3 : DECORATOR =====");

        t1.setPolitique(
                new SuiviRenforce(t1.getPolitique()));

        t1.setPolitique(
                new ManutentionSpeciale(t1.getPolitique()));

        System.out.println("Troncon avec options : "
                + t1.calculerCout(2) + " DH");

        System.out.println("Cout total expedition : "
                + expedition.estimerCout() + " DH");

        // TEST 4 : Itineraire invalide

        System.out.println("\n===== TEST 4 : ITINERAIRE =====");

        try {
            expedition.ajouterTroncon(
                    new Troncon(s1, s3, 80,
                            new TarifStandard()));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // TEST 5 : Observer

        System.out.println("\n===== TEST 5 : OBSERVER =====");

        Observateur tableau = new TableauDeBord();

        Observateur client =
                new ServiceInformationClient();

        expedition.abonner(tableau);
        expedition.abonner(client);

        // TEST 6 : Acces refuse

        System.out.println("\n===== TEST 6 : SECURITE =====");

        SecurityContext.setRole(Role.CLIENT);

        try {
            expedition.expedier();
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Etat apres refus : "
                + expedition.getEtat());

        // TEST 7 : State et acces autorise

        System.out.println("\n===== TEST 7 : STATE =====");

        SecurityContext.setRole(Role.AGENT);

        // Transition invalide

        try {
            expedition.confirmerLivraison();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        // Preparation -> En transit

        expedition.expedier();

        System.out.println("Etat actuel : "
                + expedition.getEtat());

        // Modification interdite

        try {
            expedition.ajouterTroncon(
                    new Troncon(s3, s1, 100,
                            new TarifStandard()));
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        // Livraison refusee pour CLIENT

        SecurityContext.setRole(Role.CLIENT);

        try {
            expedition.confirmerLivraison();
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Etat apres refus : "
                + expedition.getEtat());

        // Desabonnement du service client

        expedition.desabonner(client);

        // En transit -> Livree

        SecurityContext.setRole(Role.AGENT);

        expedition.confirmerLivraison();

        System.out.println("Etat final : "
                + expedition.getEtat());

        // Transition interdite apres livraison

        try {
            expedition.expedier();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n===== FIN DES TESTS =====");
    }
}