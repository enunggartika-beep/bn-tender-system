package com.bntender.ui;

import com.bntender.model.OfferSelection;
import com.bntender.model.Seller;
import com.bntender.model.SellerPackage;
import com.bntender.service.CartService;
import com.bntender.utils.CurrencyFormatter;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * A card in the Recommended Panel showing one seller's complete package.
 * King's Choice cards display an animated gold glow.
 */
public class OfferCard extends VBox {

    private final SellerPackage pkg;
    private final CartService cartService;

    public OfferCard(SellerPackage pkg, CartService cartService) {
        this.pkg = pkg;
        this.cartService = cartService;
        buildUI();
        setupHoverAnimation();
        if (pkg.isKingsChoice()) {
            applyKingsGlow();
        }
    }

    private void buildUI() {
        setSpacing(10);
        setPadding(new Insets(14));
        getStyleClass().add("offer-card");
        if (pkg.isKingsChoice()) {
            getStyleClass().add("kings-choice-border");
        }

        Seller seller = pkg.getSeller();

        // ── Top row: accent dot, seller name, badge/rating ──────────────
        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label accentDot = new Label("⬤");
        accentDot.setStyle("-fx-text-fill: " + seller.getAccentColor()
            + "; -fx-font-size: 11px;");

        Label sellerName = new Label(seller.getName());
        sellerName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #263238;");
        sellerName.setWrapText(true);
        HBox.setHgrow(sellerName, Priority.ALWAYS);

        HBox badgeBox = new HBox();
        badgeBox.setAlignment(Pos.CENTER_RIGHT);

        if (pkg.isKingsChoice()) {
            Label badge = new Label("⭐ King's Choice");
            badge.getStyleClass().add("kings-badge");
            badgeBox.getChildren().add(badge);
        } else {
            Label rating = new Label("⭐ " + String.format("%.1f", seller.getRating()));
            rating.getStyleClass().add("rating-label");
            badgeBox.getChildren().add(rating);
        }

        topRow.getChildren().addAll(accentDot, sellerName, badgeBox);

        // ── Items list ────────────────────────────────────────────────────
        VBox itemsList = new VBox(5);
        for (OfferSelection sel : pkg.getSelections()) {
            HBox itemRow = new HBox(4);
            itemRow.setAlignment(Pos.CENTER_LEFT);

            Label itemName = new Label("• " + capitalize(sel.getOffer().getProductName())
                + " ×" + sel.getQty());
            itemName.setStyle("-fx-font-size: 12px; -fx-text-fill: #455A64;");
            itemName.setWrapText(true);
            HBox.setHgrow(itemName, Priority.ALWAYS);

            Label itemPrice = new Label(CurrencyFormatter.format(sel.getSubtotal()));
            itemPrice.setStyle("-fx-font-size: 12px; -fx-text-fill: #00897B; -fx-font-weight: bold;");

            itemRow.getChildren().addAll(itemName, itemPrice);
            itemsList.getChildren().add(itemRow);
        }

        // ── Separator ─────────────────────────────────────────────────────
        Separator sep = new Separator();

        // ── Total row ─────────────────────────────────────────────────────
        HBox totalRow = new HBox(4);
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label totalKey = new Label("Total Paket:");
        totalKey.setStyle("-fx-font-size: 12px; -fx-text-fill: #78909C;");
        HBox.setHgrow(totalKey, Priority.ALWAYS);
        Label totalVal = new Label(CurrencyFormatter.format(pkg.getTotalPrice()));
        totalVal.getStyleClass().add("price-label");
        totalRow.getChildren().addAll(totalKey, totalVal);

        // ── Add to cart button ────────────────────────────────────────────
        Button addBtn = new Button("🛒 Tambah Semua ke Cart");
        addBtn.getStyleClass().add("add-cart-btn");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> addFullPackage());

        getChildren().addAll(topRow, itemsList, sep, totalRow, addBtn);
    }

    private void setupHoverAnimation() {
        ScaleTransition scaleIn  = new ScaleTransition(Duration.millis(140), this);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(140), this);

        setOnMouseEntered(e -> {
            scaleOut.stop();
            scaleIn.setToX(1.04);
            scaleIn.setToY(1.04);
            scaleIn.play();
        });
        setOnMouseExited(e -> {
            scaleIn.stop();
            scaleOut.setToX(1.0);
            scaleOut.setToY(1.0);
            scaleOut.play();
        });
    }

    /**
     * Animated pulsing gold glow for the King's Choice card.
     */
    private void applyKingsGlow() {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#FFD600"));
        glow.setRadius(18);
        glow.setSpread(0.15);
        setEffect(glow);

        Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO,           new KeyValue(glow.radiusProperty(), 14.0)),
            new KeyFrame(Duration.seconds(0.9),   new KeyValue(glow.radiusProperty(), 28.0)),
            new KeyFrame(Duration.seconds(1.8),   new KeyValue(glow.radiusProperty(), 14.0))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();
    }

    private void addFullPackage() {
        for (OfferSelection sel : pkg.getSelections()) {
            cartService.addItem(sel.getOffer(), sel.getQty());
        }
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
