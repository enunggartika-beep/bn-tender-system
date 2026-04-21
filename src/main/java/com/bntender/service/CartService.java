package com.bntender.service;

import com.bntender.model.CartItem;
import com.bntender.model.Offer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the buyer's shopping cart.
 * Notifies registered change listeners on every modification.
 */
public class CartService {

    private final List<CartItem> items = new ArrayList<>();
    private final List<Runnable> changeListeners = new ArrayList<>();

    /** Add an offer to the cart. If already present, increments quantity. */
    public void addItem(Offer offer, int qty) {
        for (CartItem existing : items) {
            if (existing.getOffer() == offer) {
                existing.setQty(existing.getQty() + qty);
                notifyListeners();
                return;
            }
        }
        items.add(new CartItem(offer, qty));
        notifyListeners();
    }

    /** Remove a cart item. */
    public void removeItem(CartItem item) {
        items.remove(item);
        notifyListeners();
    }

    /** Clear all items from cart. */
    public void clear() {
        items.clear();
        notifyListeners();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** Calculate total price across all cart items. */
    public long getTotal() {
        return items.stream().mapToLong(CartItem::getSubtotal).sum();
    }

    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    private void notifyListeners() {
        changeListeners.forEach(Runnable::run);
    }
}
