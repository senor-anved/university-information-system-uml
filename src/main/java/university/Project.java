package university;

import university.uml.UmlIgnore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Проект с названием и известными заранее датами начала и окончания.
 */
public class Project {

    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private ProjectStatus status;

    @UmlIgnore
    private final List<ProjectParticipation> participations = new ArrayList<>();

    public Project(String name, LocalDate startDate, LocalDate endDate) {
        this.name = requireText(name, "name");
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        this.endDate = Objects.requireNonNull(endDate, "endDate");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Дата окончания не может быть раньше даты начала");
        }
        this.status = ProjectStatus.PLANNED;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == ProjectStatus.ACTIVE;
    }

    /** Перевести проект из PLANNED в ACTIVE. */
    public void start() {
        if (status != ProjectStatus.PLANNED) {
            throw new IllegalStateException(
                    "Запустить можно только проект в состоянии PLANNED, текущее состояние: " + status);
        }
        status = ProjectStatus.ACTIVE;
    }

    /** Перевести проект из ACTIVE в COMPLETED. */
    public void complete() {
        if (status != ProjectStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Завершить можно только проект в состоянии ACTIVE, текущее состояние: " + status);
        }
        status = ProjectStatus.COMPLETED;
    }

    public void addParticipation(ProjectParticipation participation) {
        Objects.requireNonNull(participation, "participation");
        if (participation.getProject() != this) {
            throw new IllegalArgumentException("Участие относится к другому проекту");
        }
        if (participations.contains(participation)) {
            throw new IllegalStateException("Участие уже зарегистрировано у проекта");
        }
        participations.add(participation);
    }

    public List<ProjectParticipation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public int getTotalHours() {
        return participations.stream().mapToInt(ProjectParticipation::getHours).sum();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "Проект{название='" + name + "', период=" + startDate + ".." + endDate
                + ", статус=" + status + ", часов=" + getTotalHours() + "}";
    }
}
