package com.osdl.hotel.service;

import java.util.EnumSet;
import java.util.Set;

import com.osdl.hotel.model.SidebarOption;
import com.osdl.hotel.model.UserRole;

public class NavigationService {

    public String getScreenTitle(SidebarOption option) {
        return option.getDisplayName();
    }

    public Set<SidebarOption> getAccessibleOptions(UserRole role) {
        if (role == null) {
            return EnumSet.noneOf(SidebarOption.class);
        }

        if (role == UserRole.ADMIN) {
            return EnumSet.allOf(SidebarOption.class);
        }

        EnumSet<SidebarOption> accessible = EnumSet.allOf(SidebarOption.class);
        accessible.remove(SidebarOption.DASHBOARD);
        accessible.remove(SidebarOption.MANAGE_INVENTORY);
        accessible.remove(SidebarOption.MANAGE_RECEPTIONISTS);
        return accessible;
    }

    public boolean canAccess(SidebarOption option, UserRole role) {
        return getAccessibleOptions(role).contains(option);
    }

    public SidebarOption getDefaultOption(UserRole role) {
        if (role == UserRole.ADMIN) {
            return SidebarOption.DASHBOARD;
        }

        if (role == UserRole.RECEPTIONIST) {
            return SidebarOption.MAKE_BOOKING;
        }

        return null;
    }
}
