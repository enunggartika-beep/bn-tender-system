package com.bntender.model;

/**
 * A specific offer selected within a seller package, with a quantity.
 */
public class OfferSelection {
    private final Offer offer;
    private final int qty;

    public OfferSelection(Offer offer, int qty) {
        this.offer = offer;
        this.qty = qty;
    }

    public Offer getOffer() { return offer; }
    public int getQty() { return qty; }

    public long getSubtotal() {
        return offer.getPrice() * qty;
    }
}
