package in.brillianceschool.portal.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Locale;

@Converter(autoApply = false)
public class UserRoleConverter implements AttributeConverter<UserRole, String> {

    @Override
    public String convertToDatabaseColumn(UserRole role) {
        if (role == null) {
            return "ROLE_STUDENT";
        }
        return role.toDatabaseValue();
    }

    @Override
    public UserRole convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return UserRole.STUDENT;
        }
        String normalized = dbData.trim().toUpperCase(Locale.ROOT);
        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring("ROLE_".length());
        }
        return switch (normalized) {
            case "ADMIN", "PRINCIPAL", "OFFICE" -> UserRole.ADMIN;
            case "STAFF", "TEACHER" -> UserRole.STAFF;
            default -> UserRole.STUDENT;
        };
    }
}