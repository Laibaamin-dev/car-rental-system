package carrental.service;

import carrental.model.Booking;
import carrental.model.Car;
import carrental.model.Customer;

import java.io.FileOutputStream;
import java.io.IOException;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PersistenceTest extends ServiceTestBase {

    /** Simulates closing and reopening the program: forget memory, reload from the file. */
    private void restart() {
        DataStore.useFile(dataFile, false);
    }

    @Test
    public void firstRunCreatesTheDataFile() {
        RentalService.cars();
        assertTrue(dataFile.exists());
    }

    @Test
    public void addedVehicleSurvivesRestart() {
        RentalService.saveCar(newCar("KEEP-001"));
        restart();
        assertEquals(10, RentalService.cars().size());
        assertNotNull(RentalService.findCar("C010"));
    }

    @Test
    public void editedVehicleSurvivesRestart() {
        RentalService.saveCar(new Car("C002", "Honda", "Civic", "Sedan", 2022, "ABC-102", 5, 61));
        restart();
        assertEquals(61, RentalService.findCar("C002").getDailyRate(), 0.001);
    }

    @Test
    public void addedCustomerSurvivesRestart() {
        Customer c = newCustomer();
        RentalService.saveCustomer(c);
        restart();
        assertEquals("Zain Ahmed", RentalService.findCustomer("U005").getName());
    }

    @Test
    public void bookingAndCarStatusSurviveRestart() {
        Booking b = RentalService.createBooking("U002", "C002", today, today.plusDays(2));
        restart();
        assertNotNull(RentalService.findBooking(b.getId()));
        assertEquals(Car.Status.RENTED, RentalService.findCar("C002").getStatus());
    }

    @Test
    public void deletedVehicleStaysDeletedAfterRestart() {
        RentalService.deleteCar("C009");
        restart();
        assertEquals(8, RentalService.cars().size());
    }

    @Test
    public void idsKeepCountingAfterRestart() {
        RentalService.saveCar(newCar("ID-001"));
        restart();
        Car second = newCar("ID-002");
        RentalService.saveCar(second);
        assertEquals("C011", second.getId());
    }

    @Test
    public void damagedDataFileFallsBackToSampleData() throws IOException {
        RentalService.cars();
        try (FileOutputStream out = new FileOutputStream(dataFile)) {
            out.write("this is not a saved store".getBytes("UTF-8"));
        }
        restart();
        assertEquals(9, RentalService.cars().size());
    }

    @Test
    public void startingWithoutADataFileLoadsSampleData() {
        restart();
        assertEquals(9, RentalService.cars().size());
        assertEquals(4, RentalService.customers().size());
        assertEquals(4, RentalService.bookings().size());
    }
}
