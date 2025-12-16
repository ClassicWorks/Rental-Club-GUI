package com.aspman.rentalclub.ui.controller;

import com.aspman.rentalclub.model.*;
import com.aspman.rentalclub.repository.Inventory;
import com.aspman.rentalclub.util.JsonFileHandler;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class InventoryView {

    private Tab tab;
    private JsonFileHandler jsonFileHandler;
    private Inventory inventory;

    private TableView<Item> itemTable;
    private ObservableList<Item> itemData;
    private TextField searchField;

    public InventoryView(JsonFileHandler jsonFileHandler) {
        this.jsonFileHandler = jsonFileHandler;
        this.inventory = Inventory.getInstance();

        tab = new Tab("Inventory");
        tab.setClosable(false);

        BorderPane content = createContent();
        tab.setContent(content);

        refreshTable();
    }

    private BorderPane createContent() {
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(10));

        VBox topSection = new VBox(10);
        topSection.getChildren().addAll(createSearchBar(), createButtonBar());
        borderPane.setTop(topSection);

        borderPane.setCenter(createTableView());

        return borderPane;
    }

    private HBox createSearchBar() {
        HBox searchBar = new HBox(10);
        searchBar.setPadding(new Insets(5));

        Label searchLabel = new Label("Search: ");
        searchField = new TextField();
        searchField.setPromptText("Search by name or a computer part...");
        searchField.setPrefWidth(350);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterTable(newValue);
        });

        searchBar.getChildren().addAll(searchLabel, searchField);
        return searchBar;
    }

    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setPadding(new Insets(5));

        Button addDesktopButton = new Button("Add Desktop");
        Button addLaptopButton = new Button("Add Laptop");
        Button deleteButton = new Button("Delete Item");
        Button viewSpecsButton = new Button("View Specs");

        addDesktopButton.setOnAction(e -> addDesktop());
        addLaptopButton.setOnAction(e -> addLaptop());
        deleteButton.setOnAction(e -> deleteItem());
        viewSpecsButton.setOnAction(e -> viewSpecs());

        buttonBar.getChildren().addAll(addDesktopButton, addLaptopButton, deleteButton, viewSpecsButton);
        return buttonBar;
    }

    private TableView<Item> createTableView() {
        itemTable = new TableView<>();
        itemData = FXCollections.observableArrayList();

        TableColumn<Item, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(80);

        TableColumn<Item, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            String type = item instanceof Desktop ? "Desktop" : "Laptop";
            return new SimpleStringProperty(type);
        });
        typeColumn.setPrefWidth(100);

        TableColumn<Item, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(200);

        TableColumn<Item, String> priceColumn = new TableColumn<>("Price/Day");
        priceColumn.setCellValueFactory(cellData -> {
            double price = cellData.getValue().getPricePerDay();
            return new SimpleStringProperty(String.format("%.0f SEK", price));
        });
        priceColumn.setPrefWidth(100);

        TableColumn<Item, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setPrefWidth(100);

        itemTable.getColumns().addAll(idColumn, typeColumn, nameColumn, priceColumn, statusColumn);
        itemTable.setItems(itemData);

        return itemTable;
    }

    private void refreshTable() {
        itemData.clear();
        itemData.addAll(inventory.getAllItems());
    }

    private void filterTable(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            refreshTable();
        } else {
            itemData.clear();
            itemData.addAll(inventory.searchItems(searchText));
        }
    }

    private void addDesktop() {
        Dialog<Desktop> dialog = new Dialog<>();
        dialog.setTitle("Add Desktop");
        dialog.setHeaderText("Enter desktop information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Model name");

        TextField priceField = new TextField();
        priceField.setPromptText("Price per day");

        TextField cpuField = new TextField();
        cpuField.setPromptText("CPU (e.g. Intel i9");

        TextField ramField = new TextField();
        ramField.setPromptText("RAM in GB (e.g. 8, 16, 32");

        TextField storageField = new TextField();
        storageField.setPromptText("Storage in GB (e.g. 256, 512");

        TextField gpuField = new TextField();
        gpuField.setPromptText("GPU (e.g. RTX 4090, RADEON RX 9000");

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Name: "), nameField,
                new Label("Price per day (SEK): "), priceField,
                new Label("CPU: "), cpuField,
                new Label("RAM (GB): "), ramField,
                new Label("Storage (GB): "), storageField,
                new Label("GPU: "), gpuField
        );
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText().trim());
                    String cpu = cpuField.getText().trim();
                    int ram = Integer.parseInt(ramField.getText().trim());
                    int storage = Integer.parseInt(storageField.getText().trim());
                    String gpu = gpuField.getText().trim();

                    if (name.isEmpty() || cpu.isEmpty() || gpu.isEmpty()) {
                        showError("All fields must be filled!");
                        return null;
                    }

                    Desktop desktop = new Desktop(name, price, cpu, ram, storage, gpu);
                    inventory.addItem(desktop);
                    jsonFileHandler.saveItems();

                    showSuccess("Desktop added successfully! ID: " + desktop.getId());
                    return desktop;
                }catch (NumberFormatException e) {
                    showError("Price, RAM and Storage must be valid numbers!");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(desktop -> refreshTable());
    }

    private void addLaptop() {
        Dialog<Laptop> dialog = new Dialog<>();
        dialog.setTitle("Add Laptop");
        dialog.setHeaderText("Enter laptop information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Model name");

        TextField priceField = new TextField();
        priceField.setPromptText("Price per day");

        TextField cpuField = new TextField();
        cpuField.setPromptText("CPU (e.g. Intel i7)");

        TextField ramField = new TextField();
        ramField.setPromptText("RAM in GB (e.g. 8, 16)");

        TextField storageField = new TextField();
        storageField.setPromptText("Storage in GB (e.g. 256, 512)");

        TextField batteryField = new TextField();
        batteryField.setPromptText("Battery life in hours (e.g. 6, 8, 10)");

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Name: "), nameField,
                new Label("Price per day (SEK): "), priceField,
                new Label("CPU: "), cpuField,
                new Label("RAM (GB): "), ramField,
                new Label("Storage (GB): "), storageField,
                new Label("Battery life (hours): "), batteryField
        );
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText().trim());
                    String cpu = cpuField.getText().trim();
                    int ram = Integer.parseInt(ramField.getText().trim());
                    int storage = Integer.parseInt(storageField.getText().trim());
                    int battery = Integer.parseInt(batteryField.getText().trim());

                    if (name.isEmpty() || cpu.isEmpty()) {
                        showError("ALl fields must be filled!");
                        return null;
                    }

                    Laptop laptop = new Laptop(name, price, cpu, ram, storage, battery);
                    inventory.addItem(laptop);
                    jsonFileHandler.saveItems();

                    showSuccess("Laptop added successfully! ID: " + laptop.getId());
                    return laptop;
                } catch (NumberFormatException e) {
                    showError("Price, RAM, Storage and Battery must be valid numbers!");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(laptop -> refreshTable());
    }

    private void deleteItem() {
        Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Please select an item to delete!");
            return;
        }

        if (selectedItem.getStatus() == ItemStatus.RENTED) {
            showError("Cannot delete a rented item! Complete the rental first.");
            return;
        }

        boolean confirmed = showConfirmation(
                "Are you sure you want to delete: " + selectedItem.getName() + " (" + selectedItem.getId() + ")?"
        );

        if (!confirmed) {
            return;
        }

        inventory.removeItem(selectedItem.getId());
        jsonFileHandler.saveItems();
        showSuccess("Item deleted successfully!");
        refreshTable();
    }

    private void viewSpecs() {
        Item selectedItem = itemTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Please select an item to view specs!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Item Specifications");
        alert.setHeaderText(selectedItem.getName() + " (" + selectedItem.getId() + ")");
        alert.setContentText(selectedItem.getSpecifications());
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmation(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText(null);
        alert.setContentText(message);

        return alert.showAndWait().filter(response -> response == ButtonType.OK).isPresent();
    }

    public Tab getTab() {
        return tab;
    }
}
