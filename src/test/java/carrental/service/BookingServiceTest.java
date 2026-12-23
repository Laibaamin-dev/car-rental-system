package carrental.service;

import carrental.model.Booking;
import carrental.model.Car;

import java.time.LocalDate;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BookingServiceTest extends ServiceTestBase {

    // ---------------------------------------------------------------- listing

    @Test
    public void sampleDataHasFourBookingsNewestFirst() {
        List<Booking> all = RentalService.bookings();
        assertEquals(4, all.size());
        assertEquals("B0004", all.get(0).getId());
        assertEquals("B0001", all.get(3).getId());
    }

    @Test
    public void activeBookingsListsOnlyActiveOnes() {
        List<Booking> active = RentalService.activeBookings();
        assertEquals(2, active.size());
        for (Booking b : active) {
            assertEquals(Booking.Status.ACTIVE, b.getStatus());
        }
    }

    @Test
    public void findBookingReturnsNullForUnknownId() {
        assertNull(RentalService.findBooking("B9999"));
        assertNotNull(RentalService.findBooking("B0001"));
    }

    // ---------------------------------------------------------------- creating

    @Test
    public void threeDayBookingCostsThreeTimesTheRate() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(3));
        assertEquals(3, b.getDays());
        assertEquals(165.0, b.getBaseCost(), 0.001);
        assertEquals(165.0, b.getTotal(), 0.001);
    }

    @Test
    public void sameDayBookingChargesOneDay() {
        Booking b = RentalService.createBooking("U002", "C002", today, today);
        assertEquals(1, b.getDays());
        assertEquals(55.0, b.getBaseCost(), 0.001);
    }

    @Test
    public void newBookingIsActiveAndGetsNextId() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(1));
        assertEquals("B0005", b.getId());
        assertEquals(Booking.Status.ACTIVE, b.getStatus());
        assertEquals(5, RentalService.bookings().size());
    }

    @Test
    public void bookingMarksTheCarAsRented() {
        RentalService.createBooking("U002", "C002", today, today.plusDays(1));
        assertEquals(Car.Status.RENTED, RentalService.findCar("C002").getStatus());
        assertFalse(RentalService.availableCars().contains(RentalService.findCar("C002")));
    }

    @Test
    public void futurePickupDateIsAllowed() {
        Booking b = RentalService.createBooking("U002", "C004", today.plusDays(5), today.plusDays(8));
        assertEquals(3, b.getDays());
    }

    @Test
    public void rentedCarCannotBeBooked() {
        assertRejected(() -> RentalService.createBooking("U002", "C001", today, today.plusDays(2)),
                "not available");
    }

    @Test
    public void carInMaintenanceCannotBeBooked() {
        assertRejected(() -> RentalService.createBooking("U002", "C007", today, today.plusDays(2)),
                "not available");
    }

    @Test
    public void sameCarCannotBeBookedTwice() {
        RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        assertRejected(() -> RentalService.createBooking("U004", "C002", today, today.plusDays(2)),
                "not available");
    }

    @Test
    public void pickupDateInThePastIsRejected() {
        assertRejected(() -> RentalService.createBooking("U002", "C002", today.minusDays(1), today.plusDays(2)),
                "past");
    }

    @Test
    public void returnDateBeforePickupIsRejected() {
        assertRejected(() -> RentalService.createBooking("U002", "C002", today.plusDays(3), today.plusDays(1)),
                "before");
    }

    @Test
    public void unknownCustomerIsRejected() {
        assertRejected(() -> RentalService.createBooking("U999", "C002", today, today.plusDays(1)),
                "select a customer");
    }

    @Test
    public void unknownCarIsRejected() {
        assertRejected(() -> RentalService.createBooking("U002", "C999", today, today.plusDays(1)),
                "select a customer");
    }

    @Test
    public void rejectedBookingLeavesDataUnchanged() {
        try {
            RentalService.createBooking("U002", "C001", today, today.plusDays(2));
        } catch (RentalException expected) {
            // ignored on purpose
        }
        assertEquals(4, RentalService.bookings().size());
    }

    @Test
    public void bookingKeepsTheRateItWasMadeWith() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.saveCar(new Car("C002", "Honda", "Civic", "Sedan", 2022, "ABC-102", 5, 999));
        assertEquals(110.0, RentalService.findBooking(b.getId()).getBaseCost(), 0.001);
    }

    // --------------------------------------------------------------- cancelling

    @Test
    public void cancelFreesTheCar() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.cancelBooking(b.getId());
        assertEquals(Booking.Status.CANCELLED, RentalService.findBooking(b.getId()).getStatus());
        assertEquals(Car.Status.AVAILABLE, RentalService.findCar("C002").getStatus());
    }

    @Test
    public void cancelledBookingCannotBeCancelledAgain() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.cancelBooking(b.getId());
        assertRejected(() -> RentalService.cancelBooking(b.getId()), "active");
    }

    @Test
    public void returnedBookingCannotBeCancelled() {
        assertRejected(() -> RentalService.cancelBooking("B0003"), "active");
    }

    @Test
    public void cancellingUnknownBookingIsRejected() {
        assertRejected(() -> RentalService.cancelBooking("B9999"), "active");
    }

    @Test
    public void carCanBeBookedAgainAfterCancel() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.cancelBooking(b.getId());
        Booking again = RentalService.createBooking("U004", "C002", today, today.plusDays(1));
        assertEquals("U004", again.getCustomerId());
    }

    // ------------------------------------------------------------------ status

    @Test
    public void overdueBookingShowsOverdue() {
        assertTrue(RentalService.isOverdue(RentalService.findBooking("B0002")));
        assertEquals("OVERDUE", RentalService.displayStatus(RentalService.findBooking("B0002")));
    }

    @Test
    public void bookingWithinItsPeriodShowsActive() {
        assertFalse(RentalService.isOverdue(RentalService.findBooking("B0001")));
        assertEquals("ACTIVE", RentalService.displayStatus(RentalService.findBooking("B0001")));
    }

    @Test
    public void returnedBookingIsNeverOverdue() {
        assertFalse(RentalService.isOverdue(RentalService.findBooking("B0003")));
        assertEquals("RETURNED", RentalService.displayStatus(RentalService.findBooking("B0003")));
    }

    // ------------------------------------------------------------------- dates

    @Test
    public void parseDateAcceptsIsoFormat() {
        assertEquals(LocalDate.of(2026, 12, 7), RentalService.parseDate("2026-12-07"));
    }

    @Test
    public void parseDateIgnoresSurroundingSpaces() {
        assertEquals(LocalDate.of(2026, 12, 7), RentalService.parseDate("  2026-12-07 "));
    }

    @Test
    public void parseDateRejectsOtherFormats() {
        assertRejected(() -> RentalService.parseDate("07/12/2026"), "yyyy-MM-dd");
    }

    @Test
    public void parseDateRejectsNonsense() {
        assertRejected(() -> RentalService.parseDate("tomorrow"), "yyyy-MM-dd");
    }
}
