package com.aspman.rentalclub.ui.controller;

import com.aspman.rentalclub.model.*;
import com.aspman.rentalclub.service.MembershipService;
import com.aspman.rentalclub.service.RentalService;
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


import java.time.LocalDate;

public class RentalsView {

    private Tab tab;
    private RentalService rentalService;
    private MembershipService membershipService;
    private JsonFileHandler jsonFileHandler;

    private TableView<Rental> activeRentalsTable;
    private ObservableList<Rental> activeRentalsData;

    private TableView<Item> availableItemsTable;
    private ObservableList<Item> availableItemsData;

    public RentalsView(RentalService rentalService, MembershipService membershipService, JsonFileHandler jsonFileHandler) {
        this.rentalService = rentalService;
        this.membershipService = membershipService;
        this.jsonFileHandler = jsonFileHandler;

        tab = new Tab("Rentals");
        tab.setClosable(false);

        BorderPane content = createContent();
        tab.setContent(content);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                refreshTable();
            }
        });

        refreshTable();
    }

    private BorderPane createContent() {
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(10));

        borderPane.setTop(createButtonBar());

        VBox tablesBox = new VBox(20);
        tablesBox.getChildren().addAll(
                createActiveRentalsSection(),
                createAvailableItemsSection()
        );

        ScrollPane scrollPane = new ScrollPane(tablesBox);
        scrollPane.setFitToWidth(true);
        borderPane.setCenter(scrollPane);

        return borderPane;
    }

    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setPadding(new Insets(5));

        Button createRentalButton = new Button("Create Rental");
        Button completeRentalButton = new Button("Complete Rental");

        createRentalButton.setOnAction(e -> createRental());
        completeRentalButton.setOnAction(e -> completeRental());

        buttonBar.getChildren().addAll(
                createRentalButton,
                completeRentalButton
        );
        return buttonBar;
    }

    private VBox createActiveRentalsSection() {
        VBox section = new VBox(10);

        Label title = new Label("=== ACTIVE RENTALS ===");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        activeRentalsTable = new TableView<>();
        activeRentalsData = FXCollections.observableArrayList();

        TableColumn<Rental, String> idColumn = new TableColumn<>("Rental ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(80);

        TableColumn<Rental, String> memberColumn = new TableColumn<>("Member");
        memberColumn.setCellValueFactory(cellData -> {
            Member member = cellData.getValue().getMember();
            return new SimpleStringProperty(member != null ? member.getName() : "N/A");
        });
        memberColumn.setPrefWidth(150);

        TableColumn<Rental, String> itemColumn = new TableColumn<>("Item");
        itemColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue().getItem();
            return new SimpleStringProperty(item != null ? item.getName() : "N/A");
        });
        itemColumn.setPrefWidth(150);

        TableColumn<Rental, String> startColumn = new TableColumn<>("Start Date");
        startColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStartDate().toString())
        );
        startColumn.setPrefWidth(100);

        TableColumn<Rental, String> endColumn = new TableColumn<>("End Date");
        endColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEndDate().toString())
        );
        endColumn.setPrefWidth(100);

        TableColumn<Rental, String> costColumn = new TableColumn<>("Total Cost");
        costColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%.0f SEK", cellData.getValue().getTotalCost()))
        );
        costColumn.setPrefWidth(100);

        activeRentalsTable.getColumns().addAll(idColumn, memberColumn, itemColumn, startColumn, endColumn, costColumn);
        activeRentalsTable.setItems(activeRentalsData);
        activeRentalsTable.setPrefHeight(250);

        section.getChildren().addAll(title, activeRentalsTable);
        return section;
    }

    private VBox createAvailableItemsSection() {
        VBox section = new VBox(10);

        Label title = new Label("=== AVAILABLE ITEMS ===");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        availableItemsTable = new TableView<>();
        availableItemsData = FXCollections.observableArrayList();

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
        priceColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%.0f SEK", cellData.getValue().getPricePerDay()))
        );
        priceColumn.setPrefWidth(100);

        availableItemsTable.getColumns().addAll(idColumn, typeColumn, nameColumn, priceColumn);
        availableItemsTable.setItems(availableItemsData);
        availableItemsTable.setPrefHeight(250);

        section.getChildren().addAll(title, availableItemsTable);
        return section;
    }

    private void refreshTable() {
        activeRentalsData.clear();
        activeRentalsData.addAll(rentalService.getActiveRentals());

        availableItemsData.clear();
        availableItemsData.addAll(com.aspman.rentalclub.repository.Inventory.getInstance().getAvailableItems());
    }

    private void createRental() {
        if (membershipService.getAllMembers().isEmpty()) {
            showError("No members available! Add a member first.");
            return;
        }

        if (availableItemsData.isEmpty()) {
            showError("No available items! All items are rented!");
            return;
        }

        Dialog<Rental> dialog = new Dialog<>();
        dialog.setTitle("Create Rental");
        dialog.setHeaderText("Enter rental information");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        ComboBox<Member> memberComboBox = new ComboBox<>();
        memberComboBox.getItems().addAll(membershipService.getAllMembers());
        memberComboBox.setPromptText("Select member");
        memberComboBox.setCellFactory(lv -> new ListCell<Member>() {
            @Override
            protected void updateItem(Member member, boolean empty) {
                super.updateItem(member, empty);
                setText(empty || member == null ? null : member.getName() + " (" +member.getId() + ")");
            }
        });
        memberComboBox.setButtonCell(new ListCell<Member>(){
            @Override
            protected void updateItem(Member member, boolean empty) {
                super.updateItem(member, empty);
                setText(empty || member == null ? null : member.getName() + " (" + member.getId() + ")");
            }
        });

        ComboBox<Item> itemComboBox = new ComboBox<>();
        itemComboBox.getItems().addAll(availableItemsData);
        itemComboBox.setPromptText("Select item");
        itemComboBox.setCellFactory(lv -> new ListCell<Item>(){
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getId() + ") - " + item.getPricePerDay() + "SEK/Day");
            }
        });
        itemComboBox.setButtonCell(new ListCell<Item>(){
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getId() + ")");
            }
        });

        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        DatePicker endDatePicker = new DatePicker(LocalDate.now().plusDays(7));

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Member: "), memberComboBox,
                new Label("Item: "), itemComboBox,
                new Label("Start Date: "), startDatePicker,
                new Label("End Date: "), endDatePicker
        );
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                Member selectedMember = memberComboBox.getValue();
                Item selectedItem = itemComboBox.getValue();
                LocalDate startDate = startDatePicker.getValue();
                LocalDate endDate = endDatePicker.getValue();

                if (selectedMember == null || selectedItem == null || startDate == null || endDate == null) {
                    showError("All fields must be filled");
                    return null;
                }

                try {
                    Rental rental = rentalService.createRental(
                            selectedMember.getId(),
                            selectedItem.getId(),
                            startDate,
                            endDate
                    );

                    showSuccess("Rental created successfully!\n" +
                            "Rental ID: " + rental.getId() + "\n" +
                            "Total cost: " + String.format("%.0f SEK", rental.getTotalCost()));
                    return rental;
                }catch (Exception e) {
                    showError("Error creating rental: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });
        dialog.showAndWait().ifPresent(rental -> refreshTable());
    }

    private void completeRental() {
        Rental selectedRental = activeRentalsTable.getSelectionModel().getSelectedItem();
        if (selectedRental == null) {
            showError("Please select a rental to complete!");
            return;
        }

        boolean confirmed = showConfirmation(
                "Complete rental " + selectedRental.getId() + "?\n" +
                "Member: " + selectedRental.getMember().getName() + "\n" +
                "Item: " + selectedRental.getItem().getName()
        );

        if (!confirmed) {
            return;
        }

        try {
            rentalService.completeRental(selectedRental.getId());
            showSuccess("Rental completed successfully!\n" +
                    "Item " + selectedRental.getItem().getName() + " is now available.");
            refreshTable();
        }catch (Exception e) {
            showError("Error completing rental: " + e.getMessage());
        }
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
