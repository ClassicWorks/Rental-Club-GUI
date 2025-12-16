package com.aspman.rentalclub.model;

public class Desktop extends Item {

    private String gpu;

    public Desktop() {
        super();
    }

    public Desktop(String name, double pricePerDay, String cpu, int ram, int storage, String gpu) {
        super(name, pricePerDay, cpu, ram, storage);
        this.gpu = gpu;
    }

    public String getGpu() {
        return gpu;
    }

    public void setGpu(String gpu) {
        this.gpu = gpu;
    }

    @Override
    public String getSpecifications() {
        return "=== Desktop Specifications ===" +
                "\nModel: " + getName() +
                "\nCPU: " + getCpu() +
                "\nRAM: " + getRam() + " GB" +
                "\nStorage: " + getStorage() + " GB SSD" +
                "\nGPU: " + getGpu() +
                "\nPrice per day: " + getPricePerDay() + " SEK";
    }

    @Override
    public String toString() {
        return "Desktop{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", gpu='" + gpu + '\'' +
                '}';
    }
}
