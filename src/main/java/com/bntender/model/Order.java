package com.bntender.model;

import java.util.List;

/**
 * A finalized order placed by the buyer.
 */
public class Order {
    private final BuyerRequest buyerRequest;
    private final List<CartItem> cartItems;
    private final long totalPrice;

    public Order(BuyerRequest buyerRequest, List<CartItem> cartItems) {
        this.buyerRequest = buyerRequest;
        this.cartItems = cartItems;
        this.totalPrice = cartItems.stream().mapToLong(CartItem::getSubtotal).sum();
    }

    public BuyerRequest getBuyerRequest() { return buyerRequest; }
    public List<CartItem> getCartItems() { return cartItems; }
    public long getTotalPrice() { return totalPrice; }
}
