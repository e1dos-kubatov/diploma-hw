package kg.hotelwork.accounts;

/** Authenticated principal extracted from the JWT. hotelId is the tenant key. */
public record AuthUser(Long id, Long hotelId, Role role, String email) {}
