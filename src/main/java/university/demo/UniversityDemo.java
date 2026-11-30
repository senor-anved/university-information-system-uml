package university.demo;

import university.AdministrativeEmployee;
import university.Course;
import university.Employee;
import university.Faculty;
import university.Institute;
import university.Lecturer;
import university.Project;
import university.ResearchEmployee;
import university.University;

import java.time.LocalDate;

/**
 * Демонстрационный сценарий: создаёт согласованную модель университета
 * и печатает отчёты, реализующие прецеденты использования.
 */
public final class UniversityDemo {

    private UniversityDemo() {
    }

    /**
     * Создаёт университет с факультетом, кафедрами, сотрудниками,
     * проектами, курсами и назначениями. Модель проходит {@link University#validate()}.
     */
    public static University createSeededUniversity() {
        University university = new University("Московский университет");

        // Административный персонал: кадровая служба и исполняющий обязанности декана.
        AdministrativeEmployee hr = new AdministrativeEmployee(
                "A-100", "Орлова Анна", "orlova@university.ru");
        AdministrativeEmployee actingDean = new AdministrativeEmployee(
                "A-101", "Смирнов Олег", "smirnov@university.ru");
        university.hireEmployee(hr);
        university.hireEmployee(actingDean);

        // Факультет сразу получает декана и первую кафедру.
        Faculty faculty = university.createFaculty(
                "Факультет вычислительной математики и кибернетики",
                actingDean,
                "Кафедра системного программирования",
                "Москва, Ленинские горы, 1");
        Institute systemProgramming = faculty.getInstitutes().get(0);
        Institute mathematicalCybernetics = university.createInstitute(
                faculty,
                "Кафедра математической кибернетики",
                "Москва, Ленинские горы, 1, корпус 2");

        // Декан — преподаватель, поэтому после приёма на работу заменяем
        // исполняющего обязанности на штатного декана.
        Lecturer dean = new Lecturer(
                "L-100", "Петров Пётр", "petrov@university.ru",
                "Системное программирование", systemProgramming);
        university.hireEmployee(dean);
        university.appointDean(faculty, dean);

        Lecturer maria = new Lecturer(
                "L-101", "Сидорова Мария", "sidorova@university.ru",
                "Искусственный интеллект", mathematicalCybernetics);
        university.hireEmployee(maria);

        ResearchEmployee ilya = new ResearchEmployee(
                "R-100", "Кузнецов Илья", "kuznetsov@university.ru",
                "Компиляторы", systemProgramming);
        ResearchEmployee olga = new ResearchEmployee(
                "R-101", "Фёдорова Ольга", "fedorova@university.ru",
                "Машинное обучение", mathematicalCybernetics);
        university.hireEmployee(ilya);
        university.hireEmployee(olga);

        AdministrativeEmployee morozov = new AdministrativeEmployee(
                "A-102", "Морозов Дмитрий", "morozov@university.ru");
        university.hireEmployee(morozov);

        // Проекты и участие в них с указанием часов.
        Project reengineering = university.createProject(
                "UML-реинжиниринг университета",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 6, 30));
        Project digitalUniversity = university.createProject(
                "Цифровой университет",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 12, 31));

        university.assignResearchEmployeeToProject(dean, reengineering, 120);
        university.assignResearchEmployeeToProject(ilya, reengineering, 80);
        university.assignResearchEmployeeToProject(maria, digitalUniversity, 60);
        university.assignResearchEmployeeToProject(olga, digitalUniversity, 200);

        // Один проект уже запущен, второй остаётся в состоянии PLANNED.
        university.startProject(reengineering);

        // Учебные курсы и назначение преподавателей.
        Course uml = university.createCourse("CS-101", "UML-моделирование", 4);
        Course databases = university.createCourse("CS-102", "Базы данных", 3);
        university.assignLecturerToCourse(dean, uml);
        university.assignLecturerToCourse(maria, databases);

        university.validate();
        return university;
    }

    /** Печатает результаты работы системы (используется для скриншота выполнения). */
    public static void run() {
        System.out.println("==========================================================");
        System.out.println(" Университетская информационная система — демонстрация");
        System.out.println(" Лабораторная работа 10. UML-моделирование и реинжиниринг");
        System.out.println("==========================================================");

        University university = createSeededUniversity();
        System.out.println("Модель создана и проверена: сотрудников — "
                + university.getNumberOfEmployees() + ".");

        System.out.println();
        System.out.print(university.getStaffReport());

        System.out.println();
        System.out.print(university.getFacultyReport(university.getFaculties().get(0)));

        Project project = university.findProjectByName("UML-реинжиниринг университета")
                .orElseThrow();
        System.out.println();
        System.out.print(university.getProjectReport(project));

        Employee dean = university.findEmployeeBySsn("L-100").orElseThrow();
        System.out.println();
        System.out.print(university.getEmployeeProfile(dean));

        System.out.println();
        System.out.println("----------------------------------------------------------");
        System.out.println("Демонстрация завершена успешно. Инварианты модели выполнены.");
        System.out.println("----------------------------------------------------------");
    }
}
