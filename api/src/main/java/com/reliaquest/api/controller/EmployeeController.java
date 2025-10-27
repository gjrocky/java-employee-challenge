package com.reliaquest.api.controller;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController implements IEmployeeController<Employee, Object> {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service){
        this.service = service;
    }

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees(){
        return ResponseEntity.ok(service.getAllEmployees());
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String Id){
        return ResponseEntity.ok(service.getEmployeeById(Id));
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String EmployeeName){
        return ResponseEntity.ok(service.getEmployeesByNameSearch(EmployeeName));
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees(){
        return ResponseEntity.ok(service.getHighestSalaryOfEmployees());
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames(){
        return ResponseEntity.ok(service.getTopTenHighestEarningEmployeeNames());
    }

    @Override
    public ResponseEntity<Employee> createEmployee(Object employeeInput){

        Map<String, Object> map = (Map<String, Object>) employeeInput;
        String Name = (String) map.get("name");
        Integer Salary = toInt(map.get("salary"));
        Integer Age = toInt(map.get("age"));
        String Title = (String) map.get("title");
        return ResponseEntity.ok(service.createEmployee(Name, Salary, Age, Title));
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String Id){
        return ResponseEntity.ok(service.deleteEmployeeById(Id));
    }

    private Integer toInt(Object v){
        if (v == null) return null;
        if (v instanceof Number n){
            return n.intValue();
        }

        try{
            return Integer.valueOf(v.toString());
        }
        catch (Exception e){
            return null;
        }
    }

}