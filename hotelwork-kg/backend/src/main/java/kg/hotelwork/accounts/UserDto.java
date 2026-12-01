package kg.hotelwork.accounts;

public record UserDto(Long id, String email, String fullName, Role role, Long departmentId, boolean active) {
    public static UserDto of(User u) {
        return new UserDto(u.getId(), u.getEmail(), u.getFullName(), u.getRole(), u.getDepartmentId(), u.isActive());
    }
}
