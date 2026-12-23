package carrental.model;

import java.time.LocalDate;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ModelTest {

    private static Booking booking(int startOffset, int endOffset, double rate) {
        LocalDate t = LocalDate.of(2026, 12, 10);
        return new Booking("B1", "C1", "U1", t.plusDays(startOffset), t.plusDays(endOffset), rate);
    }

    @Test
    public void bookingDaysAreTheDistanceBetweenTheDates() {
        assertEquals(4, booking(0, 4, 50).getDays());
    }

    @Test
    public void bookingBaseCostIsDaysTimesRate() {
        assertEquals(200.0, booking(0, 4, 50).getBaseCost(), 0.001);
    }

    @Test
    public void sameDayBookingIsOneDay() {
        assertEquals(1, booking(2, 2, 50).getDays());
    }

    @Test
    public void bookingNeverLastsLessThanOneDay() {
        assertEquals(1, booking(5, 2, 50).getDays());
    }

    @Test
    public void totalIsBaseCostPlusLateFee() {
        Booking b = booking(0, 2, 40);
        b.setLateFee(30);
        assertEquals(110.0, b.getTotal(), 0.001);
    }

    @Test
    public void newBookingIsActiveWithNoReturnDateOrLateFee() {
        Booking b = booking(0, 2, 40);
        assertEquals(Booking.Status.ACTIVE, b.getStatus());
        assertNull(b.getReturnDate());
        assertEquals(0.0, b.getLateFee(), 0.001);
    }

    @Test
    public void carFullNameJoinsBrandAndModel() {
        Car c = new Car("C1", "Toyota", "Corolla", "Sedan", 2023, "ABC-1", 5, 45);
        assertEquals("Toyota Corolla", c.getFullName());
    }

    @Test
    public void carToStringShowsNameAndPlate() {
        Car c = new Car("C1", "Toyota", "Corolla", "Sedan", 2023, "ABC-1", 5, 45);
        assertTrue(c.toString().contains("Toyota Corolla"));
        assertTrue(c.toString().contains("ABC-1"));
    }

    @Test
    public void newCarIsAvailable() {
        assertEquals(Car.Status.AVAILABLE, new Car().getStatus());
    }

    @Test
    public void customerToStringShowsNameAndId() {
        Customer c = new Customer("U1", "Ali Raza", "0300-1234567", "a@b.com", "LIC-1");
        assertTrue(c.toString().contains("Ali Raza"));
        assertTrue(c.toString().contains("U1"));
    }
}
