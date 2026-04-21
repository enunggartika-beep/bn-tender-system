package com.bntender.service;

import com.bntender.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Recommendation Engine: scores each seller's package using:
 *
 *   score = Σ (seller.rating / offer.price) × 10000
 *
 * Higher rating and lower price → higher score.
 * The top-scoring package is flagged as "King's Choice".
 */
public class RecommendationEngine {

    public List<SellerPackage> recommend(List<Seller> sellers, List<ParsedItem> items) {
        List<SellerPackage> packages = new ArrayList<>();

        for (Seller seller : sellers) {
            SellerPackage pkg = buildPackage(seller, items);
            if (pkg != null) {
                packages.add(pkg);
            }
        }

        // Sort descending by score (best value first)
        packages.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        // Flag the best as King's Choice
        if (!packages.isEmpty()) {
            packages.get(0).setKingsChoice(true);
        }

        return packages;
    }

    private SellerPackage buildPackage(Seller seller, List<ParsedItem> items) {
        List<OfferSelection> selections = new ArrayList<>();
        double totalScore = 0.0;
        long totalPrice = 0L;

        for (ParsedItem item : items) {
            Offer matching = seller.getOffers().stream()
                .filter(o -> {
                    String offerName = o.getProductName().toLowerCase();
                    String reqName = item.getName().toLowerCase();
                    return offerName.contains(reqName) || reqName.contains(offerName);
                })
                .findFirst()
                .orElse(null);

            if (matching != null) {
                long itemTotal = matching.getPrice() * item.getQty();
                totalPrice += itemTotal;
                // Value score: higher rating + lower price = better
                totalScore += (seller.getRating() / (double) matching.getPrice()) * 10000.0;
                selections.add(new OfferSelection(matching, item.getQty()));
            }
        }

        if (selections.isEmpty()) return null;
        return new SellerPackage(seller, selections, totalScore, totalPrice);
    }
}
