package com.osdl.hotel.model;

public enum SidebarOption {
    MAKE_BOOKING("Make a Booking"),
    MANAGE_BOOKING("Manage Booking"),
    CHECK_IN("Check In"),
    CHECK_OUT("Check Out"),
    MANAGE_INVENTORY("Manage Inventory"),
    MANAGE_EXTRA_SERVICES("Manage Extra Services"),
    DASHBOARD("Dashboard");

    private final String displayName;

    SidebarOption(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
