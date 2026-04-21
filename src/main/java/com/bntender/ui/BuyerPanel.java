package com.bntender.ui;

import com.bntender.model.CartItem;
import com.bntender.model.ParsedItem;
import com.bntender.service.CartService;
import com.bntender.service.InputParserService;
import com.bntender.service.OrderHistoryService;
import com.bntender.service.TenderService;
import com.bntender.utils.CurrencyFormatter;
import com.bntender.model.Order;
import com.bntender.model.BuyerRequest;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;

/**
 * Left panel: Chat-style buyer interface with cart, address, and checkout.
 */
public class BuyerPanel extends BorderPane {

    private final InputParserService parserService;
    private final CartService cartService;
    private final TenderService tenderService;
    private final OrderHistoryService historyService;

    // Chat area
    private VBox chatMessages;
    private ScrollPane chatScrollPane;

    // Input
    private TextField inputField;

    // Cart
    private VBox cartItemsBox;
    private Label totalLabel;
    private TextField addressField;

    public BuyerPanel(InputParserService parserService, CartService cartService, TenderService tenderService, OrderHistoryService historyService) {
        this.parserService = parserService;
        this.cartService = cartService;
        this.tenderService = tenderService;
        this.historyService = historyService;
        buildUI();
        cartService.addChangeListener(this::updateCartDisplay);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Build
    // ─────────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setStyle("-fx-background-color: #F8FAFB;");

        setTop(buildHeader());
        setCenter(buildChatArea());
        setBottom(buildBottomArea());

        addSystemMessage(
            "👑 Selamat datang di BN Tender System!\n\n"
            + "Ketik pesanan Anda lalu tekan Kirim.\n\n"
            + "Contoh:\n  nasi goreng 2 es teh 1\n  fruit tea 3 hot tea 2"
        );
    }

    private VBox buildHeader() {
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.getStyleClass().add("panel-header-buyer");

        Label title = new Label("🛒 Buyer Panel");
        title.getStyleClass().add("panel-title");

        Label subtitle = new Label("Post your tender request");
        subtitle.getStyleClass().add("panel-subtitle");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private ScrollPane buildChatArea() {
        chatMessages = new VBox(8);
        chatMessages.setPadding(new Insets(12, 8, 12, 8));

        chatScrollPane = new ScrollPane(chatMessages);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.getStyleClass().add("scroll-pane");
        chatScrollPane.setStyle("-fx-background-color: #F8FAFB;");
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        // Auto-scroll to bottom on new messages
        chatMessages.heightProperty().addListener((obs, o, n) ->
            chatScrollPane.setVvalue(1.0));

        return chatScrollPane;
    }

    private VBox buildBottomArea() {
        VBox bottom = new VBox(0);
        bottom.getStyleClass().add("bottom-bar");

        // ── Input row ─────────────────────────────────────────────────────
        HBox inputRow = new HBox(8);
        inputRow.setPadding(new Insets(10, 12, 10, 12));
        inputRow.setAlignment(Pos.CENTER);

        inputField = new TextField();
        inputField.setPromptText("Ketik pesanan... (cth: nasi goreng 2 es teh 1)");
        inputField.getStyleClass().add("input-field");
        inputField.setOnAction(e -> handleSend());
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendBtn = new Button("Kirim ➤");
        sendBtn.getStyleClass().add("send-button");
        sendBtn.setOnAction(e -> handleSend());

        inputRow.getChildren().addAll(inputField, sendBtn);

        // ── Cart section ──────────────────────────────────────────────────
        VBox cartSection = buildCartSection();

        bottom.getChildren().addAll(inputRow, new Separator(), cartSection);
        return bottom;
    }

    private VBox buildCartSection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(12, 12, 12, 12));

        // Cart header
        HBox cartHeader = new HBox();
        cartHeader.setAlignment(Pos.CENTER_LEFT);

        Label cartTitle = new Label("🛒 Keranjang");
        cartTitle.getStyleClass().add("cart-title");
        HBox.setHgrow(cartTitle, Priority.ALWAYS);

