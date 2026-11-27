package com.example.HR.Connect.models;

public class Employee extends Person {

    private int id;

    public Employee(int id, String name, String address, String phoneNumber) {
//super calls the parent Constructor :
        super(name, address, phoneNumber);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return id + " " + super.toString();
    }
}