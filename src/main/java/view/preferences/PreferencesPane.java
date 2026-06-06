package view.preferences;

import application.BenzenoidApplication;
import application.Settings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class PreferencesPane extends BorderPane {

    private final BenzenoidApplication application;

    public PreferencesPane(BenzenoidApplication application) {
        this.application = application;
        initialize();
    }

    private void initialize() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
                buildDisplayTab(),
                buildInterfaceTab(),
                buildAboutTab()
        );

        this.setCenter(tabPane);
        this.setPadding(new Insets(10));
    }

    private Tab buildDisplayTab() {
        Tab tab = new Tab("Affichage");

        Settings settings = application.getSettings();

        Label pageSizeLabel = new Label("Molécules par page :");

        Spinner<Integer> pageSizeSpinner = new Spinner<>(5, 200, settings.getPageSize(), 5);
        pageSizeSpinner.setEditable(true);
        pageSizeSpinner.setPrefWidth(90);

        Label pageSizeNote = new Label("(appliqué à la prochaine ouverture de page)");
        pageSizeNote.setStyle("-fx-text-fill: #888; -fx-font-size: 11;");

        Button applyButton = new Button("Appliquer");
        applyButton.setOnAction(e -> {
            int value = pageSizeSpinner.getValue();
            settings.setPageSize(value);
            settings.save();
        });

        HBox row = new HBox(10, pageSizeLabel, pageSizeSpinner, applyButton);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12, row, pageSizeNote);
        content.setPadding(new Insets(20));

        tab.setContent(content);
        return tab;
    }

    private Tab buildInterfaceTab() {
        Tab tab = new Tab("Interface");

        Settings settings = application.getSettings();

        CheckBox rememberSizeBox = new CheckBox("Mémoriser la taille de la fenêtre");
        rememberSizeBox.setSelected(settings.remembersSize());
        rememberSizeBox.setOnAction(e -> {
            settings.setRemembersSize(rememberSizeBox.isSelected());
            settings.save();
        });

        CheckBox homeWindowBox = new CheckBox("Afficher la fenêtre d'accueil au démarrage");
        homeWindowBox.setSelected(settings.isDisplayHomeWindow());
        homeWindowBox.setOnAction(e -> {
            settings.setDisplayHomeWindow(homeWindowBox.isSelected());
            settings.save();
        });

        VBox content = new VBox(14, rememberSizeBox, homeWindowBox);
        content.setPadding(new Insets(20));

        tab.setContent(content);
        return tab;
    }

    private Tab buildAboutTab() {
        Tab tab = new Tab("À propos");

        ImageView logo = new ImageView(new Image("resources/graphics/benzAI-image.png"));
        logo.setFitHeight(200);
        logo.setFitWidth(242);
        logo.setPreserveRatio(true);

        Label benzaiLabel = new Label("BenzAI ");
        Label softwareLabel = new Label("Software");
        benzaiLabel.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, FontPosture.ITALIC, 36));
        softwareLabel.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.NORMAL, FontPosture.REGULAR, 36));
        HBox titleBox = new HBox(3, benzaiLabel, softwareLabel);

        Label versionLabel = new Label("Version 1.1");

        Hyperlink releases = new Hyperlink("releases");
        releases.setOnAction(e -> application.getHostServices().showDocument("https://github.com/benzAI-team/BenzAI/releases"));
        HBox versionBox = new HBox(3, versionLabel, releases);

        Label descLabel = new Label(
                "BenzAI is an open-source software for chemists that addresses\n" +
                "several questions about benzenoids using artificial intelligence\ntechniques.");

        Hyperlink website = new Hyperlink("Visit our website");
        website.setOnAction(e -> application.getHostServices().showDocument("https://benzai-team.github.io/"));
        Label teamLabel = new Label("Developed by benzAI-team ");
        HBox teamBox = new HBox(3, teamLabel, website);

        VBox textBox = new VBox(10, titleBox, versionBox, descLabel, teamBox);
        textBox.setPadding(new Insets(15));

        HBox content = new HBox(20, logo, textBox);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER_LEFT);

        tab.setContent(content);
        return tab;
    }
}
