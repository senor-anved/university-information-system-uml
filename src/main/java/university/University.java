package university;

import university.uml.UmlAssociation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Университетская информационная система: корневой агрегат предметной области.
 *
 * <p>Класс хранит факультеты, сотрудников, проекты и курсы и реализует
 * прецеденты использования, связанные с управлением этими сущностями.</p>
 */
public class University {

    private final String name;
    private int numberOfEmployees;

    @UmlAssociation(
            kind = UmlAssociation.Kind.COMPOSITION,
            role = "faculties",
            multiplicity = "1",
            targetMultiplicity = "1..*"
    )
    private final List<Faculty> faculties = new ArrayList<>();

    @UmlAssociation(
            kind = UmlAssociation.Kind.ASSOCIATION,
            role = "employees",
            multiplicity = "1",
            targetMultiplicity = "0..*"
    )
    private final List<Employee> employees = new ArrayList<>();

    @UmlAssociation(
            kind = UmlAssociation.Kind.AGGREGATION,
            role = "projects",
            multiplicity = "1",
            targetMultiplicity = "0..*"
    )
    private final List<Project> projects = new ArrayList<>();

    @UmlAssociation(
            kind = UmlAssociation.Kind.AGGREGATION,
            role = "courses",
            multiplicity = "1",
            targetMultiplicity = "0..*"
    )
    private final List<Course> courses = new ArrayList<>();

    public University(String name) {
        this.name = requireText(name, "name");
    }

    public String getName() {
        return name;
    }

    public int getNumberOfEmployees() {
        return numberOfEmployees;
    }

    // ------------------------------------------------------------------
    // Прецеденты использования: структура университета
    // ------------------------------------------------------------------

    /**
     * Сформировать факультет. Факультет сразу получает декана и первую кафедру,
     * поэтому инварианты «1 декан» и «1..* кафедр» выполняются с момента создания.
     */
    public Faculty createFaculty(String name,
                                 Employee dean,
                                 String firstInstituteName,
                                 String firstInstituteAddress) {
        requireEmployed(dean);
        ensureDeanNotAssignedElsewhere(dean, null);
        Faculty faculty = new Faculty(name, dean, firstInstituteName, firstInstituteAddress);
        faculties.add(faculty);
        return faculty;
    }

    /** Создать дополнительную кафедру в составе факультета. */
    public Institute createInstitute(Faculty faculty, String name, String address) {
        requireFaculty(faculty);
        return faculty.addInstitute(name, address);
    }

    /** Назначить или заменить декана факультета. */
    public void appointDean(Faculty faculty, Employee dean) {
        requireFaculty(faculty);
        requireEmployed(dean);
        ensureDeanNotAssignedElsewhere(dean, faculty);
        faculty.appointDean(dean);
    }

    // ------------------------------------------------------------------
    // Прецеденты использования: сотрудники
    // ------------------------------------------------------------------

    /** Принять сотрудника на работу. */
    public void hireEmployee(Employee employee) {
        Objects.requireNonNull(employee, "employee");
        if (findEmployeeBySsn(employee.getSocialSecurityNumber()).isPresent()) {
            throw new IllegalStateException(
                    "Сотрудник с SSN " + employee.getSocialSecurityNumber() + " уже существует");
        }
        if (employee instanceof ResearchEmployee researchEmployee) {
            for (Institute institute : researchEmployee.getInstitutes()) {
                if (!isInstituteOfUniversity(institute)) {
                    throw new IllegalArgumentException(
                            "Кафедра " + institute.getName() + " не принадлежит университету");
                }
            }
        }
        employees.add(employee);
        numberOfEmployees = employees.size();
    }

    /** Закрепить научного сотрудника за кафедрой. */
    public void assignResearchEmployeeToInstitute(ResearchEmployee employee, Institute institute) {
        requireResearchEmployee(employee);
        requireInstitute(institute);
        employee.attachToInstitute(institute);
    }

    // ------------------------------------------------------------------
    // Прецеденты использования: проекты
    // ------------------------------------------------------------------

    public Project createProject(String name, LocalDate startDate, LocalDate endDate) {
        Project project = new Project(name, startDate, endDate);
        projects.add(project);
        return project;
    }

