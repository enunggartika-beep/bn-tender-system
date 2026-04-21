package com.bntender.ui;

import com.bntender.service.CartService;
import com.bntender.service.InputParserService;
import com.bntender.service.OrderHistoryService;
import com.bntender.service.RecommendationEngine;
import com.bntender.service.TenderService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.*;

/**
 * Root layout: App bar + 3-panel SplitPane.
 * Wires together all services and panels.
 *
 *  ┌──────────────────────────────────────────────────────────────────┐
 *  │  👑 BN Tender System — Buyer is King         [App Bar]           │
 *  ├──────────────┬────────────────────────┬──────────────────────────┤
 *  │  BUYER PANEL │  RECOMMENDED PANEL     │  SELLER PANEL            │
 *  │  (30%)       │  (35%)                 │  (35%)                   │
 *  └──────────────┴────────────────────────┴──────────────────────────┘
 */
public class MainLayout extends BorderPane {

    // Services
    private final InputParserService   parserService;
    private final RecommendationEngine recommendEngine;
    private final CartService          cartService;
    private final TenderService        tenderService;
    private final OrderHistoryService  historyService;

    // Panels
    private final BuyerPanel          buyerPanel;
    private final RecommendedPanel    recommendedPanel;
    private final SellerTerminalPanel sellerPanel;

    public MainLayout() {
        parserService    = new InputParserService();
        recommendEngine  = new RecommendationEngine();
        cartService      = new CartService();
        tenderService    = new TenderService();
        historyService   = new OrderHistoryService();

        buyerPanel       = new BuyerPanel(parserService, cartService, tenderService, historyService);
        recommendedPanel = new RecommendedPanel(cartService, tenderService, recommendEngine);
        sellerPanel      = new SellerTerminalPanel(tenderService);

        buildUI();
    }

    private void buildUI() {
        setTop(buildAppBar());
        setCenter(buildSplitPane());
        setStyle("-fx-background-color: #F0F4F8;");
    }

    private HBox buildAppBar() {
        HBox bar = new HBox(0);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(13, 24, 13, 24));
        bar.getStyleClass().add("app-bar");

        Label title = new Label("👑  BN Tender System");
        title.getStyleClass().add("app-title");

        Label sep = new Label("  —  ");
        sep.setStyle("-fx-text-fill: rgba(255,255,255,0.35); -fx-font-size: 15px;");

        Label tagline = new Label("Buyer is King Marketplace");
        tagline.getStyleClass().add("app-tagline");

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button historyBtn = new Button("📜 Purchase History");
        historyBtn.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;");
        historyBtn.setOnAction(e -> new PurchaseHistoryDialog(historyService).show());

        Label version = new Label("  |  v1.1  |  JavaFX 21");
        version.setStyle("-fx-text-fill: rgba(255,255,255,0.3); -fx-font-size: 11px;");

        bar.getChildren().addAll(title, sep, tagline, spacer, historyBtn, version);
        return bar;
    }

    private SplitPane buildSplitPane() {
        SplitPane split = new SplitPane(buyerPanel, recommendedPanel, sellerPanel);

        // 30% buyer | 65% split between recommend + seller
        split.setDividerPositions(0.28, 0.62);
        split.setStyle("-fx-background-color: #F0F4F8;");

        // Give each panel a minimum width so they don't collapse
        buyerPanel.setMinWidth(260);
        recommendedPanel.setMinWidth(320);
        sellerPanel.setMinWidth(260);

        return split;
    }
}
