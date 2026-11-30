package university;

import university.demo.UniversityDemo;
import university.ui.UniversityConsole;

import java.util.Scanner;

/**
 * Точка входа. Без аргументов запускается интерактивная консоль,
 * с аргументом {@code --demo} — воспроизводимый демонстрационный сценарий.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            UniversityDemo.run();
            return;
        }
        University university = UniversityDemo.createSeededUniversity();
        new UniversityConsole(university, new Scanner(System.in)).run();
    }
}
