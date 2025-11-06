package nz.ac.vuw.swen301.tuts.log4j;

import java.util.Date;

public class Purchase {
    private String description;
    private double amount;
    private Date date;

    public Purchase(String description, double amount, Date date) {
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    public String getDescription() { return description; }
    public double getAmount()      { return amount; }
    public Date getDate()          { return date; }

    @Override
    public String toString() {
        return description + " | " + amount + " | " + date;
    }
}