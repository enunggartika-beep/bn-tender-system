package com.bntender.model;

import java.util.List;

/**
 * A complete package from one seller covering all (or some) of the buyer's requested items.
 * Scored by the recommendation engine; the best-value package is flagged as "King's Choice".
 */
public class SellerPackage {
    private final Seller seller;
    private final List<OfferSelection> selections;
    private final double score;          // rating/price value score
    private final long totalPrice;       // total price for this package
    private boolean isKingsChoice;

    public SellerPackage(Seller seller, List<OfferSelection> selections, double score, long totalPrice) {
        this.seller = seller;
        this.selections = selections;
        this.score = score;
        this.totalPrice = totalPrice;
        this.isKingsChoice = false;
    }

    public Seller getSeller() { return seller; }
    public List<OfferSelection> getSelections() { return selections; }
    public double getScore() { return score; }
    public long getTotalPrice() { return totalPrice; }
    public boolean isKingsChoice() { return isKingsChoice; }
    public void setKingsChoice(boolean kingsChoice) { isKingsChoice = kingsChoice; }
}
