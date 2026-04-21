package com.bntender.ui;

import com.bntender.model.Seller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.net.URI;

/**
 * Dialog shown when a buyer clicks on a seller card.
 * Displays seller info, phone, WhatsApp link, address, and a Leaflet map preview.
 */
public class SellerContactDialog {

    private final Seller seller;

    public SellerContactDialog(Seller seller) {
        this.seller = seller;
    }

    public void show() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Seller Info: " + seller.getName());
        dialog.setHeaderText(null);
        dialog.setResizable(true);

        VBox root = new VBox(14);
        root.setPadding(new Insets(0, 0, 10, 0));
        root.setStyle("-fx-background-color: #F5F7FA;");
        root.setPrefWidth(480);

        // ── Gradient header ────────────────────────────────────────────────
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #00BFA5, #00897B);");

        Label dot = new Label("⬤");
        dot.setStyle("-fx-text-fill: " + seller.getAccentColor() + "; -fx-font-size: 32px;");

        VBox nameBlock = new VBox(4);
        Label nameLabel = new Label(seller.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label ratingLabel = new Label("⭐ " + String.format("%.1f", seller.getRating()) + " / 5.0");
        ratingLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.88); -fx-font-size: 13px;");
        nameBlock.getChildren().addAll(nameLabel, ratingLabel);

        header.getChildren().addAll(dot, nameBlock);

        // ── Info rows ──────────────────────────────────────────────────────
        VBox infoBox = new VBox(8);
        infoBox.setPadding(new Insets(0, 20, 0, 20));
        infoBox.getChildren().addAll(
            infoRow("📞", "Telepon", seller.getPhone()),
            infoRow("📍", "Alamat", seller.getAddress())
        );

        // ── WhatsApp button ────────────────────────────────────────────────
        HBox btnRow = new HBox(10);
        btnRow.setPadding(new Insets(0, 20, 0, 20));

        Button waBtn = new Button("💬 Chat via WhatsApp");
        waBtn.setStyle("-fx-background-color: #25D366; -fx-text-fill: white; "
            + "-fx-background-radius: 20; -fx-padding: 9 18; -fx-font-weight: bold; -fx-cursor: hand;");
        waBtn.setOnAction(e -> openUrl("https://wa.me/" + cleanPhone(seller.getPhone())));

        Button mapBtn = new Button("🌍 Buka di Google Maps");
        mapBtn.setStyle("-fx-background-color: #1E88E5; -fx-text-fill: white; "
            + "-fx-background-radius: 20; -fx-padding: 9 18; -fx-font-weight: bold; -fx-cursor: hand;");
        mapBtn.setOnAction(e -> openUrl(
            "https://www.google.com/maps/search/?api=1&query="
            + seller.getAddress().replace(" ", "+")));

        btnRow.getChildren().addAll(waBtn, mapBtn);

        // ── Map label ─────────────────────────────────────────────────────
        Label mapLabel = new Label("🗺 Lokasi Seller (Preview)");
        mapLabel.setPadding(new Insets(4, 20, 0, 20));
        mapLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #37474F;");

        // ── Map fallback ───────────────────────────────────────────────────
        VBox mapView = buildMapViewFallback();
        VBox.setMargin(mapView, new Insets(0, 20, 10, 20));
        mapView.setPrefHeight(230);

        root.getChildren().addAll(header, infoBox, btnRow, mapLabel, mapView);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setContent(root);
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        dialogPane.setStyle("-fx-background-color: #F5F7FA; -fx-padding: 0;");

        dialog.showAndWait();
    }

    private HBox infoRow(String icon, String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(2, 0, 2, 0));

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 14px;");

        VBox textBlock = new VBox(1);
        Label keyLabel = new Label(key);
        keyLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #90A4AE;");
        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #263238; -fx-font-weight: bold;");
        valLabel.setWrapText(true);
        textBlock.getChildren().addAll(keyLabel, valLabel);
        HBox.setHgrow(textBlock, Priority.ALWAYS);

        row.getChildren().addAll(iconLabel, textBlock);
        return row;
    }

    private VBox buildMapViewFallback() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #ECEFF1; -fx-background-radius: 10; -fx-border-color: #CFD8DC; -fx-border-radius: 10;");
        
        Label icon = new Label("🗺");
        icon.setStyle("-fx-font-size: 40px;");
        
        Label msg = new Label("Klik 'Buka di Google Maps' di atas\nuntuk melihat lokasi secara detail.");
        msg.setStyle("-fx-text-fill: #78909C; -fx-font-size: 12px; -fx-text-alignment: center;");
        
        box.getChildren().addAll(icon, msg);
        return box;
    }

    private String cleanPhone(String phone) {
        // Convert +62 or 08x to international format
        String digits = phone.replaceAll("[^0-9+]", "");
        if (digits.startsWith("0")) digits = "62" + digits.substring(1);
        if (digits.startsWith("+")) digits = digits.substring(1);
        return digits;
    }

    private void openUrl(String url) {
        new Thread(() -> {
            try {
                java.awt.Desktop.getDesktop().browse(new URI(url));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }
}
