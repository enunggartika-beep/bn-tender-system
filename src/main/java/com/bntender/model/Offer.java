package com.bntender.model;

/**
 * A single product offer from a seller.
 */
public class Offer {
    private final Seller seller;
    private final String productName;
    private final long price;

    public Offer(Seller seller, String productName, long price) {
        this.seller = seller;
        this.productName = productName;
        this.price = price;
    }

    public Seller getSeller() { return seller; }
    public String getProductName() { return productName; }
    public long getPrice() { return price; }
}
