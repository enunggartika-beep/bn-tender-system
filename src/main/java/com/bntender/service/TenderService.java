package com.bntender.service;

import com.bntender.model.Offer;
import com.bntender.model.ParsedItem;
import com.bntender.model.Seller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Holds the state of the active tender session (requested items and submitted manual bids).
 */
public class TenderService {

    private List<ParsedItem> activeRequest = new ArrayList<>();
    private final List<Seller> activeBidders = new ArrayList<>();
    private final List<Runnable> updateListeners = new ArrayList<>();

    public void startNewTender(List<ParsedItem> request) {
        this.activeRequest = request;
        this.activeBidders.clear();
        notifyListeners();
    }

    public List<ParsedItem> getActiveRequest() {
        return Collections.unmodifiableList(activeRequest);
    }

    public List<Seller> getActiveBidders() {
        return Collections.unmodifiableList(activeBidders);
    }

    /** Called manually by the Seller Terminal to submit an offer */
    public void submitOffer(String sellerName, double rating, String productName, long price, String accentColor) {
        // Find existing seller or create new
        Seller seller = activeBidders.stream()
            .filter(s -> s.getName().equalsIgnoreCase(sellerName))
            .findFirst()
            .orElseGet(() -> {
                Seller newSeller = new Seller(sellerName, rating, "Manual Input", "N/A", accentColor);
                activeBidders.add(newSeller);
                return newSeller;
            });

        // Add or update offer
        Optional<Offer> existing = seller.getOffers().stream()
            .filter(o -> o.getProductName().equalsIgnoreCase(productName))
            .findFirst();
            
        if (existing.isEmpty()) {
            seller.getOffers().add(new Offer(seller, productName, price));
        }

        notifyListeners();
    }

    public void clearTender() {
        this.activeRequest.clear();
        this.activeBidders.clear();
        notifyListeners();
    }

    public void addListener(Runnable listener) {
        updateListeners.add(listener);
    }

    private void notifyListeners() {
        updateListeners.forEach(Runnable::run);
    }
}
