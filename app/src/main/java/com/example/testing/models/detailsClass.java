package com.example.testing.models;

public class detailsClass {

    String organization;
    String accomplishment;
    String from;
    String to;

    public detailsClass() {
    }

    public detailsClass(String organization, String accomplishment, String from, String to) {
        this.organization = organization;
        this.accomplishment = accomplishment;
        this.from = from;
        this.to = to;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getAccomplishment() {
        return accomplishment;
    }

    public void setAccomplishment(String accomplishment) {
        this.accomplishment = accomplishment;
    }

    public String getFrom() {
        return String.valueOf(from);
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return String.valueOf(to);
    }

    public void setTo(String to) {
        this.to = to;
    }


}
