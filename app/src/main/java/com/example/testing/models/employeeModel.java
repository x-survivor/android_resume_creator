package com.example.testing.models;

public class employeeModel {
    String name;
    String email;
    String image;
    String contact;

    public String getCnic() {
        return cnic;
    }

    public void setCnic(String cnic) {
        this.cnic = cnic;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    String cnic, dob;

    public employeeModel(String name, String email, String image, String contact, String status, String cnic, String dob) {
        this.name = name;
        this.email = email;
        this.image = image;
        this.contact = contact;
        this.status = status;
        this.cnic = cnic;
        this.dob = dob;
    }

    String status;

    public employeeModel() {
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
