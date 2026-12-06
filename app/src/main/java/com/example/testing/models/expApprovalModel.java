package com.example.testing.models;

public class expApprovalModel {

    String name, email;
    expModel expModel;

    public expApprovalModel() {
    }

    public expApprovalModel(String name, String email, com.example.testing.models.expModel expModel) {
        this.name = name;
        this.email = email;
        this.expModel = expModel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public com.example.testing.models.expModel getExpModel() {
        return expModel;
    }

    public void setExpModel(com.example.testing.models.expModel expModel) {
        this.expModel = expModel;
    }
}
