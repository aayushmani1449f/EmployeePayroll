package com.employeepayroll;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeePayrollDBService {

    private static EmployeePayrollDBService instance;
    private Connection connection;
    private PreparedStatement employeePayrollDataStatement;
    private PreparedStatement updateEmployeeSalaryStatement;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/payroll_service?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "Aayush@01";

    private EmployeePayrollDBService() {
    }

    public static EmployeePayrollDBService getInstance() {
        if (instance == null) {
            instance = new EmployeePayrollDBService();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
        }
        return connection;
    }

    public List<EmployeePayrollData> readData() {
        String sql = "SELECT e.*, d.name AS dept_name FROM employee_payroll e " +
                     "LEFT JOIN employee_department ed ON e.id = ed.employee_id " +
                     "LEFT JOIN department d ON ed.department_id = d.id " +
                     "WHERE e.is_active = true";
        List<EmployeePayrollData> employeePayrollList = new ArrayList<>();
        try {
            Connection conn = this.getConnection();
            try (Statement statement = conn.createStatement();
                 ResultSet resultSet = statement.executeQuery(sql)) {
                employeePayrollList = this.getEmployeePayrollData(resultSet);
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to read employee payroll data", e);
        }
        return employeePayrollList;
    }

    private List<EmployeePayrollData> getEmployeePayrollData(ResultSet resultSet) throws SQLException {
        Map<Integer, EmployeePayrollData> employeeMap = new HashMap<>();
        while (resultSet.next()) {
            int id = resultSet.getInt("id");
            String name = resultSet.getString("name");
            double salary = resultSet.getDouble("salary");
            LocalDate startDate = resultSet.getDate("start_date").toLocalDate();
            char gender = resultSet.getString("gender").charAt(0);
            String deptName = resultSet.getString("dept_name");

            employeeMap.putIfAbsent(id, new EmployeePayrollData(id, name, salary, startDate, gender, new ArrayList<>()));
            if (deptName != null) {
                employeeMap.get(id).getDepartments().add(deptName);
            }
        }
        return new ArrayList<>(employeeMap.values());
    }

    public int updateEmployeeData(String name, double salary) {
        return this.updateEmployeeDataUsingStatement(name, salary);
    }

    private int updateEmployeeDataUsingStatement(String name, double salary) {
        String sql = String.format("UPDATE employee_payroll SET salary = %.2f WHERE name = '%s'", salary, name);
        try {
            Connection conn = this.getConnection();
            try (Statement statement = conn.createStatement()) {
                return statement.executeUpdate(sql);
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to update employee salary using statement", e);
        }
    }

    public int updateEmployeeDataUsingPreparedStatement(String name, double salary) {
        try {
            Connection conn = this.getConnection();
            if (updateEmployeeSalaryStatement == null || updateEmployeeSalaryStatement.isClosed() || updateEmployeeSalaryStatement.getConnection().isClosed()) {
                updateEmployeeSalaryStatement = conn.prepareStatement("UPDATE employee_payroll SET salary = ? WHERE name = ?");
            }
            updateEmployeeSalaryStatement.setDouble(1, salary);
            updateEmployeeSalaryStatement.setString(2, name);
            return updateEmployeeSalaryStatement.executeUpdate();
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to update employee salary using prepared statement", e);
        }
    }

    public List<EmployeePayrollData> getEmployeePayrollData(String name) {
        List<EmployeePayrollData> employeePayrollList = null;
        try {
            Connection conn = this.getConnection();
            if (this.employeePayrollDataStatement == null || this.employeePayrollDataStatement.isClosed() || this.employeePayrollDataStatement.getConnection().isClosed()) {
                this.employeePayrollDataStatement = conn.prepareStatement(
                        "SELECT e.*, d.name AS dept_name FROM employee_payroll e " +
                        "LEFT JOIN employee_department ed ON e.id = ed.employee_id " +
                        "LEFT JOIN department d ON ed.department_id = d.id " +
                        "WHERE e.name = ? AND e.is_active = true");
            }
            this.employeePayrollDataStatement.setString(1, name);
            try (ResultSet resultSet = this.employeePayrollDataStatement.executeQuery()) {
                employeePayrollList = this.getEmployeePayrollData(resultSet);
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to read employee payroll data for given name", e);
        }
        return employeePayrollList;
    }

    public List<EmployeePayrollData> getEmployeePayrollDataByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = String.format("SELECT e.*, d.name AS dept_name FROM employee_payroll e " +
                "LEFT JOIN employee_department ed ON e.id = ed.employee_id " +
                "LEFT JOIN department d ON ed.department_id = d.id " +
                "WHERE e.start_date BETWEEN '%s' AND '%s' AND e.is_active = true",
                Date.valueOf(startDate), Date.valueOf(endDate));
        List<EmployeePayrollData> employeePayrollList = new ArrayList<>();
        try {
            Connection conn = this.getConnection();
            try (Statement statement = conn.createStatement();
                 ResultSet resultSet = statement.executeQuery(sql)) {
                employeePayrollList = this.getEmployeePayrollData(resultSet);
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to retrieve employee payroll data by date range", e);
        }
        return employeePayrollList;
    }

    public Map<String, Double> getEmployeeDataByGenderAnalysis(String operation, String gender) {
        String sql = String.format("SELECT %s(salary) FROM employee_payroll WHERE gender = '%s' GROUP BY gender", operation, gender);
        Map<String, Double> dataByGender = new HashMap<>();
        try {
            Connection conn = this.getConnection();
            try (Statement statement = conn.createStatement();
                 ResultSet resultSet = statement.executeQuery(sql)) {
                if (resultSet.next()) {
                    dataByGender.put(gender, resultSet.getDouble(1));
                }
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to perform analysis operation", e);
        }
        return dataByGender;
    }
    public EmployeePayrollData addEmployeeToPayroll(String name, double salary, LocalDate startDate, char gender, List<String> departments) {
        int employeeId = -1;
        EmployeePayrollData employeePayrollData = null;
        Connection conn = null;
        try {
            conn = this.getConnection();
            conn.setAutoCommit(false);
            
            String sql = String.format("INSERT INTO employee_payroll (name, salary, start_date, gender) VALUES ('%s', %.2f, '%s', '%s')", 
                    name, salary, Date.valueOf(startDate), gender);
            try (Statement statement = conn.createStatement()) {
                int rowAffected = statement.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
                if (rowAffected == 1) {
                    try (ResultSet resultSet = statement.getGeneratedKeys()) {
                        if (resultSet.next()) {
                            employeeId = resultSet.getInt(1);
                        }
                    }
                }
            }
            
            if (employeeId != -1) {
                double deductions = salary * 0.20;
                double taxablePay = salary - deductions;
                double tax = taxablePay * 0.10;
                double netPay = salary - tax;
                
                String payrollDetailsSql = String.format("INSERT INTO payroll_details (employee_id, basic_pay, deductions, taxable_pay, tax, net_pay) " +
                        "VALUES (%d, %.2f, %.2f, %.2f, %.2f, %.2f)", employeeId, salary, deductions, taxablePay, tax, netPay);
                try (Statement statement = conn.createStatement()) {
                    statement.executeUpdate(payrollDetailsSql);
                }
                
                if (departments != null && !departments.isEmpty()) {
                    for (String dept : departments) {
                        int deptId = -1;
                        String getDeptIdSql = String.format("SELECT id FROM department WHERE name = '%s'", dept);
                        try (Statement statement = conn.createStatement();
                             ResultSet resultSet = statement.executeQuery(getDeptIdSql)) {
                            if (resultSet.next()) {
                                deptId = resultSet.getInt("id");
                            } else {
                                String insertDeptSql = String.format("INSERT INTO department (name) VALUES ('%s')", dept);
                                statement.executeUpdate(insertDeptSql, Statement.RETURN_GENERATED_KEYS);
                                try (ResultSet rs = statement.getGeneratedKeys()) {
                                    if (rs.next()) deptId = rs.getInt(1);
                                }
                            }
                        }
                        
                        if (deptId != -1) {
                            String insertEmpDeptSql = String.format("INSERT INTO employee_department (employee_id, department_id) VALUES (%d, %d)", employeeId, deptId);
                            try (Statement statement = conn.createStatement()) {
                                statement.executeUpdate(insertEmpDeptSql);
                            }
                        }
                    }
                }
                
                employeePayrollData = new EmployeePayrollData(employeeId, name, salary, startDate, gender, departments);
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new PayrollDBException("Failed to add employee to payroll", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return employeePayrollData;
    }

    public void removeEmployee(String name) {
        String sql = String.format("UPDATE employee_payroll SET is_active = false WHERE name = '%s'", name);
        try {
            Connection conn = this.getConnection();
            try (Statement statement = conn.createStatement()) {
                statement.executeUpdate(sql);
            }
        } catch (SQLException e) {
            throw new PayrollDBException("Failed to remove employee", e);
        }
    }
}
