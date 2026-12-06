package com.example.testing.models;

public class HelperClass {


    String username;
    String email;

    String password;



    String designtion;
    String age;

    String education;
    String hrName;

    public String getDesigntion() {
        return designtion;
    }

    public void setDesigntion(String designtion) {
        this.designtion = designtion;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getHrName() {
        return hrName;
    }

    public void setHrName(String hrName) {
        this.hrName = hrName;
    }




    public String getName() {
        return username;
    }
    public void setName(String name) {
        this.username = name;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    //Constructor to register user
    public HelperClass(String name, String email,  String password) {
        this.username = name;
        this.email = email;
        this.password = password;
    }

    //Constructor to register company
    public HelperClass(String name, String email,  String password, String hrName) {
        this.username = name;
        this.email = email;
        this.password = password;
        this.hrName = hrName;
    }

    //Constructor to register Illiterate Employees
    public HelperClass(String name, String email, String password, String designtion, String age, String education) {
        this.username = name;
        this.email = email;
        this.password = password;
        this.designtion = designtion;
        this.age = age;
        this.education = education;
    }

    //Null Value Constructor
    public HelperClass(){

    }
}
