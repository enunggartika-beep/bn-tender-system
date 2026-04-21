package com.bntender.model;

/**
 * A cart item: one offer with a chosen quantity.
 */
public class CartItem {
    private final Offer offer;
    private int qty;

    public CartItem(Offer offer, int qty) {
        this.offer = offer;
        this.qty = qty;
    }

    public Offer getOffer() { return offer; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public long getSubtotal() {
        return offer.getPrice() * qty;
    }
}
