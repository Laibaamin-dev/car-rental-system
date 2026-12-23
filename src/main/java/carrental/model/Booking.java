package carrental.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A rental booking linking one customer to one car for a period. */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { ACTIVE, RETURNED, CANCELLED }

    private final String id;
    private final String carId;
    private final String customerId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int days;
    private final double dailyRate;
    private final double baseCost;
    private LocalDate returnDate;
    private double lateFee;
    private Status status = Status.ACTIVE;

    public Booking(String id, String carId, String customerId,
                   LocalDate startDate, LocalDate endDate, double dailyRate) {
        this.id = id;
        this.carId = carId;
        this.customerId = customerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.dailyRate = dailyRate;
        this.days = (int) Math.max(1, ChronoUnit.DAYS.between(startDate, endDate));
        this.baseCost = this.days * dailyRate;
    }

    public String getId() { return id; }
    public String getCarId() { return carId; }
    public String getCustomerId() { return customerId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getDays() { return days; }
    public double getDailyRate() { return dailyRate; }
    public double getBaseCost() { return baseCost; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public double getTotal() { return baseCost + lateFee; }
}
