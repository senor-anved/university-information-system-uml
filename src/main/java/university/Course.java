package university;

import university.uml.UmlIgnore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Учебный курс с уникальным номером и недельной длительностью.
 */
public class Course {

    private final String courseId;
    private final String name;
    private final int weeklyDuration;

    @UmlIgnore
    private final List<Lecturer> lecturers = new ArrayList<>();

    public Course(String courseId, String name, int weeklyDuration) {
        this.courseId = requireText(courseId, "courseId");
        this.name = requireText(name, "name");
        if (weeklyDuration <= 0) {
            throw new IllegalArgumentException("Недельная длительность должна быть положительной");
        }
        this.weeklyDuration = weeklyDuration;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getName() {
        return name;
    }

    public int getWeeklyDuration() {
        return weeklyDuration;
    }

    void registerLecturer(Lecturer lecturer) {
        Objects.requireNonNull(lecturer, "lecturer");
        if (!lecturers.contains(lecturer)) {
            lecturers.add(lecturer);
        }
    }

    public List<Lecturer> getLecturers() {
        return Collections.unmodifiableList(lecturers);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Курс{" + courseId + ", '" + name + "', " + weeklyDuration + " ч/нед}";
    }
}