        Button clearBtn = new Button("Kosongkan");
        clearBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #EF5350;"
            + "-fx-cursor: hand; -fx-font-size: 11px; -fx-padding: 0;");
        clearBtn.setOnAction(e -> cartService.clear());

        cartHeader.getChildren().addAll(cartTitle, clearBtn);

        // Cart items scroll
        cartItemsBox = new VBox(4);
        Label emptyHint = new Label("Keranjang masih kosong");
        emptyHint.setStyle("-fx-text-fill: #B0BEC5; -fx-font-size: 12px; -fx-font-style: italic;");
        cartItemsBox.getChildren().add(emptyHint);

        ScrollPane cartScroll = new ScrollPane(cartItemsBox);
        cartScroll.setFitToWidth(true);
        cartScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cartScroll.setPrefHeight(105);
        cartScroll.getStyleClass().add("scroll-pane");
        cartScroll.setStyle("-fx-background-color: transparent;");

        // Address
        Label addrHint = new Label("📍 Alamat Pengiriman");
        addrHint.setStyle("-fx-font-size: 12px; -fx-text-fill: #546E7A; -fx-font-weight: bold;");
        addressField = new TextField();
        addressField.setPromptText("Masukkan alamat pengiriman Anda...");
        addressField.getStyleClass().add("address-field");

        // Total row
        HBox totalRow = new HBox(4);
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label totalKey = new Label("Total: ");
        totalKey.setStyle("-fx-font-size: 14px; -fx-text-fill: #546E7A;");
        totalLabel = new Label("Rp0");
        totalLabel.getStyleClass().add("total-label");
        HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);
        totalRow.getChildren().addAll(totalKey, spacer, totalLabel);

        // Checkout
        Button checkoutBtn = new Button("✅ Checkout Sekarang");
        checkoutBtn.getStyleClass().add("checkout-btn");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setOnAction(e -> handleCheckout());

        section.getChildren().addAll(
            cartHeader, cartScroll,
            addrHint, addressField,
            new Separator(), totalRow, checkoutBtn
        );
        return section;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Event Handlers
    // ─────────────────────────────────────────────────────────────────────────

    private void handleSend() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        addBuyerMessage(text);
        inputField.clear();

        List<ParsedItem> items = parserService.parse(text);
        if (items.isEmpty()) {
            addSystemMessage(
                "⚠️ Format tidak dikenali.\n\n"
                + "Gunakan format:\n  [nama produk] [jumlah]\n\n"
                + "Contoh:\n  nasi goreng 2 es teh 1"
            );
            return;
        }

        // Build parsed order preview
        StringBuilder preview = new StringBuilder("✅ Pesanan diterima!\n\n");
        for (ParsedItem item : items) {
            preview.append("• ").append(capitalize(item.getName()))
                   .append(" × ").append(item.getQty()).append("\n");
        }
        preview.append("\n⏳ Tender dibuka! Silakan tunggu penjual memberikan penawaran di panel kanan...");
        addSystemMessage(preview.toString());

        tenderService.startNewTender(items);
    }

    private void handleCheckout() {
        if (cartService.getItems().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Tambahkan item ke keranjang terlebih dahulu.",
                ButtonType.OK).showAndWait();
            return;
        }
        String addr = addressField.getText().trim();
        if (addr.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Masukkan alamat pengiriman Anda.",
                ButtonType.OK).showAndWait();
            return;
        }

        // Build order summary
        StringBuilder sb = new StringBuilder("🎉 Pesanan berhasil dicheckout!\n\n");
        for (CartItem item : cartService.getItems()) {
            sb.append("• ").append(capitalize(item.getOffer().getProductName()))
              .append(" × ").append(item.getQty())
              .append(" = ").append(CurrencyFormatter.format(item.getSubtotal())).append("\n");
        }
        sb.append("\n💰 Total: ").append(CurrencyFormatter.format(cartService.getTotal()));
        sb.append("\n📍 Dikirim ke: ").append(addr);
        sb.append("\n\nTender ditutup. Riwayat tersedia di menu atas.");

        addSystemMessage(sb.toString());
        
        // Save to history
        BuyerRequest br = new BuyerRequest("Manual Tender", tenderService.getActiveRequest());
        br.setDeliveryAddress(addr);
        Order finalized = new Order(br, List.copyOf(cartService.getItems()));
        historyService.archiveOrder(finalized);
        
        tenderService.clearTender(); // Reset tender session
        cartService.clear();
        addressField.clear();

        Alert done = new Alert(Alert.AlertType.INFORMATION);
        done.setTitle("Order Berhasil! 🎉");
        done.setHeaderText("Pesanan Anda telah ditempatkan!");
        done.setContentText("Tender telah ditutup dan pembelian disimpan ke riwayat.\nSelamat berbelanja!");
        done.showAndWait();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Cart Display
    // ─────────────────────────────────────────────────────────────────────────

    private void updateCartDisplay() {
        cartItemsBox.getChildren().clear();
        List<CartItem> items = cartService.getItems();

        if (items.isEmpty()) {
            Label empty = new Label("Keranjang masih kosong");
            empty.setStyle("-fx-text-fill: #B0BEC5; -fx-font-size: 12px; -fx-font-style: italic;");
            cartItemsBox.getChildren().add(empty);
        } else {
            for (CartItem item : items) {
                cartItemsBox.getChildren().add(buildCartRow(item));
            }
        }
        totalLabel.setText(CurrencyFormatter.format(cartService.getTotal()));
    }

    private HBox buildCartRow(CartItem item) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(capitalize(item.getOffer().getProductName()) + " ×" + item.getQty());
        name.getStyleClass().add("cart-item-name");
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);

        Label price = new Label(CurrencyFormatter.format(item.getSubtotal()));
        price.getStyleClass().add("cart-item-price");

        Button remove = new Button("✕");
        remove.getStyleClass().add("remove-btn");
        remove.setOnAction(e -> cartService.removeItem(item));

        row.getChildren().addAll(name, price, remove);
        return row;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Chat helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void addBuyerMessage(String text) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(240);
        bubble.getStyleClass().add("chat-bubble-buyer");

        HBox wrapper = new HBox(bubble);
        wrapper.setAlignment(Pos.CENTER_RIGHT);
        wrapper.setPadding(new Insets(2, 8, 2, 48));
        fadeIn(wrapper);
        chatMessages.getChildren().add(wrapper);
    }

    private void addSystemMessage(String text) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(240);
        bubble.getStyleClass().add("chat-bubble-system");

        HBox wrapper = new HBox(bubble);
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(2, 48, 2, 8));
        fadeIn(wrapper);
        chatMessages.getChildren().add(wrapper);
    }

    private void fadeIn(Node node) {
        node.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(280), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
