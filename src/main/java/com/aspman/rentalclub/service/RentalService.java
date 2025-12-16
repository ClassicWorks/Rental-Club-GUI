package com.aspman.rentalclub.service;

import com.aspman.rentalclub.model.*;
import com.aspman.rentalclub.pricing.PricePolicy;
import com.aspman.rentalclub.pricing.StandardPrice;
import com.aspman.rentalclub.pricing.StudentPrice;
import com.aspman.rentalclub.repository.Inventory;
import com.aspman.rentalclub.repository.MemberRegistry;
import com.aspman.rentalclub.repository.RentalRepository;
import com.aspman.rentalclub.util.JsonFileHandler;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RentalService {

    private RentalRepository rentalRepository;
    private MemberRegistry memberRegistry;
    private Inventory inventory;
    private JsonFileHandler jsonFileHandler;

    public RentalService(JsonFileHandler jsonFileHandler) {
        this.rentalRepository = RentalRepository.getInstance();
        this.memberRegistry = MemberRegistry.getInstance();
        this.inventory = Inventory.getInstance();
        this.jsonFileHandler = jsonFileHandler;
    }

    public Rental createRental(String memberId, String itemId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start or end date cannot be null!");
        }

        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new IllegalArgumentException("End date must be after start date (Minimum 1 day)");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past!");
        }

        Optional<Member> optionalMember = memberRegistry.getMemberById(memberId);
        if (optionalMember.isEmpty()) {
            throw new IllegalArgumentException("Member with ID: " + memberId + "does not exist!");
        }

        Member member = optionalMember.get();

        Optional<Item> optionalItem = inventory.getItemById(itemId);
        if (optionalItem.isEmpty()) {
            throw new IllegalArgumentException("Item with ID: " + itemId + "does not exist!");
        }
        Item item = optionalItem.get();

        if (item.getStatus() == ItemStatus.RENTED) {
            throw new IllegalStateException("This item is already rented! Please choose a different item!");
        }

        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);

        PricePolicy pricePolicy;
        if (member.getMembershipLevel() == MembershipLevel.STUDENT) {
            pricePolicy = new StudentPrice();
        }
        else {
            pricePolicy = new StandardPrice();
        }

        double totalCost = pricePolicy.calculatePrice(days, item.getPricePerDay());

        Rental rental = new Rental(member, item, startDate, endDate, totalCost);

        item.setStatus(ItemStatus.RENTED);

        member.addRental(rental);

        rentalRepository.addRental(rental);

        jsonFileHandler.saveRentals();
        jsonFileHandler.saveItems();

        return rental;
    }

    public void completeRental(String rentalId) {
        Optional<Rental> optionalRental = rentalRepository.getRentalById(rentalId);
        if (optionalRental.isEmpty()) {
            throw new IllegalArgumentException("Rental with ID: " + rentalId + " does not exist!");
        }
        Rental rental = optionalRental.get();

        if (rental.getStatus() == RentalStatus.COMPLETED) {
            throw new IllegalStateException("This rental is already completed!");
        }

        rental.setStatus(RentalStatus.COMPLETED);

        Item item = rental.getItem();
        if (item != null) {
            item.setStatus(ItemStatus.AVAILABLE);
        }

        jsonFileHandler.saveRentals();
        jsonFileHandler.saveItems();
    }

    public Optional<Rental> getRentalById(String rentalId) {
        return rentalRepository.getRentalById(rentalId);
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.getAllRentals();
    }

    public List<Rental> getActiveRentals() {
        return rentalRepository.getActiveRentals();
    }

    public List<Rental> getCompletedRentals() {
        return rentalRepository.getCompletedRentals();
    }

    public double calculateTotalRevenue() {
        return rentalRepository.getCompletedRentals().stream()
                .mapToDouble(Rental::getTotalCost)
                .sum();
    }

    public int getActiveRentalCount() {
        return rentalRepository.getActiveRentalCount();
    }

    public int getTotalRentalCount() {
        return rentalRepository.getRentalCount();
    }

    public void linkRentalsToMembersAndItems() {
        List<Rental> allRentals = rentalRepository.getAllRentals();

        for (Member member : memberRegistry.getAllMembers()) {
            member.getRentalHistory().clear();
        }

        for (Rental rental : allRentals) {
            Optional<Member> optionalMember = memberRegistry.getMemberById(rental.getMemberId());

            Optional<Item> optionalItem = inventory.getItemById(rental.getItemId());

            if (optionalMember.isPresent() && optionalItem.isPresent()) {
                Member member = optionalMember.get();
                Item item = optionalItem.get();

                rental.setMember(member);
                rental.setItem(item);
                member.addRental(rental);

                if (rental.getStatus() == RentalStatus.ACTIVE) {
                    item.setStatus(ItemStatus.RENTED);
                }
            }
        }
    }
}
