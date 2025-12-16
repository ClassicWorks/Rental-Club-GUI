package com.aspman.rentalclub.model;

public class Laptop extends Item {

    private int batteryLife;

    public Laptop() {
        super();
    }

    public Laptop(String name, double pricePerDay, String cpu, int ram, int storage, int batteryLife) {
        super(name, pricePerDay, cpu, ram, storage);
        this.batteryLife = batteryLife;
    }

    public int getBatteryLife() {
        return batteryLife;
    }

    public void setBatteryLife(int batteryLife) {
        this.batteryLife = batteryLife;
    }

    @Override
    public String getSpecifications() {
        return "=== Laptop Specifications ===" +
                "\nModel: " + getName() +
                "\nCPU: " + getCpu() +
                "\nRAM: " + getRam() + " GB" +
                "\nStorage: " + getStorage() + " GB SSD" +
                "\nBattery Life: " + batteryLife + " hours" +
                "\nPrice per day: " + getPricePerDay() + " SEK";
    }

    @Override
    public String toString() {
        return "Laptop{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", batteryLife=" + batteryLife + " hours" +
                '}';
    }
}
