package com.reliaquest.api.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reliaquest.api.model.Employee;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class EmployeeService {

    private final WebClient http;
    private final Retry retryPolicy = Retry.backoff(3, Duration.ofMillis(200));

    public EmployeeService(@Value("${mock.base-url:http://localhost:8112/api/v1/employee}") String baseUrl) {
        this.http = WebClient.builder().baseUrl(baseUrl).build();
    }

    public List<Employee> getAllEmployees() {
        return http.get()
                .retrieve()
                .bodyToMono(ResponseList.class)
                .retryWhen(retryPolicy)
                .block()
                .data;
    }

    public Employee getEmployeeById(String id) {
        return http.get()
                .uri("/{id}", id)
                .retrieve()
                .bodyToMono(ResponseOne.class)
                .retryWhen(retryPolicy)
                .block()
                .data;
    }

    public List<Employee> getEmployeesByNameSearch(String query) {
        String q = (query == null) ? "" : query.toLowerCase(Locale.ROOT);
        return getAllEmployees().stream()
                .filter(e -> e.get_name() != null && e.get_name().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public Integer getHighestSalaryOfEmployees() {
        return getAllEmployees().stream()
                .map(Employee::get_salary)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        return getAllEmployees().stream()
                .sorted(Comparator.comparing(Employee::get_salary,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(10)
                .map(Employee::get_name)
                .toList();
    }

    public Employee createEmployee(String name, Integer salary, Integer age, String title) {
        var payload = new CreatePayload(name, salary, age, title);
        return http.post()
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(ResponseOne.class)
                .retryWhen(retryPolicy)
                .block()
                .data;
    }

    public String deleteEmployeeById(String id) {
        var target = getEmployeeById(id);
        if (target == null || target.get_name() == null) return null;

        var deletePayload = new DeletePayload(target.get_name());
        Boolean ok = http.method(HttpMethod.DELETE)
                .bodyValue(deletePayload)
                .retrieve()
                .bodyToMono(DeleteResponse.class)
                .retryWhen(retryPolicy)
                .block()
                .data;

        return Boolean.TRUE.equals(ok) ? target.get_name() : null;
    }

    static final class ResponseList { @JsonProperty("data") List<Employee> data; }
    static final class ResponseOne  { @JsonProperty("data") Employee data; }
    static final class DeleteResponse { @JsonProperty("data") Boolean data; }

    static final class CreatePayload {
        @JsonProperty("name")   String name;
        @JsonProperty("salary") Integer salary;
        @JsonProperty("age")    Integer age;
        @JsonProperty("title")  String title;
        CreatePayload(String n, Integer s, Integer a, String t) { name=n; salary=s; age=a; title=t; }
    }
    static final class DeletePayload {
        @JsonProperty("name") String name;
        DeletePayload(String n) { name = n; }
    }
}
