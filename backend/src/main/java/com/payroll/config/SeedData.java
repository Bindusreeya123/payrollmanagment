package com.payroll.config;

import com.payroll.model.Employee;
import com.payroll.repo.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {
    @Bean CommandLineRunner seed(EmployeeRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            String[][] rows = {
                {"E001", "Asha Verma", "Engineering", "Senior Developer", "70000", "28000", "12000"},
                {"E002", "Rahul Nair", "Engineering", "QA Engineer", "45000", "18000", "8000"},
                {"E003", "Meera Iyer", "Finance", "Accountant", "50000", "20000", "9000"},
                {"E004", "Karan Shah", "HR", "HR Executive", "42000", "16800", "7000"},
                {"E005", "Divya Rao", "Sales", "Sales Manager", "60000", "24000", "15000"}};
            for (String[] r : rows) {
                Employee e = new Employee();
                e.setEmpCode(r[0]); e.setName(r[1]); e.setDepartment(r[2]); e.setDesignation(r[3]);
                e.setBasicSalary(Double.parseDouble(r[4])); e.setHra(Double.parseDouble(r[5])); e.setAllowances(Double.parseDouble(r[6]));
                e.setPfPercent(12); e.setTaxPercent(10);
                repo.save(e);
            }
        };
    }
}
