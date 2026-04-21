package com.bntender.service;

import com.bntender.model.ParsedItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses free-text buyer input into structured ParsedItem list.
 *
 * Input:  "nasi goreng 2 es teh 1"
 * Output: [ParsedItem("nasi goreng", 2), ParsedItem("es teh", 1)]
 *
 * Strategy: Scan tokens left-to-right.
 * When a numeric token is found, it becomes the quantity for
 * all preceding word tokens buffered so far.
 */
public class InputParserService {

    public List<ParsedItem> parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String[] tokens = input.trim().toLowerCase().split("\\s+");
        List<ParsedItem> result = new ArrayList<>();
        List<String> wordBuffer = new ArrayList<>();

        for (String token : tokens) {
            if (isNumeric(token)) {
                if (!wordBuffer.isEmpty()) {
                    String name = String.join(" ", wordBuffer);
                    int qty = Math.max(1, Integer.parseInt(token));
                    result.add(new ParsedItem(name, qty));
                    wordBuffer.clear();
                }
                // Ignore leading/orphan numbers
            } else {
                wordBuffer.add(token);
            }
        }

        // Trailing item without an explicit quantity → qty = 1
        if (!wordBuffer.isEmpty()) {
            result.add(new ParsedItem(String.join(" ", wordBuffer), 1));
        }

        return result;
    }

    private boolean isNumeric(String token) {
        return token.matches("\\d+");
    }
}
