package university;

/**
 * Административный персонал университета.
 */
public class AdministrativeEmployee extends Employee {

    public AdministrativeEmployee(String socialSecurityNumber, String name, String email) {
        super(socialSecurityNumber, name, email);
    }

    @Override
    public String getRole() {
        return "Административный сотрудник";
    }
}
