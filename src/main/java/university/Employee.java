package university;

import java.util.Objects;

/**
 * Сотрудник университета. Общий предок научного и административного персонала.
 */
public abstract class Employee {

    private final String socialSecurityNumber;
    private String name;
    private String email;

    protected Employee(String socialSecurityNumber, String name, String email) {
        this.socialSecurityNumber = requireText(socialSecurityNumber, "socialSecurityNumber");
        this.name = requireText(name, "name");
        setEmail(email);
    }

    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String value = requireText(email, "email");
        if (!value.contains("@") || value.startsWith("@") || value.endsWith("@")) {
            throw new IllegalArgumentException("Некорректный e-mail: " + value);
        }
        this.email = value;
    }

    /** Роль сотрудника в терминах предметной области. */
    public abstract String getRole();

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Employee employee)) {
            return false;
        }
        return socialSecurityNumber.equals(employee.socialSecurityNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(socialSecurityNumber);
    }

    @Override
    public String toString() {
        return getRole() + "{SSN='" + socialSecurityNumber + "', имя='" + name + "', e-mail='" + email + "'}";
    }
}
