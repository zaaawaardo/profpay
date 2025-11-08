package com.example.profpay;

import android.content.Context;

public class classes {//imagine naming you class "classes"
    private int id;
    private String name;
    private double price;
    private boolean monthly;
    private int classes_n;


    //this Constructor here used only when you retrieve classes from the db and i will use it only in the list (with method ..... ) maybe
    public classes(int id, String name, double price, boolean monthly, int classes_n) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.monthly = monthly;
        this.classes_n = classes_n;

    }

    // ty android studio for generating (they would be no use lol)//after 15 min :fun fact i will use them now
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isMonthly() {
        return monthly;
    }

    public int getClasses_n() {
        return classes_n;
    }





}
