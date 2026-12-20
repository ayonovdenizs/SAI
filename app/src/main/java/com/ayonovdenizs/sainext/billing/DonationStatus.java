package com.ayonovdenizs.sainext.billing;

public enum DonationStatus {
    UNKNOWN, PENDING, DONATED, NOT_DONATED, NOT_AVAILABLE;

    public boolean unlocksThemes() {
        return this == DONATED;
    }
}
