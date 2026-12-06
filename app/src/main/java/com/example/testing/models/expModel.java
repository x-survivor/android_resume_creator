package com.example.testing.models;

public class expModel {

    String organization;
    String accomplishment;
    String from;

    boolean approve;

    public boolean isApprove() {
        return approve;
    }

    public void setApprove(boolean approve) {
        this.approve = approve;
    }

    public expModel() {
    }

    String to;

    public expModel(String organization, String accomplishment, String from, String to, boolean approve) {
        this.organization = organization;
        this.accomplishment = accomplishment;
        this.from = from;
        this.to = to;
        this.approve = approve;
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
