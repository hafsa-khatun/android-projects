package com.example.tailormanagement.models;

public class Measurement {
    private int id, customerId;
    private double chest, length, sleeve, waist;

    public Measurement(int id, int customerId, double chest, double length,
                       double sleeve, double waist) {
        this.id = id;
        this.customerId = customerId;
        this.chest = chest;
        this.length = length;
        this.sleeve = sleeve;
        this.waist = waist;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public double getChest() { return chest; }
    public double getLength() { return length; }
    public double getSleeve() { return sleeve; }
    public double getWaist() { return waist; }
}
