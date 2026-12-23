package carrental.service;

import carrental.model.Booking;
import carrental.model.Customer;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ReportServiceTest extends ServiceTestBase {

    private List<String> export() throws IOException {
        File out = new File(tmp.getRoot(), "report.csv");
        RentalService.exportCsv(out);
        return Files.readAllLines(out.toPath(), StandardCharsets.UTF_8);
    }

    private static String lineWith(List<String> lines, String text) {
        for (String l : lines) {
            if (l.contains(text)) return l;
        }
        throw new AssertionError("No CSV line contains: " + text);
    }

    // ----------------------------------------------------------------- stats

    @Test
    public void statsOnSampleData() {
        RentalService.Stats s = RentalService.stats();
        assertEquals(9, s.totalCars);
        assertEquals(6, s.available);
        assertEquals(2, s.rented);
        assertEquals(1, s.maintenance);
        assertEquals(2, s.active);
        assertEquals(1, s.overdue);
        assertEquals(2, s.completed);
        assertEquals(837.5, s.revenue, 0.001);
        assertEquals(142.5, s.lateFees, 0.001);
    }

    @Test
    public void returningARentalUpdatesTheStats() {
        RentalService.returnCar("B0002", today);
        RentalService.Stats s = RentalService.stats();
        assertEquals(1, s.active);
        assertEquals(0, s.overdue);
        assertEquals(3, s.completed);
        assertEquals(1047.5, s.revenue, 0.001);
        assertEquals(232.5, s.lateFees, 0.001);
        assertEquals(7, s.available);
        assertEquals(1, s.rented);
    }

    @Test
    public void cancelledBookingsAreNotRevenue() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.cancelBooking(b.getId());
        assertEquals(837.5, RentalService.stats().revenue, 0.001);
    }

    @Test
    public void activeBookingsAreNotRevenueYet() {
        RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        assertEquals(837.5, RentalService.stats().revenue, 0.001);
        assertEquals(3, RentalService.stats().active);
    }

    // ---------------------------------------------------------------- grouped

    @Test
    public void revenueByCategoryListsHighestFirst() {
        List<RentalService.ReportRow> rows = RentalService.revenueByCategory();
        assertEquals(2, rows.size());
        assertEquals("SUV", rows.get(0).label);
        assertEquals(617.5, rows.get(0).revenue, 0.001);
        assertEquals("Sedan", rows.get(1).label);
        assertEquals(220.0, rows.get(1).revenue, 0.001);
    }

    @Test
    public void revenueByVehicleListsHighestFirst() {
        List<RentalService.ReportRow> rows = RentalService.revenueByVehicle();
        assertEquals("Toyota Fortuner", rows.get(0).label);
        assertEquals(1, rows.get(0).count);
    }

    @Test
    public void rentalsOfTheSameCategoryAreGrouped() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        RentalService.returnCar(b.getId(), today);
        RentalService.ReportRow sedan = RentalService.revenueByCategory().get(1);
        assertEquals("Sedan", sedan.label);
        assertEquals(2, sedan.count);
        assertEquals(330.0, sedan.revenue, 0.001);
        assertEquals(2, RentalService.revenueByVehicle().get(1).count);
    }

    // ------------------------------------------------------------------- CSV

    @Test
    public void csvHasHeaderAndOneLinePerBooking() throws IOException {
        List<String> lines = export();
        assertEquals(5, lines.size());
        assertTrue(lines.get(0).startsWith("Booking,Customer,Vehicle"));
        assertTrue(lineWith(lines, "B0001").contains("Ali Raza"));
    }

    @Test
    public void csvMarksOverdueBookings() throws IOException {
        assertTrue(lineWith(export(), "B0002").endsWith("OVERDUE"));
    }

    @Test
    public void csvLeavesTheReturnDateBlankForActiveBookings() throws IOException {
        assertTrue(lineWith(export(), "B0001").contains(",,"));
    }

    @Test
    public void csvShowsTheReturnDateOfReturnedBookings() throws IOException {
        assertTrue(lineWith(export(), "B0004").contains(today.minusDays(14).toString()));
    }

    @Test
    public void csvQuotesNamesThatContainCommas() throws IOException {
        RentalService.saveCustomer(new Customer(null, "Khan, Sara", "0300-1234567", "", "LIC-30001"));
        RentalService.createBooking("U005", "C002", today, today.plusDays(1));
        assertTrue(lineWith(export(), "B0005").contains("\"Khan, Sara\""));
    }

    @Test(expected = IOException.class)
    public void csvToAMissingFolderFails() throws IOException {
        RentalService.exportCsv(new File(tmp.getRoot(), "no-such-folder/report.csv"));
    }
}