    /** Назначить научного сотрудника на проект на указанное число часов. */
    public ProjectParticipation assignResearchEmployeeToProject(ResearchEmployee employee,
                                                                Project project,
                                                                int hours) {
        requireResearchEmployee(employee);
        requireProject(project);
        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new IllegalStateException("Нельзя назначить сотрудника на завершённый проект");
        }
        if (employee.getParticipations().stream()
                .anyMatch(participation -> participation.getProject().equals(project))) {
            throw new IllegalStateException("Сотрудник уже назначен на этот проект");
        }
        return employee.joinProject(project, hours);
    }

    /** Запустить проект (PLANNED -> ACTIVE). */
    public void startProject(Project project) {
        requireProject(project);
        project.start();
    }

    /** Завершить проект (ACTIVE -> COMPLETED). */
    public void completeProject(Project project) {
        requireProject(project);
        project.complete();
    }

    // ------------------------------------------------------------------
    // Прецеденты использования: учебные курсы
    // ------------------------------------------------------------------

    public Course createCourse(String courseId, String name, int weeklyDuration) {
        if (findCourseById(courseId).isPresent()) {
            throw new IllegalStateException("Курс с номером " + courseId + " уже существует");
        }
        Course course = new Course(courseId, name, weeklyDuration);
        courses.add(course);
        return course;
    }

    /** Назначить преподавателя на учебный курс. */
    public void assignLecturerToCourse(Lecturer lecturer, Course course) {
        requireLecturer(lecturer);
        requireCourse(course);
        lecturer.assignCourse(course);
    }

    // ------------------------------------------------------------------
    // Поиск
    // ------------------------------------------------------------------

    public Optional<Employee> findEmployeeBySsn(String socialSecurityNumber) {
        return employees.stream()
                .filter(employee -> employee.getSocialSecurityNumber().equals(socialSecurityNumber))
                .findFirst();
    }

    public Optional<ResearchEmployee> findResearchEmployeeBySsn(String socialSecurityNumber) {
        return employees.stream()
                .filter(ResearchEmployee.class::isInstance)
                .map(ResearchEmployee.class::cast)
                .filter(employee -> employee.getSocialSecurityNumber().equals(socialSecurityNumber))
                .findFirst();
    }

    public Optional<Faculty> findFacultyByName(String facultyName) {
        return faculties.stream()
                .filter(faculty -> faculty.getName().equals(facultyName))
                .findFirst();
    }

    public Optional<Institute> findInstituteByName(String instituteName) {
        return faculties.stream()
                .flatMap(faculty -> faculty.getInstitutes().stream())
                .filter(institute -> institute.getName().equals(instituteName))
                .findFirst();
    }

    public Optional<Project> findProjectByName(String projectName) {
        return projects.stream()
                .filter(project -> project.getName().equals(projectName))
                .findFirst();
    }

    public Optional<Course> findCourseById(String courseId) {
        return courses.stream()
                .filter(course -> course.getCourseId().equals(courseId))
                .findFirst();
    }

    // ------------------------------------------------------------------
    // Отчёты (реализация прецедентов просмотра)
    // ------------------------------------------------------------------

    public String getStaffReport() {
        long lecturers = employees.stream().filter(Lecturer.class::isInstance).count();
        long research = employees.stream().filter(ResearchEmployee.class::isInstance).count();
        long administrative = employees.size() - research;

        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЁТ ПО СОТРУДНИКАМ ===\n");
        report.append("Университет: ").append(name).append('\n');
        report.append("Всего сотрудников: ").append(numberOfEmployees).append('\n');
        report.append("  - научно-педагогический состав: ").append(research)
                .append(" (в т.ч. преподавателей: ").append(lecturers).append(")\n");
        report.append("  - административный персонал: ").append(administrative).append('\n');
        report.append("Факультеты:\n");
        for (Faculty faculty : faculties) {
            report.append("  * ").append(faculty.getName())
                    .append("; декан: ").append(faculty.getDean().getName())
                    .append("; кафедр: ").append(faculty.getInstitutes().size()).append('\n');
        }
        return report.toString();
    }

    public String getFacultyReport(Faculty faculty) {
        requireFaculty(faculty);
        Set<ResearchEmployee> staff = new LinkedHashSet<>();
        for (Institute institute : faculty.getInstitutes()) {
            staff.addAll(institute.getResearchers());
        }

        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЁТ ПО ФАКУЛЬТЕТУ ===\n");
        report.append("Факультет: ").append(faculty.getName()).append('\n');
        report.append("Декан: ").append(faculty.getDean().getName())
                .append(" (").append(faculty.getDean().getSocialSecurityNumber()).append(")\n");
        report.append("Кафедры:\n");
        for (Institute institute : faculty.getInstitutes()) {
            report.append("  * ").append(institute.getName())
                    .append("; адрес: ").append(institute.getAddress()).append('\n');
            report.append("    сотрудники: ");
            if (institute.getResearchers().isEmpty()) {
                report.append("нет");
            } else {
                report.append(String.join(", ",
                        institute.getResearchers().stream().map(Employee::getName).toList()));
            }
            report.append('\n');
        }
        report.append("Всего научно-педагогических сотрудников на факультете: ")
                .append(staff.size()).append('\n');
        return report.toString();
    }

    public String getEmployeeProfile(Employee employee) {
        requireEmployed(employee);
        StringBuilder report = new StringBuilder();
        report.append("=== ПРОФИЛЬ СОТРУДНИКА ===\n");
        report.append("ФИО: ").append(employee.getName()).append('\n');
        report.append("Тип: ").append(employee.getRole()).append('\n');
        report.append("SSN: ").append(employee.getSocialSecurityNumber()).append('\n');
        report.append("E-mail: ").append(employee.getEmail()).append('\n');

        if (employee instanceof ResearchEmployee researchEmployee) {
            report.append("Область исследований: ").append(researchEmployee.getResearchArea()).append('\n');
            report.append("Кафедры:\n");
            for (Institute institute : researchEmployee.getInstitutes()) {
                report.append("  * ").append(institute.getName())
                        .append(" (").append(institute.getFaculty().getName()).append(")\n");
            }
            report.append("Проекты:\n");
            if (researchEmployee.getParticipations().isEmpty()) {
                report.append("  нет\n");
            } else {
                for (ProjectParticipation participation : researchEmployee.getParticipations()) {
                    report.append("  * ").append(participation.getProject().getName())
                            .append(": ").append(participation.getHours()).append(" ч")
                            .append(" (статус ").append(participation.getProject().getStatus()).append(")\n");
                }
            }
            report.append("Итого часов в проектах: ")
                    .append(researchEmployee.getTotalProjectHours()).append('\n');
        }

        if (employee instanceof Lecturer lecturer) {
            report.append("Учебные курсы:\n");
            if (lecturer.getCourses().isEmpty()) {
                report.append("  нет\n");
            } else {
                for (Course course : lecturer.getCourses()) {
                    report.append("  * ").append(course.getCourseId()).append(' ')
                            .append(course.getName()).append(" (")
                            .append(course.getWeeklyDuration()).append(" ч/нед)\n");
                }
            }
            report.append("Недельная учебная нагрузка: ")
                    .append(lecturer.getWeeklyTeachingHours()).append(" ч\n");
        }
        return report.toString();
    }

    public String getProjectReport(Project project) {
        requireProject(project);
        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЁТ ПО ПРОЕКТУ ===\n");
        report.append("Проект: ").append(project.getName()).append('\n');
        report.append("Период: ").append(project.getStartDate())
                .append(" — ").append(project.getEndDate()).append('\n');
        report.append("Статус: ").append(project.getStatus()).append('\n');
        report.append("Участники:\n");
        if (project.getParticipations().isEmpty()) {
            report.append("  нет\n");
        } else {
            for (ProjectParticipation participation : project.getParticipations()) {
                report.append("  * ").append(participation.getEmployee().getName())
                        .append(": ").append(participation.getHours()).append(" ч\n");
            }
        }
        report.append("Итого часов: ").append(project.getTotalHours()).append('\n');
        return report.toString();
    }

    // ------------------------------------------------------------------
    // Инварианты предметной области
    // ------------------------------------------------------------------

    /**
     * Проверка согласованности модели. Вызывается после загрузки демонстрационных
     * данных и может вызываться после любой серии операций.
     */
    public void validate() {
        if (numberOfEmployees != employees.size()) {
            throw new IllegalStateException("Счётчик сотрудников не соответствует списку");
        }
        if (faculties.isEmpty()) {
            throw new IllegalStateException("У университета должен быть хотя бы один факультет");
        }
        Set<Employee> deans = new HashSet<>();
        for (Faculty faculty : faculties) {
            if (!deans.add(faculty.getDean())) {
                throw new IllegalStateException("Сотрудник " + faculty.getDean().getName()
                        + " является деканом более чем одного факультета");
            }
        }
        for (Faculty faculty : faculties) {
            if (faculty.getDean() == null || !employees.contains(faculty.getDean())) {
                throw new IllegalStateException("Декан факультета " + faculty.getName()
                        + " не является сотрудником университета");
            }
            if (faculty.getInstitutes().isEmpty()) {
                throw new IllegalStateException("У факультета " + faculty.getName()
                        + " должна быть хотя бы одна кафедра");
            }
            for (Institute institute : faculty.getInstitutes()) {
                if (!isInstituteOfUniversity(institute)) {
                    throw new IllegalStateException("Кафедра " + institute.getName()
                            + " не принадлежит университету");
                }
                for (ResearchEmployee researcher : institute.getResearchers()) {
                    if (!employees.contains(researcher)) {
                        throw new IllegalStateException("Сотрудник " + researcher.getName()
                                + " не числится в университете");
                    }
                    if (!researcher.getInstitutes().contains(institute)) {
                        throw new IllegalStateException("Нарушена двусторонняя связь сотрудника "
                                + researcher.getName() + " и кафедры " + institute.getName());
                    }
                }
            }
        }
        for (Employee employee : employees) {
            if (employee instanceof ResearchEmployee researchEmployee
                    && researchEmployee.getInstitutes().isEmpty()) {
                throw new IllegalStateException("Научный сотрудник " + employee.getName()
                        + " не прикреплён ни к одной кафедре");
            }
        }
        for (Project project : projects) {
            for (ProjectParticipation participation : project.getParticipations()) {
                if (!employees.contains(participation.getEmployee())) {
                    throw new IllegalStateException("Участник проекта " + project.getName()
                            + " не числится в университете");
                }
                if (!participation.getEmployee().getParticipations().contains(participation)) {
                    throw new IllegalStateException("Нарушена двусторонняя связь участия в проекте "
                            + project.getName());
                }
            }
        }
        for (Course course : courses) {
            for (Lecturer lecturer : course.getLecturers()) {
                if (!employees.contains(lecturer)) {
                    throw new IllegalStateException("Преподаватель курса " + course.getCourseId()
                            + " не числится в университете");
                }
                if (!lecturer.getCourses().contains(course)) {
                    throw new IllegalStateException("Нарушена двусторонняя связь преподавателя "
                            + lecturer.getName() + " и курса " + course.getCourseId());
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Доступ к коллекциям
    // ------------------------------------------------------------------

    public List<Faculty> getFaculties() {
        return Collections.unmodifiableList(faculties);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    // ------------------------------------------------------------------
    // Вспомогательные проверки
    // ------------------------------------------------------------------

    private void ensureDeanNotAssignedElsewhere(Employee dean, Faculty except) {
        for (Faculty faculty : faculties) {
            if (faculty != except && faculty.getDean().equals(dean)) {
                throw new IllegalStateException("Сотрудник " + dean.getName()
                        + " уже является деканом факультета " + faculty.getName());
            }
        }
    }

    private void requireEmployed(Employee employee) {
        if (employee == null || !employees.contains(employee)) {
            throw new IllegalArgumentException("Сотрудник не числится в университете");
        }
    }

    private void requireResearchEmployee(ResearchEmployee employee) {
        requireEmployed(employee);
    }

    private void requireLecturer(Lecturer lecturer) {
        requireEmployed(lecturer);
    }

    private void requireFaculty(Faculty faculty) {
        if (faculty == null || !faculties.contains(faculty)) {
            throw new IllegalArgumentException("Факультет не принадлежит университету");
        }
    }

    private void requireInstitute(Institute institute) {
        if (!isInstituteOfUniversity(institute)) {
            throw new IllegalArgumentException("Кафедра не принадлежит университету");
        }
    }

    private void requireProject(Project project) {
        if (project == null || !projects.contains(project)) {
            throw new IllegalArgumentException("Проект не принадлежит университету");
        }
    }

    private void requireCourse(Course course) {
        if (course == null || !courses.contains(course)) {
            throw new IllegalArgumentException("Курс не принадлежит университету");
        }
    }

    private boolean isInstituteOfUniversity(Institute institute) {
        return institute != null && faculties.stream()
                .flatMap(faculty -> faculty.getInstitutes().stream())
                .anyMatch(candidate -> candidate == institute);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле " + field + " не может быть пустым");
        }
        return value.trim();
    }
}
