package com.aspman.rentalclub.model;

import java.util.ArrayList;
import java.util.List;

public class Member {

    private static int idCounter = 1;

    private String id;
    private String name;
    private MembershipLevel membershipLevel;
    private List<Rental> rentalHistory;

    public Member() {
        this.rentalHistory = new ArrayList<>();
    }

    public Member(String name, MembershipLevel membershipLevel) {
        this.id = generateId();
        this.name = name;
        this.membershipLevel = membershipLevel;
        this.rentalHistory = new ArrayList<>();
    }

    private String generateId() {
        return String.format("M%03d", idCounter++);
    }

    public static void setIdCounter(int counter) {
        idCounter = counter;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MembershipLevel getMembershipLevel() {
        return membershipLevel;
    }

    public List<Rental> getRentalHistory() {
        return rentalHistory;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMembershipLevel(MembershipLevel membershipLevel) {
        this.membershipLevel = membershipLevel;
    }

    public void setRentalHistory(List<Rental> rentalHistory) {
        this.rentalHistory = rentalHistory;
    }

    public void addRental(Rental rental) {
        this.rentalHistory.add(rental);
    }

    @Override
    public String toString() {
        return "Member{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", membershipLevel=" + membershipLevel +
                ", rentals=" + rentalHistory.size() +
                '}';
    }
}
