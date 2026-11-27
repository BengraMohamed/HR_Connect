package com.example.HR.Connect.models;


public class Person {
    protected String name;
    protected String address;
    protected String phoneNumber;

    //Constructor :
    public Person(
            String name,
            String address,
            String phoneNumber) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    //Getters :
    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    //override checks the functions exists in the parent and child
    @Override
//    نحدد كيف نريد أن يظهر الكائن عند طباعته. toString
    public String toString() {
        return "Name: " + name + ", Address: " + address + ", Phone: " + phoneNumber;
    }


}