package carrental.model;

import java.io.Serializable;

/** A vehicle in the rental fleet. */
public class Car implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { AVAILABLE, RENTED, MAINTENANCE }

    private String id;
    private String brand;
    private String model;
    private String category;
    private String plate;
    private int year;
    private int seats;
    private double dailyRate;
    private Status status = Status.AVAILABLE;

    public Car() { }

    public Car(String id, String brand, String model, String category, int year,
               String plate, int seats, double dailyRate) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.category = category;
        this.year = year;
        this.plate = plate;
        this.seats = seats;
        this.dailyRate = dailyRate;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getFullName() { return brand + " " + model; }

    @Override
    public String toString() { return getFullName() + "  (" + plate + ")"; }
}
