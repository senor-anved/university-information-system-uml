package university.ui;

import university.AdministrativeEmployee;
import university.Course;
import university.Employee;
import university.Faculty;
import university.Institute;
import university.Lecturer;
import university.Project;
import university.ProjectParticipation;
import university.ResearchEmployee;
import university.University;
import university.uml.UmlAssociation;
import university.uml.UmlClass;
import university.uml.UmlIgnore;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Граничный класс: консольный интерфейс университетской информационной системы.
 */
@UmlClass(stereotype = "boundary")
public class UniversityConsole {

    @UmlAssociation(kind = UmlAssociation.Kind.ASSOCIATION, role = "university",
            multiplicity = "1", targetMultiplicity = "1")
    private final University university;
    @UmlIgnore
    private final Scanner scanner;
    @UmlIgnore
    private boolean running = true;

    public UniversityConsole(University university, Scanner scanner) {
        this.university = university;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("==========================================================");
        System.out.println(" Университетская информационная система");
        System.out.println(" Демонстрационные данные уже загружены.");
        System.out.println("==========================================================");
        while (running) {
            printMenu();
            int choice = readInt("Выбор: ");
            try {
                handleChoice(choice);
            } catch (RuntimeException exception) {
                System.out.println("Ошибка: " + exception.getMessage());
            }
        }
        System.out.println("Работа завершена.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1.  Принять сотрудника");
        System.out.println("2.  Сформировать факультет");
        System.out.println("3.  Создать кафедру");
        System.out.println("4.  Назначить декана");
        System.out.println("5.  Закрепить научного сотрудника за кафедрой");
        System.out.println("6.  Создать проект");
        System.out.println("7.  Назначить научного сотрудника на проект");
        System.out.println("8.  Запустить проект");
        System.out.println("9.  Завершить проект");
        System.out.println("10. Создать учебный курс");
        System.out.println("11. Назначить преподавателя на курс");
        System.out.println("12. Отчёт по сотрудникам");
        System.out.println("13. Отчёт по факультету");
        System.out.println("14. Профиль сотрудника");
        System.out.println("15. Отчёт по проекту");
        System.out.println("0.  Выход");
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> hireEmployee();
            case 2 -> createFaculty();
            case 3 -> createInstitute();
            case 4 -> appointDean();
            case 5 -> assignResearchEmployeeToInstitute();
            case 6 -> createProject();
            case 7 -> assignResearchEmployeeToProject();
            case 8 -> startProject();
            case 9 -> completeProject();
            case 10 -> createCourse();
            case 11 -> assignLecturerToCourse();
            case 12 -> System.out.print(university.getStaffReport());
            case 13 -> showFacultyReport();
            case 14 -> showEmployeeProfile();
            case 15 -> showProjectReport();
            case 0 -> running = false;
            default -> System.out.println("Неизвестный пункт меню: " + choice);
        }
    }

    // ------------------------------------------------------------------
    // Операции меню
    // ------------------------------------------------------------------

    private void hireEmployee() {
        System.out.println("Тип сотрудника: 1 — научный, 2 — преподаватель, 3 — административный");
        int type = readInt("Тип: ");
        String ssn = readLine("SSN: ");
        String name = readLine("ФИО: ");
        String email = readLine("E-mail: ");

        Employee employee;
        if (type == 3) {
            employee = new AdministrativeEmployee(ssn, name, email);
        } else if (type == 1 || type == 2) {
            String researchArea = readLine("Область исследований: ");
            Institute institute = findInstitute(readLine("Кафедра: "));
            employee = type == 2
                    ? new Lecturer(ssn, name, email, researchArea, institute)
                    : new ResearchEmployee(ssn, name, email, researchArea, institute);
        } else {
            throw new IllegalArgumentException("Неизвестный тип сотрудника: " + type);
        }
        university.hireEmployee(employee);
        System.out.println("Принят на работу: " + employee);
    }

    private void createFaculty() {
        String name = readLine("Название факультета: ");
        Employee dean = findEmployee(readLine("SSN декана: "));
        String instituteName = readLine("Название первой кафедры: ");
        String address = readLine("Адрес первой кафедры: ");
        Faculty faculty = university.createFaculty(name, dean, instituteName, address);
        System.out.println("Создан факультет: " + faculty);
    }

    private void createInstitute() {
        Faculty faculty = findFaculty(readLine("Факультет: "));
        String name = readLine("Название кафедры: ");
        String address = readLine("Адрес кафедры: ");
        Institute institute = university.createInstitute(faculty, name, address);
        System.out.println("Создана кафедра: " + institute);
    }

    private void appointDean() {
        Faculty faculty = findFaculty(readLine("Факультет: "));
        Employee dean = findEmployee(readLine("SSN нового декана: "));
        university.appointDean(faculty, dean);
        System.out.println("Деканом факультета " + faculty.getName()
                + " назначен " + dean.getName());
    }

    private void assignResearchEmployeeToInstitute() {
        ResearchEmployee employee = findResearchEmployee(readLine("SSN научного сотрудника: "));
        Institute institute = findInstitute(readLine("Кафедра: "));
        university.assignResearchEmployeeToInstitute(employee, institute);
        System.out.println(employee.getName() + " закреплён за кафедрой " + institute.getName());
    }

    private void createProject() {
        String name = readLine("Название проекта: ");
        LocalDate start = readDate("Дата начала (ГГГГ-ММ-ДД): ");
        LocalDate end = readDate("Дата окончания (ГГГГ-ММ-ДД): ");
        Project project = university.createProject(name, start, end);
        System.out.println("Создан проект: " + project);
    }

    private void assignResearchEmployeeToProject() {
        String ssn = readLine("SSN научного сотрудника: ");
        String projectName = readLine("Название проекта: ");
        int hours = readInt("Количество часов: ");
        handleAssignResearchEmployeeToProject(ssn, projectName, hours);
    }

    /**
     * Программный вход в прецедент «Назначить научного сотрудника на проект».
     * Используется и меню, и (при необходимости) внешними сценариями.
     */
    public ProjectParticipation handleAssignResearchEmployeeToProject(String ssn,
                                                                      String projectName,
                                                                      int hours) {
        ResearchEmployee employee = findResearchEmployee(ssn);
        Project project = university.findProjectByName(projectName)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Проект '" + projectName + "' не найден"));
        ProjectParticipation participation =
                university.assignResearchEmployeeToProject(employee, project, hours);
        System.out.println("Назначено: " + participation);
        return participation;
    }

    private void startProject() {
        Project project = findProject(readLine("Название проекта: "));
        university.startProject(project);
        System.out.println("Проект " + project.getName() + " запущен, статус: " + project.getStatus());
    }

    private void completeProject() {
        Project project = findProject(readLine("Название проекта: "));
        university.completeProject(project);
        System.out.println("Проект " + project.getName() + " завершён, статус: " + project.getStatus());
    }

    private void createCourse() {
        String courseId = readLine("Номер курса: ");
        String name = readLine("Название курса: ");
        int weeklyDuration = readInt("Часов в неделю: ");
        Course course = university.createCourse(courseId, name, weeklyDuration);
        System.out.println("Создан курс: " + course);
    }

    private void assignLecturerToCourse() {
        Lecturer lecturer = findLecturer(readLine("SSN преподавателя: "));
        Course course = findCourse(readLine("Номер курса: "));
        university.assignLecturerToCourse(lecturer, course);
        System.out.println(lecturer.getName() + " назначен на курс " + course.getCourseId());
    }

    private void showFacultyReport() {
        Faculty faculty = findFaculty(readLine("Факультет: "));
        System.out.print(university.getFacultyReport(faculty));
    }

    private void showEmployeeProfile() {
        Employee employee = findEmployee(readLine("SSN сотрудника: "));
        System.out.print(university.getEmployeeProfile(employee));
    }

    private void showProjectReport() {
        Project project = findProject(readLine("Название проекта: "));
        System.out.print(university.getProjectReport(project));
    }

    // ------------------------------------------------------------------
    // Поиск и ввод
    // ------------------------------------------------------------------

    private Employee findEmployee(String ssn) {
        return university.findEmployeeBySsn(ssn)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Сотрудник с SSN " + ssn + " не найден"));
    }

    private ResearchEmployee findResearchEmployee(String ssn) {
        return university.findResearchEmployeeBySsn(ssn)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Научный сотрудник с SSN " + ssn + " не найден"));
    }

    private Lecturer findLecturer(String ssn) {
        Employee employee = findEmployee(ssn);
        if (employee instanceof Lecturer lecturer) {
            return lecturer;
        }
        throw new IllegalArgumentException("Сотрудник " + ssn + " не является преподавателем");
    }

    private Faculty findFaculty(String name) {
        return university.findFacultyByName(name)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Факультет '" + name + "' не найден"));
    }

    private Institute findInstitute(String name) {
        return university.findInstituteByName(name)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Кафедра '" + name + "' не найдена"));
    }

    private Project findProject(String name) {
        return university.findProjectByName(name)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Проект '" + name + "' не найден"));
    }

    private Course findCourse(String courseId) {
        return university.findCourseById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Курс '" + courseId + "' не найден"));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            running = false;
            throw new IllegalStateException("Ввод завершён");
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Ожидается целое число, повторите ввод.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException exception) {
                System.out.println("Ожидается дата в формате ГГГГ-ММ-ДД, повторите ввод.");
            }
        }
    }
}
