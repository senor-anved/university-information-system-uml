package university;

import university.uml.UmlAssociation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Факультет. Состоит из кафедр, во главе стоит декан — сотрудник университета.
 */
public class Faculty {

    private final String name;

    @UmlAssociation(
            kind = UmlAssociation.Kind.ASSOCIATION,
            role = "dean",
            multiplicity = "0..1",
            targetMultiplicity = "1"
    )
    private Employee dean;

    @UmlAssociation(
            kind = UmlAssociation.Kind.COMPOSITION,
            role = "institutes",
            multiplicity = "1",
            targetMultiplicity = "1..*"
    )
    private final List<Institute> institutes = new ArrayList<>();

    /**
     * @param firstInstituteName    название первой кафедры (кафедр не может быть меньше одной)
     * @param firstInstituteAddress адрес первой кафедры
     */
    public Faculty(String name,
                   Employee dean,
                   String firstInstituteName,
                   String firstInstituteAddress) {
        this.name = requireText(name, "name");
        appointDean(dean);
        addInstitute(firstInstituteName, firstInstituteAddress);
    }

    public String getName() {
        return name;
    }

    public Employee getDean() {
        return dean;
    }

    /** Назначить (или заменить) декана факультета. */
    public void appointDean(Employee dean) {
        this.dean = Objects.requireNonNull(dean, "dean");
    }

    /** Создать кафедру в составе факультета. */
    public Institute addInstitute(String name, String address) {
        Institute institute = new Institute(this, name, address);
        institutes.add(institute);
        return institute;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Факультет{название='" + name + "', декан='" + dean.getName()
                + "', кафедр=" + institutes.size() + "}";
    }
}
