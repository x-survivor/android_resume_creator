package com.example.testing.models;

import android.media.Image;

public class createResumeModel {
    String contact;
    String address;
    String cnic, dob;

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

    String image;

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public createResumeModel(String contact, String address, String designation, String description, String image, String cnic, String dob) {
        this.contact = contact;
        this.address = address;
        this.designation = designation;
        this.description = description;
        this.cnic = cnic;
        this.dob = dob;
        this.image = image;
    }

    String designation;

    public createResumeModel() {
    }

    String description;
}
