package com.osdl.hotel.service;

import com.osdl.hotel.model.SidebarOption;

public class NavigationService {

    public String getScreenTitle(SidebarOption option) {
        return option.getDisplayName();
    }
}
