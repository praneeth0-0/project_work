package org.example.model;

public class AuthResult {

    private int empId;
    private String role;

    public AuthResult(int empId, String role) {
        this.empId = empId;
        this.role = role;
    }

    public int getEmpId() {
        return empId;
    }

    public String getRole() {
        return role;
    }
}
