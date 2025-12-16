package com.aspman.rentalclub.ui.controller;

import com.aspman.rentalclub.model.*;
import com.aspman.rentalclub.service.MembershipService;
import com.aspman.rentalclub.util.JsonFileHandler;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

public class MembersView {

    private Tab tab;
    private MembershipService membershipService;
    private JsonFileHandler jsonFileHandler;

    private TableView<Member> memberTable;
    private ObservableList<Member> memberData;
    private TextField searchField;

    public MembersView(MembershipService membershipService, JsonFileHandler jsonFileHandler) {
        this.membershipService = membershipService;
        this.jsonFileHandler = jsonFileHandler;

        tab = new Tab("Members");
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

        Label searchLabel = new Label("Search:");
        searchField = new TextField();
        searchField.setPromptText("Search by name or id...");
        searchField.setPrefWidth(300);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterTable(newValue);
        });

        searchBar.getChildren().addAll(searchLabel, searchField);
        return searchBar;
    }

    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setPadding(new Insets(5));

        Button addButton = new Button("Add Member");
        Button editButton = new Button("Edit Member");
        Button deleteButton = new Button("Delete Member");
        Button viewHistoryButton = new Button("View History");

        addButton.setOnAction(e -> addMember());
        editButton.setOnAction(e -> editMember());
        deleteButton.setOnAction(e -> deleteMember());
        viewHistoryButton.setOnAction(e -> viewHistory());

        buttonBar.getChildren().addAll(addButton, editButton, deleteButton, viewHistoryButton);
        return buttonBar;
    }

    private TableView<Member> createTableView() {
        memberTable = new TableView<>();
        memberData = FXCollections.observableArrayList();

        TableColumn<Member, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(80);

        TableColumn<Member, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(200);

        TableColumn<Member, String> levelColumn = new TableColumn<>("Level");
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("membershipLevel"));
        levelColumn.setPrefWidth(100);

        TableColumn<Member, Integer> rentalsColumn = new TableColumn<>("Rentals");
        rentalsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(
                        cellData.getValue().getRentalHistory().size()
                ).asObject()
        );
        rentalsColumn.setPrefWidth(100);

        memberTable.getColumns().addAll(idColumn, nameColumn, levelColumn, rentalsColumn);
        memberTable.setItems(memberData);

        return memberTable;
    }

    private void refreshTable() {
        memberData.clear();
        memberData.addAll(membershipService.getAllMembers());
    }

    private void filterTable(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            refreshTable();
        } else {
            memberData.clear();
            memberData.addAll(membershipService.searchMembers(searchText));
        }
    }

    private void addMember() {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setHeaderText("Enter member information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Enter name");

        ComboBox<MembershipLevel> levelComboBox = new ComboBox<>();
        levelComboBox.getItems().addAll(MembershipLevel.values());
        levelComboBox.setValue(MembershipLevel.STANDARD);

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Name: "),
                nameField,
                new Label("Membership Level: "),
                levelComboBox
        );
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                String name = nameField.getText().trim();
                MembershipLevel level = levelComboBox.getValue();

                if (name.isEmpty()) {
                    showError("Name cannot be empty!");
                    return null;
                }

                try {
                    Member member = membershipService.createMember(name, level);
                    showSuccess("Member added successfully! ID: " + member.getId());
                    return member;
                } catch (Exception e) {
                    showError("Error creating member: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(member -> refreshTable());
    }

    private void editMember() {
        Member selectedMember = memberTable.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            showError("Please select a member to edit!");
            return;
        }

        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("Edit Member");
        dialog.setHeaderText("Edit Member: " + selectedMember.getId());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField(selectedMember.getName());
        nameField.setPromptText("Enter name");

        ComboBox<MembershipLevel> levelComboBox = new ComboBox<>();
        levelComboBox.getItems().addAll(MembershipLevel.values());
        levelComboBox.setValue(selectedMember.getMembershipLevel());

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Name: "),
                nameField,
                new Label("Membership Level: "),
                levelComboBox
        );
        content.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String newName = nameField.getText().trim();
                MembershipLevel newLevel = levelComboBox.getValue();

                if (newName.isEmpty()) {
                    showError("Name cannot be empty!");
                    return null;
                }

                try {
                    if (!newName.equals(selectedMember.getName())) {
                        membershipService.updateMemberName(selectedMember.getId(), newName);
                    }

                    if (newLevel != selectedMember.getMembershipLevel()) {
                        membershipService.updateMembershipLevel(selectedMember.getId(), newLevel);
                    }

                    showSuccess("Member updated successfully!");
                    return selectedMember;
                } catch (Exception e) {
                    showError("Error updating member: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(member -> refreshTable());
    }

    private void deleteMember() {
        Member selectedMember = memberTable.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            showError("Please select a member to delete!");
            return;
        }

        boolean confirmed = showConfirmation(
                "Are you sure you want to delete member: " + selectedMember.getName() + " (" + selectedMember.getId() + ")?"
        );

        if (!confirmed) {
            return;
        }

        try {
            membershipService.deleteMember(selectedMember.getId());
            showSuccess("Member deleted successfully!");
            refreshTable();
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error deleting member: " + e.getMessage());
        }
    }

    private void viewHistory() {
        Member selectedMember = memberTable.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            showError("Please select a member to view history!");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Rental History");
        dialog.setHeaderText("Rental history for: " + selectedMember.getName() + " (" + selectedMember.getId() + ")");

        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        if (selectedMember.getRentalHistory().isEmpty()) {
            Label noHistoryLabel = new Label("No rental history for this member.");
            noHistoryLabel.setStyle("-fx-font-size: 14px; -fx-padding: 20px");
            dialog.getDialogPane().setContent(noHistoryLabel);
            dialog.showAndWait();
            return;
        }

        TableView<Rental> historyTable = new TableView<>();
        ObservableList<Rental> historyData = FXCollections.observableArrayList(selectedMember.getRentalHistory());

        TableColumn<Rental, String> idColumn = new TableColumn<>("Rental ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(80);

        TableColumn<Rental, String> itemColumn = new TableColumn<>("Item");
        itemColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue().getItem();
            return new SimpleStringProperty(item != null ? item.getName() : "N/A");
        });
        itemColumn.setPrefWidth(150);

        TableColumn<Rental, String> startColumn = new TableColumn<>("Start Date");
        startColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStartDate().toString())
        );
        startColumn.setPrefWidth(100);

        TableColumn<Rental, String> endColumn = new TableColumn<>("End Date");
        endColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEndDate().toString())
        );
        endColumn.setPrefWidth(100);

        TableColumn<Rental, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus().toString())
        );
        statusColumn.setPrefWidth(100);

        TableColumn<Rental, String> costColumn = new TableColumn<>("Total Cost");
        costColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.format("%.0f SEK", cellData.getValue().getTotalCost()))
        );
        costColumn.setPrefWidth(100);

        historyTable.getColumns().addAll(idColumn, itemColumn, startColumn, endColumn, statusColumn, costColumn);
        historyTable.setItems(historyData);
        historyTable.setPrefHeight(300);
        historyTable.setPrefWidth(730);

        dialog.getDialogPane().setContent(historyTable);
        dialog.showAndWait();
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
