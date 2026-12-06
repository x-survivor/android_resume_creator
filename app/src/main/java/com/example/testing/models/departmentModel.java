package com.example.testing.models;

public class departmentModel {
    String name;
    String type;

    public departmentModel(String name, String type, String numberOfEmployees) {
        this.name = name;
        this.type = type;
        this.numberOfEmployees = numberOfEmployees;
    }

    public departmentModel() {
    }

    String numberOfEmployees;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNumberOfEmployees() {
        return numberOfEmployees;
    }

    public void setNumberOfEmployees(String numberOfEmployees) {
        this.numberOfEmployees = numberOfEmployees;
    }
}
