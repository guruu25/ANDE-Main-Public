package com.example.ca1.AddFood;

public class Contact {
    int _id;
    String _name;
    String _email_address;

    // Constructor
    public Contact() {

    }

    // Constructor
    public Contact(int id, String name) {
        this._id = id;
        this._name = name;

    }

    // Constructor
    public Contact(String name) {
        this._name = name;

    }


    public int getID() {
        return this._id;
    }

    public void setID(int id) {
        this._id = id;
    }

    public String getName() {
        return this._name;
    }

    public void setName(String name) {
        this._name = name;
    }
}
