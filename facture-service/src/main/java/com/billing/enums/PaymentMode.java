package com.billing.enums;

public enum PaymentMode {
    CASH("Espèces"),
    CARD("Carte bancaire"),
    CHECK("Chèque"),
    TRANSFER("Virement"),
    INSURANCE("Assurance");

    private final String displayName;

    PaymentMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}