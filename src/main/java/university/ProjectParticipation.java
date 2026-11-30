package university;

import university.uml.UmlAssociationClass;
import university.uml.UmlIgnore;

import java.util.Objects;

/**
 * Ассоциативный класс: участие научного сотрудника в проекте
 * с указанием количества часов.
 */
@UmlAssociationClass(left = ResearchEmployee.class, right = Project.class,
        leftMultiplicity = "0..*", rightMultiplicity = "0..*", role = "participates")
public class ProjectParticipation {

    @UmlIgnore
    private final ResearchEmployee employee;

    @UmlIgnore
    private final Project project;

    private int hours;

    public ProjectParticipation(ResearchEmployee employee, Project project, int hours) {
        this.employee = Objects.requireNonNull(employee, "employee");
        this.project = Objects.requireNonNull(project, "project");
        setHours(hours);
    }

    public ResearchEmployee getEmployee() {
        return employee;
    }

    public Project getProject() {
        return project;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Количество часов должно быть положительным");
        }
        this.hours = hours;
    }

    @Override
    public String toString() {
        return employee.getName() + " / " + project.getName() + ": " + hours + " ч";
    }
}
