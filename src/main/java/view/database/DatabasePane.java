package view.database;

import application.BenzenoidApplication;
import benzenoid.Benzenoid;
import database.BenzenoidCriterion;
import database.models.PropertiesEntry;
import http.Post;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import utils.Utils;
import view.collections.BenzenoidCollectionPane.DisplayType;
import view.collections.BenzenoidCollectionsManagerPane;
import view.database.boxes.HBoxDatabaseCriterion;
import view.database.boxes.HBoxDefaultDatabaseCriterion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DatabasePane extends ScrollPane {

	private final BenzenoidApplication application;
	private GridPane gridPane;

	private int nbCriterions;
	private ArrayList<ChoiceBoxDatabaseCriterion> choiceBoxesCriterions;
	private ArrayList<HBoxDatabaseCriterion> hBoxesCriterions;

	private Button addButton;
	private Button closeButton;

	private Button findButton;
	private ImageView loadIcon;

	private HBox buttonsBox;

	private ArrayList<Benzenoid> molecules;

	private Label titleLabel;
	private Label statusLabel;
	private ProgressIndicator searchIndicator;

	public DatabasePane(BenzenoidApplication application) {
		this.application = application;
		initialize();
	}

	private ArrayList<Integer> containsInvalidCriterion() {

		ArrayList<Integer> indexes = new ArrayList<>();

		for (int i = 0; i < hBoxesCriterions.size(); i++) {
			if (!hBoxesCriterions.get(i).isValid())
				indexes.add(i);
		}

		return indexes;
	}

	private void initialize() {

		titleLabel = new Label("Import benzenoids from database");
		titleLabel.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, FontPosture.ITALIC, 15));

		nbCriterions = 1;

		Image image = new Image("/resources/graphics/icon-load.gif");
		loadIcon = new ImageView(image);
		loadIcon.resize(30, 30);

		statusLabel = new Label();
		statusLabel.setVisible(false);
		searchIndicator = new ProgressIndicator(-1);
		searchIndicator.setPrefSize(20, 20);
		searchIndicator.setVisible(false);

		ImageView imageAdd = new ImageView(new Image("/resources/graphics/icon-add.png"));

		addButton = new Button();
		addButton.setGraphic(imageAdd);
		Tooltip.install(addButton, new Tooltip("Add new criterion"));
		addButton.resize(30, 30);
		addButton.setStyle("-fx-background-color: transparent;");

		addButton.setOnAction(e -> {

			ArrayList<Integer> invalidIndexes = containsInvalidCriterion();

			if (invalidIndexes.size() == 0) {

				ChoiceBoxDatabaseCriterion choiceBoxCriterion = new ChoiceBoxDatabaseCriterion(nbCriterions, this);
				choiceBoxesCriterions.add(choiceBoxCriterion);
				hBoxesCriterions.add(new HBoxDefaultDatabaseCriterion(this, choiceBoxCriterion));

				nbCriterions++;

				System.out.println(nbCriterions + " criterions");

				refresh();

			}

			else {
				Utils.alert("Invalid criterion(s)");
			}
		});

		ImageView imageClose = new ImageView(new Image("/resources/graphics/icon-close.png"));
		closeButton = new Button();
		closeButton.setGraphic(imageClose);
		Tooltip.install(closeButton, new Tooltip("Return to the collection"));
		closeButton.resize(30, 30);
		closeButton.setStyle("-fx-background-color: transparent;");

		closeButton.setOnAction(e -> {
			application.switchMode(application.getPanes().getCollectionsPane());
		});

		ImageView imageGenerate = new ImageView(new Image("/resources/graphics/icon-resume.png"));
		findButton = new Button();
		findButton.setGraphic(imageGenerate);
		Tooltip.install(findButton, new Tooltip("Find benzenoids"));
		findButton.setStyle("-fx-background-color: transparent;");
		findButton.resize(30, 30);

		findButton.setOnAction(e -> {
			findBenzenoids();
		});

		choiceBoxesCriterions = new ArrayList<>();
		hBoxesCriterions = new ArrayList<>();

		ChoiceBoxDatabaseCriterion choiceBoxCriterion = new ChoiceBoxDatabaseCriterion(0, this);

		choiceBoxesCriterions.add(choiceBoxCriterion);
		hBoxesCriterions.add(new HBoxDefaultDatabaseCriterion(this, choiceBoxCriterion));

		this.setFitToHeight(true);
		this.setFitToWidth(true);
		this.setPrefWidth(1400);

		gridPane = new GridPane();

		gridPane.setPrefWidth(1400);

		gridPane.setPadding(new Insets(50));
		gridPane.setHgap(5);
		gridPane.setVgap(5);

		this.setPrefWidth(this.getPrefWidth());

		this.setContent(gridPane);

		refresh();
	}

	private void refresh() {

		gridPane.getChildren().clear();

		gridPane.add(titleLabel, 0, 0, 2, 1);

		for (int i = 0; i < nbCriterions; i++) {
			GridPane.setValignment(choiceBoxesCriterions.get(i), VPos.TOP);
			gridPane.add(choiceBoxesCriterions.get(i), 0, i + 1);
			gridPane.add(hBoxesCriterions.get(i), 1, i + 1);
		}

		buttonsBox = new HBox(5.0);
		buttonsBox.setAlignment(Pos.CENTER_LEFT);
		buttonsBox.getChildren().addAll(closeButton, addButton, findButton, searchIndicator, statusLabel);

		gridPane.add(buttonsBox, 0, nbCriterions + 1);
	}

	public ArrayList<BenzenoidCriterion> getCriterions() {
		ArrayList<BenzenoidCriterion> criterions = new ArrayList<>();

		for (HBoxDatabaseCriterion box : hBoxesCriterions)
			criterions.addAll(box.buildCriterions());

		return criterions;
	}

	@SuppressWarnings("rawtypes")
	private void findBenzenoids() {

		ArrayList<BenzenoidCriterion> criterions = getCriterions();
		BenzenoidCollectionsManagerPane managerPane = application.getBenzenoidCollectionsPane();

		managerPane.log("Requesting database", true);
		for (BenzenoidCriterion criterion : criterions)
			managerPane.log(criterion.toString(), false);

		String jsonInputString = buildJsonInputString(criterions);

		findButton.setDisable(true);
		searchIndicator.setVisible(true);
		statusLabel.setText("Connexion à la base de données...");
		statusLabel.setVisible(true);

		application.addTask("Find in database");

		molecules = new ArrayList<>();
		view.collections.BenzenoidCollectionPane selectedTab = managerPane.getSelectedTab();

		Task<Void> searchTask = new Task<Void>() {
			@Override
			protected Void call() throws Exception {
				List<Map> results = Post.post("find_properties/", jsonInputString);
				final int total = results.size();

				if (total == 0) {
					Platform.runLater(() -> Utils.alert("No molecule found"));
					return null;
				}

				Platform.runLater(() -> statusLabel.setText("0 / " + total + " molécules"));

				List<Benzenoid> batch = new ArrayList<>();
				int count = 0;
				int batchNumber = 0;

				for (Map map : results) {
					if (isCancelled()) break;
					count++;
					try {
						PropertiesEntry content = PropertiesEntry.buildQueryContent(map);
						Benzenoid molecule = content.buildMolecule();
						molecule.performCheckDatabase();
						batch.add(molecule);
					} catch (Exception e) {
						e.printStackTrace();
					}

					if (batch.size() == 20 || count == total) {
						if (!batch.isEmpty()) {
							final List<Benzenoid> batchCopy = new ArrayList<>(batch);
							final int finalCount = count;
							final boolean isFirstBatch = (batchNumber == 0);
							batch.clear();
							batchNumber++;

							Platform.runLater(() -> {
								for (Benzenoid m : batchCopy) {
									selectedTab.addBenzenoid(m, DisplayType.BASIC);
									molecules.add(m);
								}
								selectedTab.refresh();
								statusLabel.setText(finalCount + " / " + total + " molécules");
								if (isFirstBatch) {
									application.switchMode(application.getPanes().getCollectionsPane());
								}
							});
						}
					}
				}

				return null;
			}
		};

		searchTask.setOnSucceeded(e -> {
			managerPane.log("-> " + selectedTab.getName(), false);
			findButton.setDisable(false);
			searchIndicator.setVisible(false);
			statusLabel.setVisible(false);
			application.removeTask("Find in database");
		});

		searchTask.setOnFailed(e -> {
			findButton.setDisable(false);
			searchIndicator.setVisible(false);
			statusLabel.setVisible(false);
			application.removeTask("Find in database");
			Utils.alert("Erreur lors de la requête sur la base de données");
		});

		searchTask.setOnCancelled(e -> {
			findButton.setDisable(false);
			searchIndicator.setVisible(false);
			statusLabel.setVisible(false);
			application.removeTask("Find in database");
		});

		Thread thread = new Thread(searchTask);
		thread.setDaemon(true);
		thread.start();
	}

	public void setHBox(int index, HBoxDatabaseCriterion hbox) {
		hBoxesCriterions.set(index, hbox);
		refresh();
	}

	public void removeCriterion(ChoiceBoxDatabaseCriterion choiceBoxCriterion, HBoxDatabaseCriterion hBoxCriterion) {

		choiceBoxesCriterions.remove(choiceBoxCriterion);
		hBoxesCriterions.remove(hBoxCriterion);
		nbCriterions--;

		for (int i = 0; i < nbCriterions; i++)
			choiceBoxesCriterions.get(i).setIndex(i);

		refresh();
	}

	private String buildJsonInputString(ArrayList<BenzenoidCriterion> criterions) {
		String json = new String("{");

		for (BenzenoidCriterion criterion : criterions) {
			String value = criterion.getValue();

			if (! value.equals("")) {
				if (json.length() > 1) {
					json += ", ";
				}
				json += "\n\"" + criterion.getName() + "\" : \"" + criterion.getOperatorString() + " " + value +"\"";
			}
		}
		json += "\n}";

		return json;
	}
}
