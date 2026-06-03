package com.employeepayroll;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class EmployeePayrollData {
    private int id;
    private String name;
    private double salary;
    private LocalDate startDate;
    private char gender;
    private List<String> departments;

    
    
    public EmployeePayrollData(int id, String name, double salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    
    public EmployeePayrollData(int id, String name, double salary, LocalDate startDate, char gender) {
        this(id, name, salary);
        this.startDate = startDate;
        this.gender = gender;
    }
    
    public EmployeePayrollData(int id, String name, double salary, LocalDate startDate, char gender, List<String> departments) {
        this(id, name, salary, startDate, gender);
        this.departments = departments;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public char getGender() {
        return gender;
    }

    public void setGender(char gender) {
        this.gender = gender;
    }

    public List<String> getDepartments() {
        return departments;
    }

    public void setDepartments(List<String> departments) {
        this.departments = departments;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmployeePayrollData that = (EmployeePayrollData) o;
        if (id != that.id) return false;
        if (Double.compare(that.salary, salary) != 0) return false;
        if (gender != that.gender) return false;
        if (!name.equals(that.name)) return false;
        if (startDate != null ? !startDate.equals(that.startDate) : that.startDate != null) return false;
        return departments != null ? departments.equals(that.departments) : that.departments == null;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, salary, startDate, gender, departments);
    }

    @Override
    public String toString() {
        return "EmployeePayrollData{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", salary=" + salary +
                ", startDate=" + startDate +
                ", gender=" + gender +
                '}';
    }
}
