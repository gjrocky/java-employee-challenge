package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

public class Employee {
    @JsonProperty("id")     private String Id;
    @JsonProperty("employee_name")   private String Name;
    @JsonProperty("employee_salary") private Integer Salary;
    @JsonProperty("employee_age") private Integer Age;
    @JsonProperty("employee_title") private String Title;
    @JsonProperty("employee_email") private String Email;

    public String get_emp_id(){
        return Id;
    }

    public String get_name(){
        return Name;
    }

    public Integer get_salary(){
        return Salary;
    }

    public Integer get_age(){
        return Age;
    }

    public String get_title(){
        return Title;
    }

    public String get_email(){
        return Email;
    }

    public void set_emp_id(String Id){
        this.Id = Id;
    }

    public void set_name(String Name){
        this.Name = Name;
    }

    public void set_salary(Integer Salary){
        this.Salary = Salary;
    }

    public void set_age(Integer Age){
        this.Age = Age;
    }

    public void set_title(String Title){
        this.Title = Title;
    }

    public void set_email(String Email){
        this.Email = Email;
    }

}