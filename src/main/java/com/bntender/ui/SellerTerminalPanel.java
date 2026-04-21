package com.bntender.ui;

import com.bntender.model.ParsedItem;
import com.bntender.service.TenderService;
import com.bntender.utils.ColorUtils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Right panel: 10 fixed Seller Cards. 
 * When a tender is active, each card allows that specific seller to submit an offer.
 */
public class SellerTerminalPanel extends BorderPane {

    private final TenderService tenderService;
    
    // UI Elements
    private VBox activeItemsBox;
    private VBox sellersListContainer;
    
    private static final String[] DUMMY_SELLERS = {
        "Warung Pak Budi",
        "Dapur Nusantara",
        "RM Padang Sederhana",
        "Kedai Kopi Senja",
        "Ayam Geprek Juara",
        "Bakmi Bang Jago",
        "Sate Khas Senayan Asli",
        "Martabak Sultan 99",
        "Seafood Makmur",
        "Es Teh Segar Abadi"
    };

    public SellerTerminalPanel(TenderService tenderService) {
        this.tenderService = tenderService;
        buildUI();
        
        // Listen to tender changes to update the available products for each seller
        tenderService.addListener(this::refreshCards);
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.getStyleClass().add("panel-header-seller");

        Label title = new Label("👔 Terminal 10 Penjual");
        title.getStyleClass().add("panel-title");
        Label subtitle = new Label("Setiap penjual dapat memasukkan penawaran mereka.");
        subtitle.getStyleClass().add("panel-subtitle");
        header.getChildren().addAll(title, subtitle);
        setTop(header);

        // ── Content Area ────────────────────────────────────────────────────
        VBox content = new VBox(15);
        content.setPadding(new Insets(16));
        
        // 1. Current Tender Display
        Label activeTitle = new Label("Tender Aktif (Permintaan Buyer):");
        activeTitle.getStyleClass().add("section-label");
        
        activeItemsBox = new VBox(5);
        activeItemsBox.setStyle("-fx-background-color: #FFF9C4; -fx-background-radius: 8; -fx-padding: 10; -fx-border-color: #FBC02D; -fx-border-radius: 8;");
        content.getChildren().addAll(activeTitle, activeItemsBox);
        
        // 2. Sellers List Container
        sellersListContainer = new VBox(12);
        content.getChildren().add(sellersListContainer);
        
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("scroll-pane");
        scroll.setStyle("-fx-background-color: #F5F7FA;");

        setCenter(scroll);
        setStyle("-fx-background-color: #F5F7FA;");
        
        refreshCards();
    }
    
    private void refreshCards() {
        // 1. Update Active Tender Box
        activeItemsBox.getChildren().clear();
        List<ParsedItem> request = tenderService.getActiveRequest();
        
        if (request.isEmpty()) {
            Label none = new Label("Menunggu buyer mengirim pesanan...");
            none.setStyle("-fx-font-size: 12px; -fx-text-fill: #F57F17; -fx-font-style: italic;");
            activeItemsBox.getChildren().add(none);
        } else {
            for (ParsedItem item : request) {
                Label reqLabel = new Label("• " + capitalize(item.getName()) + " (Butuh: " + item.getQty() + ")");
                reqLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #E65100;");
                activeItemsBox.getChildren().add(reqLabel);
            }
        }
        
        // 2. Rebuild 10 Seller Cards
        sellersListContainer.getChildren().clear();
        for (int i = 0; i < DUMMY_SELLERS.length; i++) {
            sellersListContainer.getChildren().add(buildSellerCard(DUMMY_SELLERS[i], i, request));
        }
    }
    
    private VBox buildSellerCard(String sellerName, int index, List<ParsedItem> request) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0, 0, 1);");

        // Top: Accent bar + Seller Name
        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        VBox accent = new VBox();
        accent.setPrefWidth(5);
        accent.setMinWidth(5);
        String color = ColorUtils.getColor(index);
        accent.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");
        
        Label nameLabel = new Label(sellerName);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1A237E;");
        topRow.getChildren().addAll(accent, nameLabel);
        
        card.getChildren().add(topRow);
        
        // Form controls for this seller
        if (request.isEmpty()) {
            Label empty = new Label("Menunggu pesanan...");
            empty.setStyle("-fx-font-size: 11px; -fx-text-fill: #90A4AE; -fx-font-style: italic;");
            card.getChildren().add(empty);
        } else {
            HBox fieldsRow1 = new HBox(8);
            
            TextField productField = new TextField();
            productField.setPromptText("Nama Produk Anda...");
            productField.getStyleClass().add("input-field");
            HBox.setHgrow(productField, Priority.ALWAYS);
            
            ComboBox<Double> ratingCombo = new ComboBox<>();
            ratingCombo.getItems().addAll(4.0, 4.3, 4.5, 4.7, 4.8, 4.9, 5.0);
            ratingCombo.setPromptText("⭐ Rating");
            
            fieldsRow1.getChildren().addAll(productField, ratingCombo);
            
            HBox fieldsRow2 = new HBox(8);
            
            TextField priceField = new TextField();
            priceField.setPromptText("Harga (Rp)");
            priceField.getStyleClass().add("input-field");
            HBox.setHgrow(priceField, Priority.ALWAYS);
            
            Button submitBtn = new Button("Submit");
            submitBtn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;");
            
            submitBtn.setOnAction(e -> {
                Double rating = ratingCombo.getValue();
                String prod = productField.getText().trim();
                String priceStr = priceField.getText().trim();
                
                if (rating == null || prod.isEmpty() || priceStr.isEmpty()) {
                    showAlert("Input Tidak Lengkap", "Masukkan nama produk, rating, dan harga!");
                    return;
                }
                
                long price;
                try {
                    price = Long.parseLong(priceStr.replace(".", ""));
                    if (price <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    showAlert("Format Harga Salah", "Masukkan angka harga yang valid (contoh: 15000).");
                    return;
                }
                
                tenderService.submitOffer(sellerName, rating, prod, price, color);
                priceField.clear(); // clear upon success to indicate it worked
            });
            
            fieldsRow2.getChildren().addAll(priceField, submitBtn);
            
            card.getChildren().addAll(fieldsRow1, fieldsRow2);
        }
        
        return card;
    }

    private void showAlert(String title, String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
