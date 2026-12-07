package net.essadiki.expedition.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import net.essadiki.expedition.state.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ExpeditionApp extends Application {

    private Expedition expedition;
    private Troncon troncon;

    private Label labelCout;
    private Label labelEtat;
    private Label message;

    private Label preparation;
    private Label transit;
    private Label livraison;

    private ComboBox<String> tarif;
    private ComboBox<Role> role;

    private CheckBox suivi;
    private CheckBox manutention;

    private TextArea journal;

    @Override
    public void start(Stage stage) {

        initialiserModele();

        // En-tete

        Label logo = new Label("LogiTrack");
        logo.getStyleClass().add("logo");

        Label sousTitre =
                new Label("Gestion des expeditions");

        sousTitre.getStyleClass().add("subtitle");

        VBox branding = new VBox(4, logo, sousTitre);

        Label enset = new Label("ENSET | GLSID");
        enset.getStyleClass().add("header-badge");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox header = new HBox(branding, espace, enset);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");

        // Titre principal

        Label titre = new Label("Tableau de bord");
        titre.getStyleClass().add("page-title");

        Label description = new Label(
                "Suivi et gestion des expeditions logistiques");

        description.getStyleClass().add("muted");

        // Cartes statistiques

        Label reference = new Label("C001");
        Label poids = new Label("2 kg");

        labelCout = new Label();
        labelEtat = new Label();

        HBox statistiques = new HBox(
                15,
                carteStatistique("REFERENCE COLIS", reference),
                carteStatistique("POIDS", poids),
                carteStatistique("COUT TOTAL", labelCout),
                carteStatistique("ETAT ACTUEL", labelEtat)
        );

        // Itineraire

        HBox route = new HBox(
                18,
                site("01", "Casablanca", "Depot"),
                fleche("100 km"),
                site("02", "Mohammedia", "Centre de tri"),
                fleche("50 km"),
                site("03", "Rabat", "Point relais")
        );

        route.setAlignment(Pos.CENTER);

        VBox carteRoute = carte(
                "Itineraire de l'expedition", route);

        // Suivi des etats

        preparation = new Label("1. Preparation");
        transit = new Label("2. En transit");
        livraison = new Label("3. Livree");

        HBox progression = new HBox(
                20,
                preparation,
                new Label("---->"),
                transit,
                new Label("---->"),
                livraison
        );

        progression.setAlignment(Pos.CENTER);

        VBox carteSuivi = carte(
                "Suivi de l'expedition", progression);

        // Configuration tarifaire

        tarif = new ComboBox<>();

        tarif.getItems().addAll(
                "Standard",
                "Express",
                "Ancien tarif"
        );

        tarif.setValue("Standard");
        tarif.setMaxWidth(Double.MAX_VALUE);

        suivi = new CheckBox("Suivi renforce (+3 DH)");

        manutention = new CheckBox(
                "Manutention speciale (+7 DH)");

        Button btnCalculer = bouton(
                "Estimer le cout", "primary-button");

        VBox configuration = new VBox(
                15,
                new Label("Politique tarifaire"),
                tarif,
                new Label("Options supplementaires"),
                suivi,
                manutention,
                btnCalculer
        );

        VBox carteTarif = carte(
                "Configuration tarifaire", configuration);

        // Gestion des operations

        role = new ComboBox<>();

        role.getItems().addAll(Role.values());
        role.setValue(Role.CLIENT);
        role.setMaxWidth(Double.MAX_VALUE);

        SecurityContext.setRole(Role.CLIENT);

        Button btnExpedier = bouton(
                "Expedier le colis", "primary-button");

        Button btnLivrer = bouton(
                "Confirmer la livraison", "success-button");

        Button btnReset = bouton(
                "Nouvelle expedition", "secondary-button");

        VBox operations = new VBox(
                15,
                new Label("Role utilisateur"),
                role,
                btnExpedier,
                btnLivrer,
                btnReset
        );

        VBox carteOperations = carte(
                "Gestion de l'expedition", operations);

        HBox actions = new HBox(
                15, carteTarif, carteOperations);

        HBox.setHgrow(carteTarif, Priority.ALWAYS);
        HBox.setHgrow(carteOperations, Priority.ALWAYS);

        carteTarif.setMaxWidth(Double.MAX_VALUE);
        carteOperations.setMaxWidth(Double.MAX_VALUE);

        carteTarif.setPrefWidth(450);
        carteOperations.setPrefWidth(450);

        // Journal d'activite

        journal = new TextArea();
        journal.setEditable(false);
        journal.setPrefRowCount(5);
        journal.setWrapText(true);

        message = new Label(
                "Application initialisee avec succes.");

        message.setWrapText(true);
        message.getStyleClass().add("success-message");

        VBox carteJournal = carte(
                "Journal d'activite", message, journal);

        // Evenements

        tarif.setOnAction(e ->
                executer(this::actualiserTarif));

        suivi.setOnAction(e ->
                executer(this::actualiserTarif));

        manutention.setOnAction(e ->
                executer(this::actualiserTarif));

        btnCalculer.setOnAction(e ->
                executer(() -> {
                    actualiserTarif();
                    afficherMessage(
                            "Cout estime : "
                                    + String.format(
                                    "%.2f DH",
                                    expedition.estimerCout()),
                            false
                    );
                }));

        role.setOnAction(e -> {

            SecurityContext.setRole(role.getValue());

            afficherMessage(
                    "Role actif : " + role.getValue(),
                    false
            );
        });

        btnExpedier.setOnAction(e ->
                executer(() -> {

                    expedition.expedier();

                    afficherMessage(
                            "Expedition effectuee avec succes.",
                            false
                    );
                }));

        btnLivrer.setOnAction(e ->
                executer(() -> {

                    expedition.confirmerLivraison();

                    afficherMessage(
                            "Livraison confirmee avec succes.",
                            false
                    );
                }));

        btnReset.setOnAction(e ->
                executer(this::reinitialiser));

        // Organisation principale

        VBox contenu = new VBox(
                18,
                titre,
                description,
                statistiques,
                carteRoute,
                carteSuivi,
                actions,
                carteJournal
        );

        contenu.setPadding(new Insets(25));

        ScrollPane scroll = new ScrollPane(contenu);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        VBox root = new VBox(header, scroll);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        actualiserAffichage();

        ajouterJournal("Application demarree.");

        Scene scene = new Scene(root, 1050, 850);

        scene.getStylesheets().add(
                getClass().getResource("/style.css")
                        .toExternalForm()
        );

        stage.setTitle(
                "LogiTrack - Gestion des expeditions");

        stage.setMinWidth(900);
        stage.setMinHeight(650);

        stage.setScene(scene);
        stage.show();
    }

    // Initialisation du modele

    private void initialiserModele() {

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

        // Notification graphique avec Observer

        expedition.abonner(e -> {

            if (journal != null) {
                ajouterJournal(
                        "Notification : nouvel etat = "
                                + e.getEtat());
            }
        });
    }

    // Strategy, Adapter et Decorator

    private void actualiserTarif() {

        if (!(expedition.getEtat()
                instanceof EtatPreparation)) {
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

        afficherMessage(
                "Configuration tarifaire actualisee.",
                false
        );
    }

    // Mise a jour de l'interface

    private void actualiserAffichage() {

        labelCout.setText(
                String.format(
                        "%.2f DH",
                        expedition.estimerCout()));

        labelEtat.setText(
                expedition.getEtat().toString());

        boolean enPreparation =
                expedition.getEtat()
                        instanceof EtatPreparation;

        boolean enTransit =
                expedition.getEtat()
                        instanceof EtatEnTransit;

        boolean livree =
                expedition.getEtat()
                        instanceof EtatLivree;

        preparation.getStyleClass().setAll(
                "step", "step-active");

        transit.getStyleClass().setAll(
                "step",
                enTransit || livree
                        ? "step-active" : "step-inactive"
        );

        livraison.getStyleClass().setAll(
                "step",
                livree
                        ? "step-active" : "step-inactive"
        );

        tarif.setDisable(!enPreparation);
        suivi.setDisable(!enPreparation);
        manutention.setDisable(!enPreparation);
    }

    // Gestion des erreurs

    private void executer(Runnable action) {

        try {
            action.run();

        } catch (Exception e) {

            afficherMessage(e.getMessage(), true);
        }

        actualiserAffichage();
    }

    private void afficherMessage(
            String texte, boolean erreur) {

        message.setText(texte);

        message.getStyleClass().setAll(
                "label",
                erreur
                        ? "error-message"
                        : "success-message"
        );

        ajouterJournal(
                (erreur ? "[ERREUR] " : "[INFO] ")
                        + texte
        );
    }

    private void ajouterJournal(String texte) {

        String heure = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss"));

        journal.appendText(
                "[" + heure + "] " + texte + "\n");
    }

    // Nouvelle expedition de demonstration

    private void reinitialiser() {

        initialiserModele();

        tarif.setValue("Standard");

        suivi.setSelected(false);
        manutention.setSelected(false);

        role.setValue(Role.CLIENT);
        SecurityContext.setRole(Role.CLIENT);

        actualiserTarif();

        afficherMessage(
                "Nouvelle expedition initialisee.",
                false
        );
    }

    // Composants graphiques reutilisables

    private VBox carteStatistique(
            String titre, Label valeur) {

        Label label = new Label(titre);
        label.getStyleClass().add("stat-title");

        valeur.getStyleClass().add("stat-value");

        VBox box = new VBox(10, label, valeur);

        box.getStyleClass().add("card");
        box.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    private VBox carte(
            String titre, javafx.scene.Node... elements) {

        Label label = new Label(titre);

        label.getStyleClass().add("card-title");

        VBox box = new VBox(16);

        box.getChildren().add(label);
        box.getChildren().addAll(elements);

        box.getStyleClass().add("card");

        return box;
    }

    private VBox site(
            String numero, String nom, String type) {

        Label cercle = new Label(numero);
        cercle.getStyleClass().add("site-circle");

        Label ville = new Label(nom);
        ville.getStyleClass().add("site-name");

        Label categorie = new Label(type);
        categorie.getStyleClass().add("muted");

        VBox box = new VBox(
                8, cercle, ville, categorie);

        box.setAlignment(Pos.CENTER);

        return box;
    }

    private VBox fleche(String distance) {

        Label km = new Label(distance);
        km.getStyleClass().add("muted");

        Label ligne = new Label("-------->");
        ligne.getStyleClass().add("route-arrow");

        VBox box = new VBox(5, km, ligne);
        box.setAlignment(Pos.CENTER);

        return box;
    }

    private Button bouton(
            String texte, String style) {

        Button button = new Button(texte);

        button.getStyleClass().add(style);

        button.setMaxWidth(Double.MAX_VALUE);

        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}