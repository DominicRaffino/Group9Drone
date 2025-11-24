package application;



import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.Interpolator;
import javafx.animation.PathTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class DroneController {

    private static DroneController instance;

   
    public static DroneController getInstance() {
        return instance;
    }

  
    public DroneController() {
        instance = this;
    }


	@FXML
	private TreeView<FarmItem> tree;
    @FXML
    private Button addItemButton;
    @FXML
    private Button addContainerButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button editButton;
    @FXML
    private Button scanFarmButton;
    @FXML
    private AnchorPane visualPane;
    @FXML
    private AnchorPane displayPane;   
    @FXML
    private Button forecastButton;
    @FXML
    private ImageView bg;
    @FXML
    private ImageView droneView;
    @FXML
    private Button visitButton;
    @FXML
    private Button securityCheckButton;
    @FXML
    private Button equipmentCheckButton;



    private void refreshVisualization() {
        visualPane.getChildren().clear();
        drawItems(tree.getRoot());

        if (droneView != null) {
            droneView.toFront();  // force it above all other nodes
        }
    }

    private PathTransition buildPerimeterAnimation(Container farm) {
        if (droneView == null) return null;

        // Build a rectangular path around the farm
        Path path = new Path();
        path.getElements().add(new MoveTo(farm.getX(), farm.getY()));
        path.getElements().add(new LineTo(farm.getX() + farm.getLength(), farm.getY()));
        path.getElements().add(new LineTo(farm.getX() + farm.getLength(), farm.getY() + farm.getWidth()));
        path.getElements().add(new LineTo(farm.getX(), farm.getY() + farm.getWidth()));
        path.getElements().add(new ClosePath());

        PathTransition transition = new PathTransition();
        transition.setNode(droneView);
        transition.setPath(path);
        transition.setDuration(javafx.util.Duration.seconds(8)); // adjust speed
        transition.setInterpolator(Interpolator.LINEAR);

        return transition;
    }

    private void collectEquipment(TreeItem<FarmItem> node, List<Item> list) {
        FarmItem farmItem = node.getValue();

        // Only act if it's actually an Item (not a Container)
        if (farmItem instanceof Item) {
            Item item = (Item) farmItem;
            if ("Equipment".equalsIgnoreCase(item.getType())) {
                list.add(item);
            }
        }

        // Recurse into children
        for (TreeItem<FarmItem> child : node.getChildren()) {
            collectEquipment(child, list);
        }
    }




    
    private void animateDroneTo(FarmItem target) {
        if (droneView == null) return;

        // Current absolute position
        double currentX = droneView.getX();
        double currentY = droneView.getY();

        // Target absolute position
        double targetX = target.getX();
        double targetY = target.getY();

        // Compute the delta
        double dx = targetX - currentX;
        double dy = targetY - currentY;

        TranslateTransition transition = new TranslateTransition(javafx.util.Duration.seconds(2), droneView);
        transition.setByX(dx);
        transition.setByY(dy);
        transition.setInterpolator(Interpolator.EASE_BOTH);
        transition.play();

        // Update the base position after the animation so future moves are correct
        transition.setOnFinished(e -> {
            droneView.setX(targetX);
            droneView.setY(targetY);
            droneView.setTranslateX(0);
            droneView.setTranslateY(0);
        });
    }




    private void drawItems(TreeItem<FarmItem> node) {
        FarmItem item = node.getValue();

        if (item instanceof Container) {
            Rectangle rect = new Rectangle(item.getX(), item.getY(), item.getLength(), item.getWidth());
            rect.setFill(Color.WHITE);
            rect.setStroke(Color.BLACK);
            visualPane.getChildren().add(rect);

          
            if (!"Root".equals(item.getName())) {
                Label label = new Label(item.getName());
                label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                label.setTextFill(Color.BLACK);
                label.setLayoutX(item.getX() + 5);
                label.setLayoutY(item.getY() + 5);
                visualPane.getChildren().add(label);
            }

        } else {
        	if ("Drone".equals(item.getName())) {
        	    Image droneImage = new Image(getClass().getResource("/application/drone.png").toExternalForm());
        	    droneView = new ImageView(droneImage);  // assign to the field!
        	    droneView.setX(item.getX());
        	    droneView.setY(item.getY());
        	    droneView.setFitWidth(item.getLength());
        	    droneView.setFitHeight(item.getWidth());
        	    visualPane.getChildren().add(droneView);
        	    droneView.toFront();

               
            } else {
                Rectangle rect = new Rectangle(item.getX(), item.getY(), item.getLength(), item.getWidth());
                rect.setFill(Color.LIGHTBLUE);
                rect.setStroke(Color.BLACK);
                visualPane.getChildren().add(rect);

                Label label = new Label(item.getName());
                label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                label.setTextFill(Color.BLACK);
                label.setLayoutX(item.getX() + 5);
                label.setLayoutY(item.getY() + 5);
                visualPane.getChildren().add(label);
            }
        }

        for (TreeItem<FarmItem> child : node.getChildren()) {
            drawItems(child); 
        }
    }


    private void buildAudit(TreeItem<FarmItem> node, StringBuilder report, int indent) {
        FarmItem item = node.getValue();
        String prefix = " ".repeat(indent * 2);

        if (item instanceof Container) {
            report.append(prefix)
                  .append("Container: ").append(item.getName())
                  .append(" | Price: ").append(item.getPrice())
                  .append(" | X: ").append(item.getX())
                  .append(" | Y: ").append(item.getY())
                  .append(" | Length: ").append(item.getLength())
                  .append(" | Width: ").append(item.getWidth())
                  .append(" | Height: ").append(item.getHeighty())
                  .append("\n");
        } else {
            report.append(prefix)
                  .append("Item: ").append(item.getName())
                  .append(" | Price: ").append(item.getPrice())
                  .append(" | X: ").append(item.getX())
                  .append(" | Y: ").append(item.getY())
                  .append(" | Length: ").append(item.getLength())
                  .append(" | Width: ").append(item.getWidth())
                  .append(" | Height: ").append(item.getHeighty())
                  .append("\n");
        }

        for (TreeItem<FarmItem> child : node.getChildren()) {
            buildAudit(child, report, indent + 1);
        }
    }


    
    
	@FXML
	public void initialize() {

	    Container rootContainer = new Container("Root", 0, 0, 0, 600, 800, 0);
	    TreeItem<FarmItem> root = new TreeItem<>(rootContainer);
	    tree.setRoot(root);
	    root.setExpanded(true);
	    Image background = new Image(getClass().getResource("/application/DBBG.jpg").toExternalForm());
	    bg.setImage(background);


	    refreshVisualization();

	    addItemButton.setOnAction(e -> {
	        TreeItem<FarmItem> selected = tree.getSelectionModel().getSelectedItem();
	        if (selected == null || !(selected.getValue() instanceof Container)) return;

	        Dialog<ButtonType> dialog = new Dialog<>();
	        dialog.setTitle("Add Item");

	        GridPane grid = new GridPane();
	        grid.setHgap(10);
	        grid.setVgap(10);

	        TextField nameField = new TextField();
	        TextField priceField = new TextField();
	        TextField xField = new TextField();
	        TextField yField = new TextField();
	        TextField lengthField = new TextField();
	        TextField widthField = new TextField();
	        TextField heightField = new TextField();

	        ComboBox<String> typeBox = new ComboBox<>();
	        typeBox.getItems().addAll("Animal", "Equipment", "Crop", "Product", "Other");
	        typeBox.getSelectionModel().selectFirst();

	        grid.addRow(0, new Label("Name:"), nameField);
	        grid.addRow(1, new Label("Price:"), priceField);
	        grid.addRow(2, new Label("X:"), xField);
	        grid.addRow(3, new Label("Y:"), yField);
	        grid.addRow(4, new Label("Length:"), lengthField);
	        grid.addRow(5, new Label("Width:"), widthField);
	        grid.addRow(6, new Label("Height:"), heightField);
	        grid.addRow(7, new Label("Type:"), typeBox);

	        dialog.getDialogPane().setContent(grid);
	        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

	        dialog.showAndWait().ifPresent(response -> {
	            if (response == ButtonType.OK) {
	                try {
	                    String name = nameField.getText().trim();
	                    double price = Double.parseDouble(priceField.getText().trim());
	                    double x = Double.parseDouble(xField.getText().trim());
	                    double y = Double.parseDouble(yField.getText().trim());
	                    double length = Double.parseDouble(lengthField.getText().trim());
	                    double width = Double.parseDouble(widthField.getText().trim());
	                    double height = Double.parseDouble(heightField.getText().trim());
	                    String type = typeBox.getValue();

	                    Container parentContainer = (Container) selected.getValue();

	                    boolean insideHorizontally = x >= parentContainer.getX() &&
	                                                 (x + length) <= (parentContainer.getX() + parentContainer.getLength());
	                    boolean insideVertically = y >= parentContainer.getY() &&
	                                               (y + width) <= (parentContainer.getY() + parentContainer.getWidth());

	                    if (!insideHorizontally || !insideVertically) {
	                        new Alert(Alert.AlertType.ERROR, "Item must fit inside the container boundaries.").showAndWait();
	                        return;
	                    }

	                    for (TreeItem<FarmItem> sibling : selected.getChildren()) {
	                        FarmItem other = sibling.getValue();
	                        double ox = other.getX();
	                        double oy = other.getY();
	                        double olength = other.getLength();
	                        double owidth = other.getWidth();

	                        boolean overlapHorizontally = x < ox + olength && x + length > ox;
	                        boolean overlapVertically = y < oy + owidth && y + width > oy;

	                        if (overlapHorizontally && overlapVertically) {
	                            new Alert(Alert.AlertType.ERROR, "Item overlaps with another object.").showAndWait();
	                            return;
	                        }
	                    }


	                    Item newItem = new Item(name, price, x, y, length, width, height, type);
	                    TreeItem<FarmItem> itemNode = new TreeItem<>(newItem);
	                    selected.getChildren().add(itemNode);


	   

	                    refreshVisualization();
	                } catch (NumberFormatException ex) {
	                    new Alert(Alert.AlertType.ERROR, "Please enter valid numbers.").showAndWait();
	                }
	            }
	        });
	    });







		addContainerButton.setOnAction(e -> {
		    TreeItem<FarmItem> selected = tree.getSelectionModel().getSelectedItem();
		    if (selected == null || !(selected.getValue() instanceof Container)) return;

		    Dialog<ButtonType> dialog = new Dialog<>();
		    dialog.setTitle("Add Container");

		    GridPane grid = new GridPane();
		    grid.setHgap(10);
		    grid.setVgap(10);

		    TextField nameField = new TextField();
		    TextField priceField = new TextField();
		    TextField xField = new TextField();
		    TextField yField = new TextField();
		    TextField lengthField = new TextField();
		    TextField widthField = new TextField();
		    TextField heightField = new TextField();

		    grid.addRow(0, new Label("Name:"), nameField);
		    grid.addRow(1, new Label("Price:"), priceField);
		    grid.addRow(2, new Label("X:"), xField);
		    grid.addRow(3, new Label("Y:"), yField);
		    grid.addRow(4, new Label("Length:"), lengthField);
		    grid.addRow(5, new Label("Width:"), widthField);
		    grid.addRow(6, new Label("Height:"), heightField);

		    dialog.getDialogPane().setContent(grid);
		    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

		    dialog.showAndWait().ifPresent(response -> {
		        if (response == ButtonType.OK) {
		            try {
		                String name = nameField.getText().trim();
		                double price = Double.parseDouble(priceField.getText().trim());
		                double x = Double.parseDouble(xField.getText().trim());
		                double y = Double.parseDouble(yField.getText().trim());
		                double length = Double.parseDouble(lengthField.getText().trim());
		                double width = Double.parseDouble(widthField.getText().trim());
		                double height = Double.parseDouble(heightField.getText().trim());

		                Container parentContainer = (Container) selected.getValue();

		                boolean insideHorizontally = x >= parentContainer.getX() &&
		                                             (x + length) <= (parentContainer.getX() + parentContainer.getLength());
		                boolean insideVertically = y >= parentContainer.getY() &&
		                                           (y + width) <= (parentContainer.getY() + parentContainer.getWidth());

		                if (!insideHorizontally || !insideVertically) {
		                    new Alert(Alert.AlertType.ERROR, "Container must fit inside the parent container boundaries.").showAndWait();
		                    return;
		                }

		                for (TreeItem<FarmItem> sibling : selected.getChildren()) {
		                    FarmItem other = sibling.getValue();
		                    double ox = other.getX();
		                    double oy = other.getY();
		                    double olength = other.getLength();
		                    double owidth = other.getWidth();

		                    boolean overlapHorizontally = x < ox + olength && x + length > ox;
		                    boolean overlapVertically = y < oy + owidth && y + width > oy;

		                    if (overlapHorizontally && overlapVertically) {
		                        new Alert(Alert.AlertType.ERROR, "Container overlaps with another object.").showAndWait();
		                        return;
		                    }
		                }

		                Container newContainer = new Container(name, price, x, y, length, width, height);
		                TreeItem<FarmItem> containerNode = new TreeItem<>(newContainer);
		                selected.getChildren().add(containerNode);

		                refreshVisualization();
		            } catch (NumberFormatException ex) {
		                new Alert(Alert.AlertType.ERROR, "Please enter valid numbers.").showAndWait();
		            }
		        }
		    });
		});






		editButton.setOnAction(e -> {
		    TreeItem<FarmItem> selected = tree.getSelectionModel().getSelectedItem();
		    if (selected == null) return;

		    FarmItem item = selected.getValue();

		    Dialog<ButtonType> dialog = new Dialog<>();
		    dialog.setTitle("Edit Farm Item");

		    GridPane grid = new GridPane();
		    grid.setHgap(10);
		    grid.setVgap(10);

		    TextField nameField = new TextField(item.getName());
		    TextField priceField = new TextField(Double.toString(item.getPrice()));
		    TextField xField = new TextField(Double.toString(item.getX()));
		    TextField yField = new TextField(Double.toString(item.getY()));
		    TextField lengthField = new TextField(Double.toString(item.getLength()));
		    TextField widthField = new TextField(Double.toString(item.getWidth()));
		    TextField heightField = new TextField(Double.toString(item.getHeighty()));

		    grid.addRow(0, new Label("Name:"), nameField);
		    grid.addRow(1, new Label("Price:"), priceField);
		    grid.addRow(2, new Label("X:"), xField);
		    grid.addRow(3, new Label("Y:"), yField);
		    grid.addRow(4, new Label("Length:"), lengthField);
		    grid.addRow(5, new Label("Width:"), widthField);
		    grid.addRow(6, new Label("Height:"), heightField);

		    dialog.getDialogPane().setContent(grid);
		    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

		    dialog.showAndWait().ifPresent(response -> {
		        if (response == ButtonType.OK) {
		            try {
		                String newName = nameField.getText().trim();
		                double newPrice = Double.parseDouble(priceField.getText().trim());
		                double newX = Double.parseDouble(xField.getText().trim());
		                double newY = Double.parseDouble(yField.getText().trim());
		                double newLength = Double.parseDouble(lengthField.getText().trim());
		                double newWidth = Double.parseDouble(widthField.getText().trim());
		                double newHeight = Double.parseDouble(heightField.getText().trim());

		                TreeItem<FarmItem> parentNode = selected.getParent();
		                if (parentNode != null && parentNode.getValue() instanceof Container) {
		                    Container parentContainer = (Container) parentNode.getValue();

		                    boolean insideHorizontally = newX >= parentContainer.getX() &&
		                                                 (newX + newLength) <= (parentContainer.getX() + parentContainer.getLength());
		                    boolean insideVertically = newY >= parentContainer.getY() &&
		                                               (newY + newWidth) <= (parentContainer.getY() + parentContainer.getWidth());

		                    if (!insideHorizontally || !insideVertically) {
		                        new Alert(Alert.AlertType.ERROR, "Item must fit inside the container boundaries.").showAndWait();
		                        return;
		                    }

		                    for (TreeItem<FarmItem> sibling : parentNode.getChildren()) {
		                        if (sibling == selected) continue;
		                        FarmItem other = sibling.getValue();
		                        double ox = other.getX();
		                        double oy = other.getY();
		                        double olength = other.getLength();
		                        double owidth = other.getWidth();

		                        boolean overlapHorizontally = newX < ox + olength && newX + newLength > ox;
		                        boolean overlapVertically = newY < oy + owidth && newY + newWidth > oy;

		                        if (overlapHorizontally && overlapVertically) {
		                            new Alert(Alert.AlertType.ERROR, "Item overlaps with another object.").showAndWait();
		                            return;
		                        }
		                    }
		                }

		                item.setName(newName);
		                item.setPrice(newPrice);
		                item.setX(newX);
		                item.setY(newY);
		                item.setLength(newLength);
		                item.setWidth(newWidth);
		                item.setHeight(newHeight);

		                selected.setValue(item);
		                tree.refresh();
		                refreshVisualization();
		            } catch (NumberFormatException ex) {
		                new Alert(Alert.AlertType.ERROR, "Please enter valid numbers.").showAndWait();
		            }
		        }
		    });
		});


		deleteButton.setOnAction(e -> {
		    TreeItem<FarmItem> selected = tree.getSelectionModel().getSelectedItem();
		    if (selected == null || selected.getParent() == null) return;

		    selected.getParent().getChildren().remove(selected);
		    refreshVisualization();
		});


		scanFarmButton.setOnAction(e -> {
		    TreeItem<FarmItem> rootItem = tree.getRoot();
		    if (rootItem == null || !(rootItem.getValue() instanceof Container)) return;

		    Container farm = (Container) rootItem.getValue();

		    // Build a rectangular path around the farm
		    Path path = new Path();
		    path.getElements().add(new MoveTo(farm.getX(), farm.getY()));
		    path.getElements().add(new LineTo(farm.getX() + farm.getLength(), farm.getY()));
		    path.getElements().add(new LineTo(farm.getX() + farm.getLength(), farm.getY() + farm.getWidth()));
		    path.getElements().add(new LineTo(farm.getX(), farm.getY() + farm.getWidth()));
		    path.getElements().add(new ClosePath());

		    PathTransition perimeterScan = new PathTransition();
		    perimeterScan.setNode(droneView);
		    perimeterScan.setPath(path);
		    perimeterScan.setDuration(javafx.util.Duration.seconds(8)); // adjust speed
		    perimeterScan.setInterpolator(Interpolator.LINEAR);

		    perimeterScan.setOnFinished(ev -> {
		        // Defer dialog showing until after animation cycle
		        Platform.runLater(() -> {
		            StringBuilder report = new StringBuilder();
		            buildAudit(rootItem, report, 0);

		            Alert alert = new Alert(Alert.AlertType.INFORMATION);
		            alert.setHeaderText("Farm Scan Report");
		            alert.setContentText(report.toString());
		            alert.showAndWait();  // safe now
		        });
		    });

		    droneView.toFront(); // keep drone visible
		    perimeterScan.play();
		});

		securityCheckButton.setOnAction(e -> {
		    TreeItem<FarmItem> rootItem = tree.getRoot();
		    if (rootItem == null || !(rootItem.getValue() instanceof Container)) return;

		    Container farm = (Container) rootItem.getValue();

		    // Build a scanning path that sweeps across the farm (zig-zag style)
		    Path path = new Path();
		    double step = 100; // spacing between scan lines
		    path.getElements().add(new MoveTo(farm.getX(), farm.getY()));

		    boolean leftToRight = true;
		    for (double y = farm.getY(); y <= farm.getY() + farm.getWidth(); y += step) {
		        if (leftToRight) {
		            path.getElements().add(new LineTo(farm.getX() + farm.getLength(), y));
		        } else {
		            path.getElements().add(new LineTo(farm.getX(), y));
		        }
		        leftToRight = !leftToRight;
		    }

		    PathTransition scan = new PathTransition();
		    scan.setNode(droneView);
		    scan.setPath(path);
		    scan.setDuration(javafx.util.Duration.seconds(12)); // adjust speed
		    scan.setInterpolator(Interpolator.LINEAR);

		    scan.setOnFinished(ev -> {
		        Platform.runLater(() -> {
		            Alert alert = new Alert(Alert.AlertType.INFORMATION);
		            alert.setHeaderText("Security Check Complete");
		            alert.setContentText("Security check done, no intruders found.");
		            alert.showAndWait();
		        });
		    });

		    droneView.toFront(); // keep drone visible
		    scan.play();
		});



		forecastButton.setOnAction(e -> {
		    Dialog<ButtonType> dialog = new Dialog<>();
		    dialog.setTitle("Weekly Weather Forecast");

		    VBox contentBox = new VBox(10);
		    Label loading = new Label("Loading forecast...");
		    contentBox.getChildren().add(loading);
		    dialog.getDialogPane().setContent(contentBox);

		    Task<List<String>> task = new Task<>() {
		        @Override
		        protected List<String> call() throws Exception {
		            Thread.sleep(2000);
		            return List.of(
		                "Mon: Sunny, High 72°F / Low 55°F",
		                "Tue: Cloudy, High 68°F / Low 50°F",
		                "Wed: Rain, High 62°F / Low 48°F",
		                "Thu: Thunderstorms, High 65°F / Low 52°F",
		                "Fri: Clear, High 70°F / Low 53°F",
		                "Sat: Sunny, High 74°F / Low 56°F",
		                "Sun: Partly Cloudy, High 69°F / Low 54°F"
		            );
		        }
		    };

		    task.setOnSucceeded(ev -> {
		        contentBox.getChildren().clear();
		        for (String day : task.getValue()) {
		            Label label = new Label(day);
		            label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
		            contentBox.getChildren().add(label);
		        }
		    });

		    new Thread(task).start();

		    dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
		    dialog.getDialogPane().setPrefSize(300, 250); 
		    dialog.showAndWait();
		});

		visitButton.setOnAction(e -> {
		    TreeItem<FarmItem> selected = tree.getSelectionModel().getSelectedItem();
		    if (selected != null) {
		        animateDroneTo(selected.getValue());
		    }
		});

		equipmentCheckButton.setOnAction(e -> {
		    TreeItem<FarmItem> rootItem = tree.getRoot();
		    if (rootItem == null) return;

		    List<Item> equipmentItems = new ArrayList<>();
		    collectEquipment(rootItem, equipmentItems);

		    if (equipmentItems.isEmpty()) {
		        Alert alert = new Alert(Alert.AlertType.INFORMATION);
		        alert.setHeaderText("Equipment Check");
		        alert.setContentText("No equipment found on the farm.");
		        alert.showAndWait();
		        return;
		    }

		    SequentialTransition sequence = new SequentialTransition();
		    for (Item eq : equipmentItems) {
		        TranslateTransition transition = new TranslateTransition(javafx.util.Duration.seconds(2), droneView);
		        double dx = eq.getX() - droneView.getX();
		        double dy = eq.getY() - droneView.getY();
		        transition.setByX(dx);
		        transition.setByY(dy);
		        transition.setInterpolator(Interpolator.EASE_BOTH);

		        transition.setOnFinished(ev -> {
		            droneView.setX(eq.getX());
		            droneView.setY(eq.getY());
		            droneView.setTranslateX(0);
		            droneView.setTranslateY(0);
		        });

		        sequence.getChildren().add(transition);
		    }

		    sequence.setOnFinished(ev -> {
		        Platform.runLater(() -> {
		            StringBuilder report = new StringBuilder("=== Equipment Report ===\n");
		            for (Item eq : equipmentItems) {
		                report.append("Name: ").append(eq.getName())
		                      .append(" | Price: ").append(eq.getPrice())
		                      .append(" | Status: operational\n");
		            }

		            Alert alert = new Alert(Alert.AlertType.INFORMATION);
		            alert.setHeaderText("Equipment Check Complete");
		            alert.setContentText(report.toString());
		            alert.showAndWait();
		        });
		    });

		    droneView.toFront();
		    sequence.play();
		});


		
		root.setExpanded(true);
	

}
}
