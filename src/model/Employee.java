package model;

import java.time.LocalDate;

public class Employee extends User {
    private double salary;
    private LocalDate hireDate;
    private LocalDate birthDate;

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Employee(String username, int userid, String password, String role, double salary, LocalDate hireDate,
            LocalDate birthDate) {
        super(username, userid, password, role);
        this.salary = salary;
        this.hireDate = hireDate;
        this.birthDate = birthDate;
    }

}
