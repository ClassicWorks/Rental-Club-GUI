package com.aspman.rentalclub.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental {

    private static int idCounter = 1;

    private String id;
    private String memberId;
    private String itemId;

    private transient Member member;
    private transient Item item;

    private LocalDate startDate;
    private LocalDate endDate;
    private RentalStatus status;
    private double totalCost;

    public Rental() {

    }

    public Rental(Member member, Item item, LocalDate startDate, LocalDate endDate, double totalCost) {
        this.id = generateId();
        this.member = member;
        this.item = item;
        this.memberId = member.getId();
        this.itemId = item.getId();
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = RentalStatus.ACTIVE;
        this.totalCost = totalCost;
    }

    private String generateId() {
        return String.format("R%03d", idCounter++);
    }

    public static void setIdCounter(int counter) {
        idCounter = counter;
    }

    public int calculateRentalDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate);
    }

    public String getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }

    public Member getMember() {
        return member;
    }

    public Item getItem() {
        return item;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return "rental{" +
                "id='" + id + '\'' +
                ", memberId='" + memberId + '\'' +
                ", itemId='" + itemId + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status=" + status +
                ", totalCost=" + totalCost +
                '}';
    }
}
