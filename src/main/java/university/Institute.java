package university;

import university.uml.UmlIgnore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Кафедра. Входит в состав ровно одного факультета.
 */
public class Institute {

    private final String name;
    private final String address;
    private final Faculty faculty;

    @UmlIgnore
    private final List<ResearchEmployee> researchers = new ArrayList<>();

    Institute(Faculty faculty, String name, String address) {
        this.faculty = Objects.requireNonNull(faculty, "faculty");
        this.name = requireText(name, "name");
        this.address = requireText(address, "address");
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Faculty getFaculty() {
        return faculty;
    }

    void registerResearcher(ResearchEmployee researcher) {
        Objects.requireNonNull(researcher, "researcher");
        if (!researchers.contains(researcher)) {
            researchers.add(researcher);
        }
    }

    void unregisterResearcher(ResearchEmployee researcher) {
        researchers.remove(researcher);
    }

    public List<ResearchEmployee> getResearchers() {
        return Collections.unmodifiableList(researchers);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Кафедра{название='" + name + "', адрес='" + address
                + "', факультет='" + faculty.getName() + "'}";
    }
}
