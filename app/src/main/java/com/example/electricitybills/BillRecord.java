package com.example.electricitybills;

public class BillRecord {
    public int id;
    public String month;
    public double units;
    public double rebate;
    public double totalCharges;
    public double finalCost;

    public BillRecord() {}

    public BillRecord(String month, double units, double rebate,
                      double totalCharges, double finalCost) {
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }
}

