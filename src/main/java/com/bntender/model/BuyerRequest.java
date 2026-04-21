package com.bntender.model;

import java.util.List;

/**
 * Represents a buyer's full tender request.
 */
public class BuyerRequest {
    private final String rawInput;
    private final List<ParsedItem> items;
    private String deliveryAddress;

    public BuyerRequest(String rawInput, List<ParsedItem> items) {
        this.rawInput = rawInput;
        this.items = items;
        this.deliveryAddress = "";
    }

    public String getRawInput() { return rawInput; }
    public List<ParsedItem> getItems() { return items; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}
