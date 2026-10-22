package in.brillianceschool.portal.model;

public enum UserRole {
    ADMIN,
    STAFF,
    STUDENT,
    ROLE_ADMIN,
    ROLE_STAFF,
    ROLE_STUDENT;

    public UserRole normalize() {
        return switch (this) {
            case ADMIN, ROLE_ADMIN -> ADMIN;
            case STAFF, ROLE_STAFF -> STAFF;
            case STUDENT, ROLE_STUDENT -> STUDENT;
        };
    }

    public String toDatabaseValue() {
        return "ROLE_" + normalize().name();
    }

    public boolean isAdmin() {
        return normalize() == ADMIN;
    }

    public boolean isStaff() {
        return normalize() == STAFF;
    }

    public boolean isStudent() {
        return normalize() == STUDENT;
    }
}