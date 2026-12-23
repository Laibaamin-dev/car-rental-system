package carrental.service;

import carrental.model.Booking;
import carrental.model.Customer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class CustomerServiceTest extends ServiceTestBase {

    @Test
    public void sampleDataHasFourCustomers() {
        assertEquals(4, RentalService.customers().size());
    }

    @Test
    public void addedCustomerGetsNextId() {
        Customer c = newCustomer();
        RentalService.saveCustomer(c);
        assertEquals("U005", c.getId());
        assertNotNull(RentalService.findCustomer("U005"));
    }

    @Test
    public void blankNameIsRejected() {
        assertRejected(() -> RentalService.saveCustomer(
                new Customer(null, " ", "0300-1234567", "a@b.com", "LIC-1")), "name");
    }

    @Test
    public void lettersInPhoneAreRejected() {
        assertRejected(() -> RentalService.saveCustomer(
                new Customer(null, "A", "abc-defg", "a@b.com", "LIC-1")), "phone");
    }

    @Test
    public void tooShortPhoneIsRejected() {
        assertRejected(() -> RentalService.saveCustomer(
                new Customer(null, "A", "12345", "a@b.com", "LIC-1")), "phone");
    }

    @Test
    public void phoneWithPlusAndSpacesIsAccepted() {
        Customer c = new Customer(null, "A", "+92 300 1234567", "a@b.com", "LIC-1");
        RentalService.saveCustomer(c);
        assertNotNull(c.getId());
    }

    @Test
    public void emailWithoutAtSignIsRejected() {
        assertRejected(() -> RentalService.saveCustomer(
                new Customer(null, "A", "0300-1234567", "nomail", "LIC-1")), "email");
    }

    @Test
    public void emptyEmailIsAllowed() {
        Customer c = new Customer(null, "A", "0300-1234567", "", "LIC-1");
        RentalService.saveCustomer(c);
        assertNotNull(c.getId());
    }

    @Test
    public void blankLicenceIsRejected() {
        assertRejected(() -> RentalService.saveCustomer(
                new Customer(null, "A", "0300-1234567", "a@b.com", " ")), "licence number");
    }

    @Test
    public void editChangesFields() {
        RentalService.saveCustomer(new Customer("U001", "Ali R. Raza", "0300-0000000", "ali@new.com", "LIC-10021"));
        Customer c = RentalService.findCustomer("U001");
        assertEquals("Ali R. Raza", c.getName());
        assertEquals("0300-0000000", c.getPhone());
        assertEquals("ali@new.com", c.getEmail());
    }

    @Test
    public void deleteRemovesCustomerWithoutActiveRental() {
        RentalService.deleteCustomer("U002");
        assertNull(RentalService.findCustomer("U002"));
        assertEquals(3, RentalService.customers().size());
    }

    @Test
    public void deleteIsRefusedWhenCustomerHasActiveRental() {
        assertRejected(() -> RentalService.deleteCustomer("U001"), "active rental");
        assertNotNull(RentalService.findCustomer("U001"));
    }

    @Test
    public void customerNameReturnsNameOrDash() {
        assertEquals("Sara Khan", RentalService.customerName("U002"));
        assertEquals("-", RentalService.customerName("U999"));
    }

    @Test
    public void rentalCountCountsBookingsButNotCancelledOnes() {
        assertEquals(1, RentalService.rentalCount("U002"));
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        assertEquals(2, RentalService.rentalCount("U002"));
        RentalService.cancelBooking(b.getId());
        assertEquals(1, RentalService.rentalCount("U002"));
    }
}
