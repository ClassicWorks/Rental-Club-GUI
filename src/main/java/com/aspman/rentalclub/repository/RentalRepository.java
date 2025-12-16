package com.aspman.rentalclub.repository;

import com.aspman.rentalclub.model.Rental;
import com.aspman.rentalclub.model.RentalStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RentalRepository {

    private static RentalRepository instance;

    private List<Rental> rentals;

    private RentalRepository() {
        this.rentals = new ArrayList<>();
    }

    public static RentalRepository getInstance() {
        if (instance == null) {
            instance = new RentalRepository();
        }
        return instance;
    }

    public void addRental(Rental rental) {
        rentals.add(rental);
    }

    public boolean removeRental(String id) {
        return rentals.removeIf(rental -> rental.getId().equals(id));
    }

    public Optional<Rental> getRentalById(String id) {
        return rentals.stream()
                .filter(rental -> rental.getId().equals(id))
                .findFirst();
    }

    public List<Rental> getAllRentals() {
        return new ArrayList<>(rentals);
    }

    public List<Rental> getActiveRentals() {
        return  rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public List<Rental> getCompletedRentals() {
        return rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.COMPLETED)
                .collect(Collectors.toList());
    }

    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals;
    }

    public void clear() {
        rentals.clear();
    }

    public int getRentalCount() {
        return rentals.size();
    }

    public int getActiveRentalCount() {
        return (int) rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.ACTIVE)
                .count();
    }
}
