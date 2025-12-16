package com.aspman.rentalclub.util;

import com.aspman.rentalclub.model.*;
import com.aspman.rentalclub.repository.Inventory;
import com.aspman.rentalclub.repository.MemberRegistry;
import com.aspman.rentalclub.repository.RentalRepository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JsonFileHandler {

    private Gson gson;

    private static final String MEMBERS_FILE = "src/main/resources/data/members.json";
    private static final String ITEMS_FILE = "src/main/resources/data/items.json";
    private static final String RENTALS_FILE = "src/main/resources/data/rentals.json";

    public JsonFileHandler() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(Item.class, new ItemTypeAdapter())
                .create();
    }

    public void loadMembers() {
        try (FileReader reader = new FileReader(MEMBERS_FILE)) {
            Type listType = new TypeToken<List<Member>>() {
            }.getType();
            List<Member> members = gson.fromJson(reader, listType);

            if (members == null) {
                members = new ArrayList<>();
            }

            MemberRegistry.getInstance().setMembers(members);

            if (!members.isEmpty()) {
                int highestId = findHighestMemberId(members);
                Member.setIdCounter(highestId + 1);
            }

        } catch (IOException e) {
            System.err.println("Error loading members: " + e.getMessage());

            MemberRegistry.getInstance().setMembers(new ArrayList<>());
        }
    }

    private int findHighestMemberId(List<Member> members) {
        return members.stream()
                .map(Member::getId)
                .map(id -> id.substring(1))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
    }

    public void saveMembers() {
        try (FileWriter writer = new FileWriter(MEMBERS_FILE)) {
            List<Member> members = MemberRegistry.getInstance().getAllMembers();
            Type listType = new TypeToken<List<Member>>() {
            }.getType();
            gson.toJson(members, listType, writer);
        } catch (IOException e) {
            System.err.println("Error saving members: " + e.getMessage());
        }
    }

    public void loadItems() {
        try (FileReader reader = new FileReader(ITEMS_FILE)) {
            Type listType = new TypeToken<List<Item>>() {
            }.getType();
            List<Item> items = gson.fromJson(reader, listType);

            if (items == null) {
                items = new ArrayList<>();
            }

            Inventory.getInstance().setItems(items);

            if (!items.isEmpty()) {
                int highestId = findHighestItemId(items);
                Item.setIdCounter(highestId + 1);
            }

        } catch (IOException e) {
            System.err.println("Error loading items: " + e.getMessage());
            Inventory.getInstance().setItems(new ArrayList<>());
        }
    }

    private int findHighestItemId(List<Item> items) {
        return items.stream()
                .map(Item::getId)
                .map(id -> id.substring(1))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
    }

    public void saveItems() {
        try (FileWriter writer = new FileWriter(ITEMS_FILE)) {
            List<Item> items = Inventory.getInstance().getAllItems();
            Type listType = new TypeToken<List<Item>>() {
            }.getType();
            gson.toJson(items, listType, writer);
        } catch (IOException e) {
            System.err.println("Error saving items: " + e.getMessage());
        }
    }

    public void loadRentals() {
        try (FileReader reader = new FileReader(RENTALS_FILE)) {
            Type listType = new TypeToken<List<Rental>>() {
            }.getType();
            List<Rental> rentals = gson.fromJson(reader, listType);

            if (rentals == null) {
                rentals = new ArrayList<>();
            }

            RentalRepository.getInstance().setRentals(rentals);

            if (!rentals.isEmpty()) {
                int highestId = findHighestRentalId(rentals);
                Rental.setIdCounter(highestId + 1);
            }

        } catch (IOException e) {
            System.err.println("Error loading rentals: " + e.getMessage());
            RentalRepository.getInstance().setRentals(new ArrayList<>());
        }
    }

    private int findHighestRentalId(List<Rental> rentals) {
        return rentals.stream()
                .map(Rental::getId)
                .map(id -> id.substring(1))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
    }

    public void saveRentals() {
        try (FileWriter writer = new FileWriter(RENTALS_FILE)) {
            List<Rental> rentals = RentalRepository.getInstance().getAllRentals();
            Type listType = new TypeToken<List<Rental>>() {
            }.getType();
            gson.toJson(rentals, listType, writer);
        } catch (IOException e) {
            System.err.println("Error saving rentals: " + e.getMessage());
        }
    }

    public void loadAll() {
        loadMembers();
        loadItems();
        loadRentals();
    }

    public void saveAll() {
        saveMembers();
        saveItems();
        saveRentals();
    }

}