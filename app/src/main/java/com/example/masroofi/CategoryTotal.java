package com.example.masroofi;

public class CategoryTotal {

    private int id;
    private String name;
    private double budget;
    private double total;

    public CategoryTotal(int id, String name, double budget, double total) {
        this.id = id;
        this.name = name;
        this.budget = budget;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
