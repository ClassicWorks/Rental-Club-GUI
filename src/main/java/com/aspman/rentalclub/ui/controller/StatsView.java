package com.aspman.rentalclub.ui.controller;

import com.aspman.rentalclub.model.Member;
import com.aspman.rentalclub.model.Rental;
import com.aspman.rentalclub.model.RentalStatus;
import com.aspman.rentalclub.service.MembershipService;
import com.aspman.rentalclub.service.RentalService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class StatsView {

    private Tab tab;
    private RentalService rentalService;
    private MembershipService membershipService;

    private Label totalRevenueLabel;
    private Label activeRentalsLabel;
    private Label totalRentalsLabel;

    private TableView<Member> memberStatsTable;
    private ObservableList<Member> memberStatsData;

    public StatsView(RentalService rentalService, MembershipService membershipService) {
        this.rentalService = rentalService;
        this.membershipService = membershipService;

        tab = new Tab("Statistics");
        tab.setClosable(false);

        VBox content = createContent();
        tab.setContent(content);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                refreshStats();
            }
        });

        refreshStats();
    }

    private VBox createContent() {
        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(20));

        VBox revenueSection = createRevenueSection();
        VBox memberSection = createMemberStatsSection();

        mainBox.getChildren().addAll(revenueSection, memberSection);

        return mainBox;
    }

    private VBox createRevenueSection() {
        VBox section = new VBox(10);

        Label title = new Label("=== REVENUE STATISTICS ===");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        totalRevenueLabel = new Label("Total Revenue (Completed): 0 SEK");
        totalRevenueLabel.setStyle("-fx-font-size: 14px;");

        activeRentalsLabel = new Label("Active Rentals: 0");
        activeRentalsLabel.setStyle("-fx-font-size: 14px;");

        totalRentalsLabel = new Label("Total Rentals: 0");
        totalRentalsLabel.setStyle("-fx-font-size: 14px;");

        section.getChildren().addAll(
                title,
                totalRevenueLabel,
                activeRentalsLabel,
                totalRentalsLabel
        );

        return section;
    }

    private VBox createMemberStatsSection() {
        VBox section = new VBox(10);

        Label title = new Label("=== MEMBER STATISTICS ===");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        memberStatsTable = new TableView<>();
        memberStatsData = FXCollections.observableArrayList();

        TableColumn<Member, String> idColumn = new TableColumn<>("Member ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(100);

        TableColumn<Member, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(200);

        TableColumn<Member, String> levelColumn = new TableColumn<>("Level");
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("membershipLevel"));
        levelColumn.setPrefWidth(100);

        TableColumn<Member, Integer> totalRentalsColumn = new TableColumn<>("Total Rentals");
        totalRentalsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(
                        cellData.getValue().getRentalHistory().size()
                ).asObject()
        );
        totalRentalsColumn.setPrefWidth(120);

        TableColumn<Member, Integer> activeRentalsColumn = new TableColumn<>("Active Rentals");
        activeRentalsColumn.setCellValueFactory(cellData -> {
            long activeCount = cellData.getValue().getRentalHistory().stream()
                    .filter(rental -> rental.getStatus() == RentalStatus.ACTIVE)
                    .count();
            return new SimpleIntegerProperty((int) activeCount).asObject();
        });
        activeRentalsColumn.setPrefWidth(120);

        TableColumn<Member, String> totalSpentColumn = new TableColumn<>("Total Spent");
        totalSpentColumn.setCellValueFactory(cellData -> {
            double totalSpent = cellData.getValue().getRentalHistory().stream()
                    .filter(rental -> rental .getStatus() == RentalStatus.COMPLETED)
                    .mapToDouble(Rental::getTotalCost)
                    .sum();
            return new SimpleStringProperty(String.format("%.0f SEK", totalSpent));
        });
        totalSpentColumn.setPrefWidth(120);

        memberStatsTable.getColumns().addAll(
                idColumn,
                nameColumn,
                levelColumn,
                totalRentalsColumn,
                activeRentalsColumn,
                totalSpentColumn
        );
        memberStatsTable.setItems(memberStatsData);
        memberStatsTable.setPrefHeight(300);

        section.getChildren().addAll(title, memberStatsTable);

        return section;
    }

    private void refreshStats() {
        double totalRevenue = rentalService.calculateTotalRevenue();
        int activeRentals = rentalService.getActiveRentalCount();
        int totalRentals = rentalService.getTotalRentalCount();

        totalRevenueLabel.setText(String.format("Total Revenue (Completed): %.0f SEK", totalRevenue));
        activeRentalsLabel.setText("Active Rentals: " + activeRentals);
        totalRentalsLabel.setText("Total Rentals: " + totalRentals);

        memberStatsData.clear();
        memberStatsData.addAll(membershipService.getAllMembers());
    }

    public Tab getTab() {
        return tab;
    }
}
