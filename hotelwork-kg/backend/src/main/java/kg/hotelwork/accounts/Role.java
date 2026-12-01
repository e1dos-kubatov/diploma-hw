package kg.hotelwork.accounts;

public enum Role {
    SUPER_ADMIN, OWNER, ADMIN, HOUSEKEEPING_MANAGER, HOUSEKEEPER, TECH_MANAGER, TECHNICIAN;

    /** Managers see all hotel data and can create tasks; the rest only see their own tasks. */
    public boolean isManager() {
        return this == SUPER_ADMIN || this == OWNER || this == ADMIN
                || this == HOUSEKEEPING_MANAGER || this == TECH_MANAGER;
    }
}
