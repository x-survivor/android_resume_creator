package com.example.testing.models;

public class skillsModel {
    String skill;

    public skillsModel() {
    }

    public skillsModel(String skill, String progress) {
        this.skill = skill;
        this.progress = progress;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    String progress;

}
