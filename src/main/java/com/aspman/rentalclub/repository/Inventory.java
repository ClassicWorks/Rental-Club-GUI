package com.aspman.rentalclub.repository;

import com.aspman.rentalclub.model.Item;
import com.aspman.rentalclub.model.ItemStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Inventory {

    private static Inventory instance;

    private List<Item> items;

    private Inventory() {
        this.items = new ArrayList<>();
    }

    public static Inventory getInstance() {
        if (instance == null) {
            instance = new Inventory();
        }
        return instance;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public boolean removeItem(String id) {
        return items.removeIf(item -> item.getId().equals(id));
    }

    public Optional<Item> getItemById(String id) {
        return items.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    public List<Item> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<Item> getAvailableItems() {
        return items.stream()
                .filter(item -> item.getStatus() == ItemStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    public List<Item> searchItems(String keyword) {
        String lowerKeyword = keyword.toLowerCase();

        return items.stream()
                .filter(item -> {
                    boolean matchName = item.getName().toLowerCase().contains(lowerKeyword);
                    boolean matchCpu = item.getCpu().toLowerCase().contains(lowerKeyword);
                    boolean matchRam = String.valueOf(item.getRam()).contains(lowerKeyword);
                    boolean matchStorage = String.valueOf(item.getStorage()).contains(lowerKeyword);
                    return matchName || matchCpu || matchRam || matchStorage;
                })
                .collect(Collectors.toList());
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public void clear() {
        items.clear();
    }

    public int getItemCount() {
        return items.size();
    }
}
