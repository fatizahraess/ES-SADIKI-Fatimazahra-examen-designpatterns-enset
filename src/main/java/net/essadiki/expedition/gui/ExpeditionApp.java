package net.essadiki.expedition.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import net.essadiki.expedition.model.*;
import net.essadiki.expedition.strategy.*;
import net.essadiki.expedition.adapter.*;
import net.essadiki.expedition.decorator.*;
import net.essadiki.expedition.observer.*;
import net.essadiki.expedition.security.*;

public class ExpeditionApp extends Application {

    private Expedition expedition;
    private Troncon troncon;

    private Label labelEtat;
    private Label labelCout;
    private Label message;

    private ComboBox<String> tarif;
    private ComboBox<Role> role;

    private CheckBox suivi;
    private CheckBox manutention;

    @Override
    public void start(Stage stage) {

        // Initialisation du modele

        Site s1 = new Site(
                "S1", "Casablanca", TypeSite.DEPOT);

        Site s2 = new Site(
                "S2", "Mohammedia", TypeSite.CENTRE_TRI);

        Site s3 = new Site(
                "S3", "Rabat", TypeSite.POINT_RELAIS);

        Colis colis = new Colis("C001", 2);

        expedition = new Expedition(colis);

        troncon = new Troncon(
                s1, s2, 100, new TarifStandard());

        expedition.ajouterTroncon(troncon);

        expedition.ajouterTroncon(
                new Troncon(
                        s2, s3, 50, new TarifExpress()));

        expedition.abonner(new TableauDeBord());
        expedition.abonner(
                new ServiceInformationClient());

        // Titre

        Label titre = new Label("Gestion des expeditions");

        titre.setStyle(
                "-fx-font-size: 24px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #263746;"
        );

        Label informations = new Label(
                "Colis : C001 | Poids : 2 kg");

        Label itineraire = new Label(
                "Casablanca -> Mohammedia -> Rabat");

        // Strategy et Adapter

        tarif = new ComboBox<>();

        tarif.getItems().addAll(
                "Standard", "Express", "Ancien tarif");

        tarif.setValue("Standard");

        // Decorator

        suivi = new CheckBox(
                "Suivi renforce (+3 DH)");

        manutention = new CheckBox(
                "Manutention speciale (+7 DH)");

        // Role utilisateur

        role = new ComboBox<>();

        role.getItems().addAll(Role.values());
        role.setValue(Role.CLIENT);

        SecurityContext.setRole(Role.CLIENT);

        role.setOnAction(e ->
                SecurityContext.setRole(role.getValue()));

        // Informations de suivi

        labelEtat = new Label();
        labelCout = new Label();
        message = new Label();

        message.setWrapText(true);

        labelCout.setStyle(
                "-fx-font-size: 20px;"
                        + "-fx-font-weight: bold;"
        );

        // Boutons

        Button btnCalculer =
                new Button("Estimer le cout");

        Button btnExpedier =
                new Button("Expedier");

        Button btnLivrer =
                new Button("Confirmer livraison");

        btnCalculer.setOnAction(e ->
                executer(this::actualiserTarif));

        btnExpedier.setOnAction(e ->
                executer(() -> {
                    expedition.expedier();
                    message.setText("Expedition reussie");
                }));

        btnLivrer.setOnAction(e ->
                executer(() -> {
                    expedition.confirmerLivraison();
                    message.setText("Livraison confirmee");
                }));

        // Mise a jour dynamique du tarif

        tarif.setOnAction(e ->
                executer(this::actualiserTarif));

        suivi.setOnAction(e ->
                executer(this::actualiserTarif));

        manutention.setOnAction(e ->
                executer(this::actualiserTarif));

        // Organisation graphique

        HBox boutons = new HBox(
                10, btnCalculer, btnExpedier, btnLivrer);

        VBox root = new VBox(
                14,
                titre,
                new Separator(),
                informations,
                itineraire,
                new Separator(),
                new Label("Politique tarifaire :"),
                tarif,
                suivi,
                manutention,
                new Separator(),
                new Label("Role utilisateur :"),
                role,
                labelCout,
                labelEtat,
                boutons,
                message
        );

        root.setPadding(new Insets(25));

        root.setStyle(
                "-fx-background-color: #f5f7fa;"
                        + "-fx-font-family: Arial;"
        );

        actualiserAffichage();

        Scene scene = new Scene(root, 650, 560);

        stage.setTitle("Gestion des expeditions");
        stage.setScene(scene);
        stage.show();
    }

    private void actualiserTarif() {

        if (!(expedition.getEtat()
                instanceof net.essadiki.expedition.state.EtatPreparation)) {
            return;
        }

        PolitiqueTarifaire politique;

        switch (tarif.getValue()) {

            case "Express":
                politique = new TarifExpress();
                break;

            case "Ancien tarif":
                politique = new AdaptateurAncienTarif(
                        new AncienCalculateur());
                break;

            default:
                politique = new TarifStandard();
        }

        if (suivi.isSelected()) {
            politique = new SuiviRenforce(politique);
        }

        if (manutention.isSelected()) {
            politique =
                    new ManutentionSpeciale(politique);
        }

        troncon.setPolitique(politique);

        message.setText("Tarif actualise");
    }

    private void actualiserAffichage() {

        labelEtat.setText(
                "Etat : " + expedition.getEtat());

        labelCout.setText(
                String.format(
                        "Cout total : %.2f DH",
                        expedition.estimerCout()));

        boolean preparation =
                expedition.getEtat()
                        instanceof net.essadiki.expedition.state.EtatPreparation;

        tarif.setDisable(!preparation);
        suivi.setDisable(!preparation);
        manutention.setDisable(!preparation);
    }

    private void executer(Runnable action) {

        try {

            action.run();

            message.setStyle(
                    "-fx-text-fill: green;");

        } catch (Exception e) {

            message.setText(e.getMessage());

            message.setStyle(
                    "-fx-text-fill: red;");
        }

        actualiserAffichage();
    }

    public static void main(String[] args) {
        launch(args);
    }
}