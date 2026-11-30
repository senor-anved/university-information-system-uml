package university;

import university.uml.UmlAssociation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Преподаватель — научный сотрудник, который ведёт учебные курсы.
 */
public class Lecturer extends ResearchEmployee {

    @UmlAssociation(
            kind = UmlAssociation.Kind.ASSOCIATION,
            role = "courses",
            multiplicity = "0..*",
            targetMultiplicity = "0..*"
    )
    private final List<Course> courses = new ArrayList<>();

    public Lecturer(String socialSecurityNumber,
                    String name,
                    String email,
                    String researchArea,
                    Institute institute) {
        super(socialSecurityNumber, name, email, researchArea, institute);
    }

    /** Назначить преподавателя на курс (связь поддерживается с обеих сторон). */
    public void assignCourse(Course course) {
        Objects.requireNonNull(course, "course");
        if (courses.contains(course)) {
            return;
        }
        courses.add(course);
        course.registerLecturer(this);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /** Суммарная недельная аудиторная нагрузка. */
    public int getWeeklyTeachingHours() {
        return courses.stream().mapToInt(Course::getWeeklyDuration).sum();
    }

    @Override
    public String getRole() {
        return "Преподаватель";
    }
}
