package com.example.tailormanagement.models;

public class Order {
    private int id, customerId;
    private String customerName;
    private String orderDate, deliveryDate, status;

    public Order(int id, int customerId, String customerName, String orderDate, String deliveryDate, String status) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.status = status;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getOrderDate() { return orderDate; }
    public String getDeliveryDate() { return deliveryDate; }
    public String getStatus() { return status; }
}
