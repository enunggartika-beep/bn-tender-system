package com.bntender.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a competing seller in the marketplace.
 */
public class Seller {
    private final String name;
    private final double rating;
    private final String phone;
    private final String address;
    private final String accentColor;
    private final List<Offer> offers;

    public Seller(String name, double rating, String phone, String address, String accentColor) {
        this.name = name;
        this.rating = rating;
        this.phone = phone;
        this.address = address;
        this.accentColor = accentColor;
        this.offers = new ArrayList<>();
    }

    public String getName() { return name; }
    public double getRating() { return rating; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getAccentColor() { return accentColor; }
    public List<Offer> getOffers() { return offers; }
}
