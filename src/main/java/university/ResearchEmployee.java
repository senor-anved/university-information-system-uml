package university;

import university.uml.UmlAssociation;
import university.uml.UmlIgnore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Научный сотрудник. Прикреплён по крайней мере к одной кафедре
 * и может участвовать в проектах с указанием количества часов.
 */
public class ResearchEmployee extends Employee {

    private String researchArea;

    @UmlAssociation(
            kind = UmlAssociation.Kind.ASSOCIATION,
            role = "institutes",
            multiplicity = "0..*",
            targetMultiplicity = "1..*"
    )
    private final List<Institute> institutes = new ArrayList<>();

    @UmlIgnore
    private final List<ProjectParticipation> participations = new ArrayList<>();

    public ResearchEmployee(String socialSecurityNumber,
                            String name,
                            String email,
                            String researchArea,
                            Institute institute) {
        super(socialSecurityNumber, name, email);
        this.researchArea = requireText(researchArea, "researchArea");
        attachToInstitute(Objects.requireNonNull(institute, "institute"));
    }

    public String getResearchArea() {
        return researchArea;
    }

    public void setResearchArea(String researchArea) {
        this.researchArea = requireText(researchArea, "researchArea");
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    /** Закрепить сотрудника за кафедрой (связь поддерживается с обеих сторон). */
    public void attachToInstitute(Institute institute) {
        Objects.requireNonNull(institute, "institute");
        if (institutes.contains(institute)) {
            return;
        }
        institutes.add(institute);
        institute.registerResearcher(this);
    }

    /** Открепить сотрудника от кафедры, если останется хотя бы одна кафедра. */
    public void detachFromInstitute(Institute institute) {
        if (institutes.size() <= 1) {
            throw new IllegalStateException(
                    "Научный сотрудник должен быть прикреплён хотя бы к одной кафедре");
        }
        if (institutes.remove(institute)) {
            institute.unregisterResearcher(this);
        }
    }

    /**
     * Создать участие в проекте и зарегистрировать его у сотрудника и проекта.
     */
    public ProjectParticipation joinProject(Project project, int hours) {
        Objects.requireNonNull(project, "project");
        boolean alreadyParticipates = participations.stream()
                .anyMatch(participation -> participation.getProject().equals(project));
        if (alreadyParticipates) {
            throw new IllegalStateException(
                    "Сотрудник уже назначен на проект " + project.getName());
        }
        ProjectParticipation participation = new ProjectParticipation(this, project, hours);
        addParticipation(participation);
        project.addParticipation(participation);
        return participation;
    }

    public void addParticipation(ProjectParticipation participation) {
        Objects.requireNonNull(participation, "participation");
        if (participation.getEmployee() != this) {
            throw new IllegalArgumentException("Участие относится к другому сотруднику");
        }
        if (participations.contains(participation)) {
            throw new IllegalStateException("Участие уже зарегистрировано у сотрудника");
        }
        participations.add(participation);
    }

    public List<ProjectParticipation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public List<Project> getProjects() {
        return participations.stream().map(ProjectParticipation::getProject).toList();
    }

    public int getTotalProjectHours() {
        return participations.stream().mapToInt(ProjectParticipation::getHours).sum();
    }

    @Override
    public String getRole() {
        return "Научный сотрудник";
    }
}
