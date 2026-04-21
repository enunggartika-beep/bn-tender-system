package com.bntender.ui;

import com.bntender.model.CartItem;
import com.bntender.service.OrderHistoryService;
import com.bntender.utils.CurrencyFormatter;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Pop-up Dialog to display the chronological history of purchased orders.
 */
public class PurchaseHistoryDialog {

    private final OrderHistoryService historyService;

    public PurchaseHistoryDialog(OrderHistoryService historyService) {
        this.historyService = historyService;
    }

    public void show() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Riwayat Pembelian");
        dialog.setHeaderText(null);
        dialog.setResizable(true);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setPrefWidth(550);
        root.setPrefHeight(450);
        root.setStyle("-fx-background-color: #F8FAFB;");

        // ── Header ──────────────────────────────────────
        Label title = new Label("📜 Riwayat Tender & Pembelian");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #263238;");
        
        Label subtitle = new Label("Daftar semua pesanan yang telah berhasil dibeli.");
        subtitle.setStyle("-fx-text-fill: #78909C; -fx-font-size: 13px;");

        root.getChildren().addAll(title, subtitle, new Separator());

        // ── History List ────────────────────────────────
        VBox scrollContent = new VBox(14);
        scrollContent.setPadding(new Insets(10));
        
        var records = historyService.getHistory();
        
        if (records.isEmpty()) {
            VBox emptyBox = new VBox(10);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            Label emptyIcon = new Label("📭");
            emptyIcon.setStyle("-fx-font-size: 40px;");
            Label emptyText = new Label("Belum ada riwayat pembelian.");
            emptyText.setStyle("-fx-text-fill: #90A4AE; -fx-font-size: 14px;");
            emptyBox.getChildren().addAll(emptyIcon, emptyText);
            scrollContent.getChildren().add(emptyBox);
        } else {
            for (OrderHistoryService.OrderRecord record : records) {
                scrollContent.getChildren().add(buildOrderCard(record));
            }
        }

        ScrollPane scroll = new ScrollPane(scrollContent);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().add(scroll);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setContent(root);
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        
        dialog.showAndWait();
    }

    private VBox buildOrderCard(OrderHistoryService.OrderRecord record) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0, 0, 1); -fx-border-color: #ECEFF1; -fx-border-radius: 12;");

        // Top info
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        
        Label timeLabel = new Label("🕒 " + record.getTimestamp());
        timeLabel.setStyle("-fx-text-fill: #546E7A; -fx-font-size: 12px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label totalLabel = new Label(CurrencyFormatter.format(record.getOrder().getTotalPrice()));
        totalLabel.setStyle("-fx-text-fill: #00BFA5; -fx-font-size: 14px; -fx-font-weight: bold;");

        topRow.getChildren().addAll(timeLabel, spacer, totalLabel);

        // Address
        Label address = new Label("📍 Dikirim ke: " + record.getOrder().getBuyerRequest().getDeliveryAddress());
        address.setStyle("-fx-font-size: 12px; -fx-text-fill: #78909C;");
        address.setWrapText(true);

        // Item list
        VBox itemsBox = new VBox(4);
        itemsBox.setStyle("-fx-background-color: #F8FAFB; -fx-padding: 8; -fx-background-radius: 6;");
        for (CartItem item : record.getOrder().getCartItems()) {
            HBox itemRow = new HBox(5);
            Label name = new Label("• " + item.getOffer().getProductName() + " (dari " + item.getOffer().getSeller().getName() + ") ×" + item.getQty());
            name.setStyle("-fx-font-size: 12px; -fx-text-fill: #455A64;");
            
            Region itemSpacer = new Region();
            HBox.setHgrow(itemSpacer, Priority.ALWAYS);
            
            Label itemTotal = new Label(CurrencyFormatter.format(item.getSubtotal()));
            itemTotal.setStyle("-fx-font-size: 12px; -fx-text-fill: #607D8B;");
            
            itemRow.getChildren().addAll(name, itemSpacer, itemTotal);
            itemsBox.getChildren().add(itemRow);
        }

        card.getChildren().addAll(topRow, address, new Separator(), itemsBox);
        return card;
    }
}
