package com.aspman.rentalclub.pricing;

public class StudentPrice implements PricePolicy {

    private static final double studentDiscount = 0.80;

    @Override
    public double calculatePrice(int days, double pricePerDay) {
        return days * pricePerDay * studentDiscount;
    }
}
