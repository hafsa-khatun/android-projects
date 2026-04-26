package com.example.tailormanagement.models;

public class Payment {
    private int id, orderId;
    private double total, paid, due;
    private String status;

    public Payment(int id, int orderId, double total,
                   double paid, double due, String status) {
        this.id = id;
        this.orderId = orderId;
        this.total = total;
        this.paid = paid;
        this.due = due;
        this.status = status;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public double getTotal() { return total; }
    public double getPaid() { return paid; }
    public double getDue() { return due; }
    public String getStatus() { return status; }
}
