package com.employeepayroll;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DBSetup {
    public static void main(String[] args) {
        String dbUrl = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "root";
        String pass = "Aayush@01";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(dbUrl, user, pass);
                 Statement stmt = conn.createStatement()) {

                
                stmt.executeUpdate("DROP DATABASE IF EXISTS payroll_service");
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS payroll_service");
                System.out.println("Database 'payroll_service' created or already exists.");

                
                stmt.execute("USE payroll_service");

                
                String createTableSql = "CREATE TABLE IF NOT EXISTS employee_payroll (" +
                        "id INT NOT NULL AUTO_INCREMENT, " +
                        "name VARCHAR(150) NOT NULL, " +
                        "salary DOUBLE NOT NULL, " +
                        "start_date DATE NOT NULL, " +
                        "gender CHAR(1) NOT NULL, " +
                        "is_active BOOLEAN DEFAULT TRUE, " +
                        "PRIMARY KEY (id)" +
                        ")";
                stmt.executeUpdate(createTableSql);
                System.out.println("Table 'employee_payroll' created or already exists.");

                String createPayrollDetailsSql = "CREATE TABLE IF NOT EXISTS payroll_details (" +
                        "employee_id INT NOT NULL, " +
                        "basic_pay DOUBLE NOT NULL, " +
                        "deductions DOUBLE NOT NULL, " +
                        "taxable_pay DOUBLE NOT NULL, " +
                        "tax DOUBLE NOT NULL, " +
                        "net_pay DOUBLE NOT NULL, " +
                        "FOREIGN KEY (employee_id) REFERENCES employee_payroll(id) ON DELETE CASCADE" +
                        ")";
                stmt.executeUpdate(createPayrollDetailsSql);
                System.out.println("Table 'payroll_details' created or already exists.");

                String createDepartmentSql = "CREATE TABLE IF NOT EXISTS department (" +
                        "id INT NOT NULL AUTO_INCREMENT, " +
                        "name VARCHAR(150) NOT NULL, " +
                        "PRIMARY KEY (id)" +
                        ")";
                stmt.executeUpdate(createDepartmentSql);
                System.out.println("Table 'department' created or already exists.");

                String createEmpDeptSql = "CREATE TABLE IF NOT EXISTS employee_department (" +
                        "employee_id INT NOT NULL, " +
                        "department_id INT NOT NULL, " +
                        "FOREIGN KEY (employee_id) REFERENCES employee_payroll(id) ON DELETE CASCADE, " +
                        "FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE CASCADE, " +
                        "PRIMARY KEY (employee_id, department_id)" +
                        ")";
                stmt.executeUpdate(createEmpDeptSql);
                System.out.println("Table 'employee_department' created or already exists.");

                stmt.executeUpdate("DELETE FROM employee_department");
                stmt.executeUpdate("DELETE FROM department");
                stmt.executeUpdate("DELETE FROM payroll_details");
                stmt.executeUpdate("DELETE FROM employee_payroll");

                
                stmt.executeUpdate("INSERT INTO employee_payroll (name, salary, start_date, gender) VALUES ('Terisa', 2000000.00, '2023-01-01', 'F')");
                stmt.executeUpdate("INSERT INTO employee_payroll (name, salary, start_date, gender) VALUES ('Bill', 3500000.00, '2022-05-15', 'M')");
                stmt.executeUpdate("INSERT INTO employee_payroll (name, salary, start_date, gender) VALUES ('Charlie', 4000000.00, '2021-11-20', 'M')");
                stmt.executeUpdate("INSERT INTO employee_payroll (name, salary, start_date, gender) VALUES ('Alice', 3000000.00, '2024-02-10', 'F')");

                stmt.executeUpdate("INSERT INTO department (name) VALUES ('Sales'), ('Marketing'), ('Engineering')");
                stmt.executeUpdate("INSERT INTO employee_department (employee_id, department_id) VALUES " +
                        "((SELECT id FROM employee_payroll WHERE name='Terisa'), (SELECT id FROM department WHERE name='Sales'))," +
                        "((SELECT id FROM employee_payroll WHERE name='Terisa'), (SELECT id FROM department WHERE name='Marketing'))," +
                        "((SELECT id FROM employee_payroll WHERE name='Bill'), (SELECT id FROM department WHERE name='Engineering'))");


                System.out.println("Inserted initial test data into 'employee_payroll'.");

            }
        } catch (SQLException e) {
            System.err.println("SQL Exception occurred: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
