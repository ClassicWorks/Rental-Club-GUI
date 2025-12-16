package com.aspman.rentalclub.pricing;

public class StandardPrice implements PricePolicy {

    @Override
    public double calculatePrice(int days, double pricePerDay) {
        return days * pricePerDay;
    }
}
