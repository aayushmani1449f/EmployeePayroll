package com.employeepayroll;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class EmployeePayrollServiceTest {
    
    @Before
    public void setup() {
        
        
    }

    @Test
    public void givenNewSalaryForEmployee_WhenUpdated_ShouldSyncWithDB() {
        EmployeePayrollService employeePayrollService = new EmployeePayrollService();
        List<EmployeePayrollData> employeePayrollData = employeePayrollService.readEmployeePayrollData();
        employeePayrollService.updateEmployeeSalary("Terisa", 3000000.00);
        boolean result = employeePayrollService.checkEmployeePayrollInSyncWithDB("Terisa");
        Assert.assertTrue(result);
    }
    
    @Test
    public void givenNewSalaryForEmployee_WhenUpdatedUsingPreparedStatement_ShouldSyncWithDB() {
        EmployeePayrollService employeePayrollService = new EmployeePayrollService();
        List<EmployeePayrollData> employeePayrollData = employeePayrollService.readEmployeePayrollData();
        employeePayrollService.updateEmployeeSalaryUsingPreparedStatement("Terisa", 3000000.00);
        boolean result = employeePayrollService.checkEmployeePayrollInSyncWithDB("Terisa");
        Assert.assertTrue(result);
    }
    @Test
    public void givenNewEmployee_WhenAdded_ShouldSyncWithDB() {
        EmployeePayrollService employeePayrollService = new EmployeePayrollService();
        employeePayrollService.readEmployeePayrollData();
        employeePayrollService.addEmployeeToPayroll("Mark", 5000000.00, java.time.LocalDate.now(), 'M', java.util.Arrays.asList("Sales", "Marketing"));
        boolean result = employeePayrollService.checkEmployeePayrollInSyncWithDB("Mark");
        Assert.assertTrue(result);
    }

    @Test
    public void givenEmployee_WhenDeleted_ShouldRemoveFromList() {
        EmployeePayrollService employeePayrollService = new EmployeePayrollService();
        employeePayrollService.addEmployeeToPayroll("To Be Deleted", 10000.00, java.time.LocalDate.now(), 'M', java.util.Arrays.asList("Sales"));
        int sizeBefore = employeePayrollService.readEmployeePayrollData().size();
        employeePayrollService.deleteEmployeeFromPayroll("To Be Deleted");
        int sizeAfter = employeePayrollService.readEmployeePayrollData().size();
        Assert.assertEquals(sizeBefore - 1, sizeAfter);
    }
}
