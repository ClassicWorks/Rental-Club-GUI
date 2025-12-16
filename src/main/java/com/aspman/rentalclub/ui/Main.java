package com.aspman.rentalclub.ui;

import com.aspman.rentalclub.service.MembershipService;
import com.aspman.rentalclub.service.RentalService;
import com.aspman.rentalclub.ui.controller.MembersView;
import com.aspman.rentalclub.ui.controller.InventoryView;
import com.aspman.rentalclub.ui.controller.RentalsView;
import com.aspman.rentalclub.ui.controller.StatsView;
import com.aspman.rentalclub.util.JsonFileHandler;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class Main extends Application {

    private JsonFileHandler jsonFileHandler;
    private MembershipService membershipService;
    private RentalService rentalService;

    @Override
    public void start(Stage primaryStage) {
        jsonFileHandler = new JsonFileHandler();
        membershipService = new MembershipService(jsonFileHandler);
        rentalService = new RentalService(jsonFileHandler);

        jsonFileHandler.loadAll();
        rentalService.linkRentalsToMembersAndItems();

        TabPane tabPane = new TabPane();

        MembersView membersView = new MembersView(membershipService, jsonFileHandler);
        InventoryView inventoryView = new InventoryView(jsonFileHandler);
        RentalsView rentalsView = new RentalsView(rentalService, membershipService, jsonFileHandler);
        StatsView statsView = new StatsView(rentalService, membershipService);

        tabPane.getTabs().addAll(
                membersView.getTab(),
                inventoryView.getTab(),
                rentalsView.getTab(),
                statsView.getTab()
        );

        Scene scene = new Scene(tabPane, 1200, 800);
        primaryStage.setTitle("Aspmans Rental Club");
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setOnCloseRequest(event -> {
            jsonFileHandler.saveAll();
            System.out.println("Data saved. Application closing!");
        });
    }
    public static void main(String[] args) {
        launch(args);
    }
}