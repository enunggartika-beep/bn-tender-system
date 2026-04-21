package com.bntender.model;

/**
 * Represents a single parsed item from buyer input.
 * e.g. "nasi goreng 2" → ParsedItem("nasi goreng", 2)
 */
public class ParsedItem {
    private String name;
    private int qty;

    public ParsedItem(String name, int qty) {
        this.name = name;
        this.qty = qty;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    @Override
    public String toString() {
        return name + " ×" + qty;
    }
}
