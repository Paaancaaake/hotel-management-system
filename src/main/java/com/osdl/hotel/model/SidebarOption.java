package com.osdl.hotel.model;

public enum SidebarOption {
    MAKE_BOOKING("Make a Booking"),
    MANAGE_BOOKING("Manage Booking"),
    CHECK_IN("Check In"),
    CHECK_OUT("Check Out"),
    MANAGE_RECEPTIONISTS("Manage Employees"),
    MANAGE_INVENTORY("Manage Inventory"),
    DASHBOARD("Dashboard"),
    LOGOUT("Logout");

    private final String displayName;

    SidebarOption(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
