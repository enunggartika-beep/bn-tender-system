package com.bntender.ui;

import com.bntender.model.SellerPackage;
import com.bntender.service.CartService;
import com.bntender.service.RecommendationEngine;
import com.bntender.service.TenderService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Center panel: Shows the ranked seller packages evaluated live.
 * Listens to TenderService and automatically regenerates deals when a seller bids.
 */
public class RecommendedPanel extends BorderPane {

    private final CartService cartService;
    private final TenderService tenderService;
    private final RecommendationEngine recommendEngine;
    private VBox centerContent;

    public RecommendedPanel(CartService cartService, TenderService tenderService, RecommendationEngine recommendEngine) {
        this.cartService = cartService;
        this.tenderService = tenderService;
        this.recommendEngine = recommendEngine;
        buildUI();
        
        tenderService.addListener(this::refreshPackages);
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.getStyleClass().add("panel-header-recommend");

        Label title = new Label("⭐ Rekomendasi Untuk Anda");
        title.getStyleClass().add("panel-title");

        Label subtitle = new Label("Best deals matched to your order · King's Choice auto-selected");
        subtitle.getStyleClass().add("panel-subtitle");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        setTop(header);

        // ── Center scrollable content ─────────────────────────────────────
        centerContent = new VBox(16);
        centerContent.setPadding(new Insets(16));

        showPlaceholder();

        ScrollPane scroll = new ScrollPane(centerContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.getStyleClass().add("scroll-pane");
        scroll.setStyle("-fx-background-color: #F5F7FA;");

        setCenter(scroll);
        setStyle("-fx-background-color: #F5F7FA;");
    }

    /** Show initial placeholder when no order has been placed yet. */
    private void showPlaceholder() {
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(60, 20, 60, 20));

        Label icon = new Label("🔍");
        icon.setStyle("-fx-font-size: 52px;");

        Label msg = new Label(
            "Belum ada pesanan aktif.\n\n"
            + "Ketik pesanan Anda di panel Buyer,\n"
            + "lalu masukkan bid di panel Seller!"
        );
        msg.getStyleClass().add("placeholder-label");
        msg.setWrapText(true);
        msg.setAlignment(Pos.CENTER);
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        box.getChildren().addAll(icon, msg);
        centerContent.getChildren().add(box);
    }

    private void refreshPackages() {
        List<com.bntender.model.ParsedItem> request = tenderService.getActiveRequest();
        if (request.isEmpty()) {
            centerContent.getChildren().clear();
            showPlaceholder();
            return;
        }

        List<SellerPackage> packages = recommendEngine.recommend(
            tenderService.getActiveBidders(),
            request
        );
        displayPackages(packages);
    }

    /**
     * Replaces content with ranked OfferCards.
     */
    private void displayPackages(List<SellerPackage> packages) {
        centerContent.getChildren().clear();

        if (packages.isEmpty()) {
            Label none = new Label("⚠️ Tidak ada penawaran yang cocok ditemukan.");
            none.getStyleClass().add("placeholder-label");
            centerContent.getChildren().add(none);
            return;
        }

        // ── King's Choice banner ───────────────────────────────────────────
        packages.stream()
            .filter(SellerPackage::isKingsChoice)
            .findFirst()
            .ifPresent(king -> {
                Label banner = new Label(
                    "👑 King's Choice: " + king.getSeller().getName()
                    + " — nilai terbaik untuk uang Anda! (skor: "
                    + String.format("%.1f", king.getScore()) + ")"
                );
                banner.getStyleClass().add("kings-banner");
                banner.setWrapText(true);
                centerContent.getChildren().add(banner);
            });

        // ── Count label ────────────────────────────────────────────────────
        Label countLabel = new Label("💼 " + packages.size() + " Penawaran Bersaing");
        countLabel.getStyleClass().add("section-label");
        centerContent.getChildren().add(countLabel);

        // ── 2-column GridPane of OfferCards ────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        for (int i = 0; i < packages.size(); i++) {
            OfferCard card = new OfferCard(packages.get(i), cartService);
            card.setMaxWidth(Double.MAX_VALUE);
            grid.add(card, i % 2, i / 2);
        }

        centerContent.getChildren().add(grid);
    }
}
