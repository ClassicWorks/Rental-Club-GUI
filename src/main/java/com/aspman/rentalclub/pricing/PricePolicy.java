package com.aspman.rentalclub.pricing;

public interface PricePolicy {

    double calculatePrice(int days, double pricePerDay);
}
