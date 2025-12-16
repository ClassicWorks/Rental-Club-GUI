package com.aspman.rentalclub.model;

public abstract class Item {

    private static int idCounter = 1;

    private String id;
    private String name;
    private double pricePerDay;
    private ItemStatus status;
    private String cpu;
    private int ram;
    private int storage;

    public Item() {
    }

    public Item(String name, double pricePerDay, String cpu, int ram, int storage) {
        this.id = generateId();
        this.name = name;
        this.pricePerDay = pricePerDay;
        this.status = ItemStatus.AVAILABLE;
        this.cpu = cpu;
        this.ram = ram;
        this.storage = storage;
    }

    private String generateId() {
        return String.format("I%03d", idCounter++);
    }

    public static void setIdCounter(int counter) {
        idCounter = counter;
    }

    public abstract String getSpecifications();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public String getCpu() {
        return cpu;
    }

    public int getRam() {
        return ram;
    }

    public int getStorage() {
        return storage;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public void setCpu(String cpu) {
        this.cpu = cpu;
    }

    public void setRam(int ram) {
        this.ram = ram;
    }

    public void setStorage(int storage) {
        this.storage = storage;
    }

    @Override
    public String toString() {
        return "Item{" +
                "id='" + id + '\'' +
                ", name=" + name + '\'' +
                ", status=" + status +
                '}';
    }
}