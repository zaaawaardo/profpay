package com.example.profpay;

public class students {
    private int id_s;
    private int id_c;
    private String f_name;
    private String s_name;
    private String phone;
    private boolean paid;
    private String lastPay;
    private int attend; // number of attended classes

    public students(int id_s, int id_c, String f_name, String s_name, String phone,
                    boolean paid, String lastPay, int attend) {
        this.id_s = id_s;
        this.id_c = id_c;
        this.f_name = f_name;
        this.s_name = s_name;
        this.phone = phone;
        this.paid = paid;
        this.lastPay = lastPay;
        this.attend = attend;
    }

    // Getters
    public int getId_s() {
        return id_s;
    }

    public int getId_c() {
        return id_c;
    }

    public String getF_name() {
        return f_name;
    }

    public String getS_name() {
        return s_name;
    }

    public String getName() {
        return f_name + " " + s_name;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getLastPay() {
        return lastPay;
    }

    public int getAttend() {
        return attend;
    }

    // Setters
    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public void setLastPay(String lastPay) {
        this.lastPay = lastPay;
    }

    public void setAttend(int attend) {
        this.attend = attend;
    }
}
