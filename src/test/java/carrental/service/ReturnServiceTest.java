package carrental.service;

import carrental.model.Booking;
import carrental.model.Car;

import java.time.LocalDate;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ReturnServiceTest extends ServiceTestBase {

    private Booking rent(String carId, int startOffset, int endOffset) {
        return RentalService.createBooking("U002", carId, today.plusDays(startOffset), today.plusDays(endOffset));
    }

    @Test
    public void returnOnTheDueDateHasNoLateFee() {
        Booking b = rent("C002", 0, 3);
        Booking done = RentalService.returnCar(b.getId(), today.plusDays(3));
        assertEquals(0.0, done.getLateFee(), 0.001);
        assertEquals(165.0, done.getTotal(), 0.001);
    }

    @Test
    public void earlyReturnHasNoLateFeeAndNoRefund() {
        Booking b = rent("C002", 0, 3);
        Booking done = RentalService.returnCar(b.getId(), today.plusDays(1));
        assertEquals(0.0, done.getLateFee(), 0.001);
        assertEquals(165.0, done.getBaseCost(), 0.001);
    }

    @Test
    public void lateDayCostsOnePointFiveTimesTheDailyRate() {
        Booking b = rent("C002", 0, 2);
        Booking done = RentalService.returnCar(b.getId(), today.plusDays(4));
        assertEquals(165.0, done.getLateFee(), 0.001);
        assertEquals(275.0, done.getTotal(), 0.001);
    }

    @Test
    public void overdueSampleBookingIsChargedTwoLateDays() {
        Booking b = RentalService.findBooking("B0002");
        assertEquals(2, RentalService.lateDays(b, today));
        Booking done = RentalService.returnCar("B0002", today);
        assertEquals(90.0, done.getLateFee(), 0.001);
        assertEquals(210.0, done.getTotal(), 0.001);
    }

    @Test
    public void returnMarksBookingReturnedAndStoresTheDate() {
        Booking done = RentalService.returnCar("B0001", today);
        assertEquals(Booking.Status.RETURNED, done.getStatus());
        assertEquals(today, done.getReturnDate());
    }

    @Test
    public void returnFreesTheCar() {
        RentalService.returnCar("B0002", today);
        assertEquals(Car.Status.AVAILABLE, RentalService.findCar("C003").getStatus());
    }

    @Test
    public void returnedCarCanBeBookedAgain() {
        RentalService.returnCar("B0002", today);
        Booking again = RentalService.createBooking("U004", "C003", today, today.plusDays(2));
        assertNotNull(again.getId());
    }

    @Test
    public void returnedBookingLeavesTheActiveList() {
        assertEquals(2, RentalService.activeBookings().size());
        RentalService.returnCar("B0001", today);
        assertEquals(1, RentalService.activeBookings().size());
    }

    @Test
    public void returnBeforePickupIsRejected() {
        Booking b = rent("C002", 5, 8);
        assertRejected(() -> RentalService.returnCar(b.getId(), today), "before");
        assertEquals(Booking.Status.ACTIVE, RentalService.findBooking(b.getId()).getStatus());
    }

    @Test
    public void bookingCannotBeReturnedTwice() {
        RentalService.returnCar("B0001", today);
        assertRejected(() -> RentalService.returnCar("B0001", today), "active");
    }

    @Test
    public void cancelledBookingCannotBeReturned() {
        Booking b = rent("C002", 0, 2);
        RentalService.cancelBooking(b.getId());
        assertRejected(() -> RentalService.returnCar(b.getId(), today), "active");
    }

    @Test
    public void unknownBookingCannotBeReturned() {
        assertRejected(() -> RentalService.returnCar("B9999", today), "active");
    }

    @Test
    public void lateDaysAreNeverNegative() {
        Booking b = RentalService.findBooking("B0001");
        LocalDate due = b.getEndDate();
        assertEquals(0, RentalService.lateDays(b, due.minusDays(5)));
        assertEquals(0, RentalService.lateDays(b, due));
        assertEquals(3, RentalService.lateDays(b, due.plusDays(3)));
    }

    @Test
    public void previewedLateFeeMatchesTheFeeThatIsApplied() {
        Booking b = RentalService.findBooking("B0002");
        double preview = RentalService.lateFee(b, today);
        assertEquals(preview, RentalService.returnCar("B0002", today).getLateFee(), 0.001);
    }

    @Test
    public void returnSurvivesRestart() {
        RentalService.returnCar("B0002", today);
        DataStore.useFile(dataFile, false);
        assertEquals(Booking.Status.RETURNED, RentalService.findBooking("B0002").getStatus());
        assertEquals(90.0, RentalService.findBooking("B0002").getLateFee(), 0.001);
    }
}
