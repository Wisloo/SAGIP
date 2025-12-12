public enum UserRole {
    ADMIN,
    USER,
    NONE;  // for logged out state
    
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}