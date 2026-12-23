package carrental.service;

import carrental.model.Car;

import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class VehicleServiceTest extends ServiceTestBase {

    @Test
    public void sampleDataHasNineVehicles() {
        assertEquals(9, RentalService.cars().size());
    }

    @Test
    public void addedVehicleGetsNextIdAndAppearsInList() {
        Car c = newCar("NEW-001");
        RentalService.saveCar(c);
        assertEquals("C010", c.getId());
        assertEquals(10, RentalService.cars().size());
        assertNotNull(RentalService.findCar("C010"));
    }

    @Test
    public void addedVehicleStartsAvailable() {
        Car c = newCar("NEW-002");
        RentalService.saveCar(c);
        assertEquals(Car.Status.AVAILABLE, RentalService.findCar(c.getId()).getStatus());
    }

    @Test
    public void editChangesFields() {
        Car edit = new Car("C002", "Honda", "Civic", "Sedan", 2022, "ABC-102", 5, 60);
        RentalService.saveCar(edit);
        assertEquals(60, RentalService.findCar("C002").getDailyRate(), 0.001);
    }

    @Test
    public void editKeepsTheCurrentStatus() {
        Car edit = new Car("C007", "Mercedes", "C-Class", "Luxury", 2024, "ABC-107", 5, 160);
        RentalService.saveCar(edit);
        assertEquals(Car.Status.MAINTENANCE, RentalService.findCar("C007").getStatus());
    }

    @Test
    public void duplicatePlateIsRejected() {
        assertRejected(() -> RentalService.saveCar(newCar("ABC-101")), "plate");
    }

    @Test
    public void duplicatePlateCheckIgnoresCase() {
        assertRejected(() -> RentalService.saveCar(newCar("abc-101")), "plate");
    }

    @Test
    public void carCanKeepItsOwnPlateWhenEdited() {
        Car edit = new Car("C001", "Toyota", "Corolla", "Sedan", 2023, "ABC-101", 5, 47);
        RentalService.saveCar(edit);
        assertEquals(47, RentalService.findCar("C001").getDailyRate(), 0.001);
    }

    @Test
    public void blankBrandIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, " ", "X", "SUV", 2024, "P-1", 5, 50)), "brand");
    }

    @Test
    public void blankModelIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "", "SUV", 2024, "P-2", 5, 50)), "model");
    }

    @Test
    public void blankPlateIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, " ", 5, 50)), "plate");
    }

    @Test
    public void yearBefore1990IsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 1985, "P-3", 5, 50)), "year");
    }

    @Test
    public void yearTooFarInTheFutureIsRejected() {
        int future = today.getYear() + 5;
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", future, "P-4", 5, 50)), "year");
    }

    @Test
    public void zeroSeatsIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, "P-5", 0, 50)), "seats");
    }

    @Test
    public void sixteenSeatsIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, "P-6", 16, 50)), "seats");
    }

    @Test
    public void zeroRateIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, "P-7", 5, 0)), "rate");
    }

    @Test
    public void negativeRateIsRejected() {
        assertRejected(() -> RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, "P-8", 5, -10)), "rate");
    }

    @Test
    public void rejectedVehicleIsNotAdded() {
        try {
            RentalService.saveCar(new Car(null, "X", "Y", "SUV", 2024, "P-9", 5, 0));
        } catch (RentalException expected) {
            // ignored on purpose
        }
        assertEquals(9, RentalService.cars().size());
    }

    @Test
    public void deleteRemovesAnAvailableVehicle() {
        RentalService.deleteCar("C009");
        assertNull(RentalService.findCar("C009"));
        assertEquals(8, RentalService.cars().size());
    }

    @Test
    public void deleteIsRefusedWhenVehicleHasActiveBooking() {
        assertRejected(() -> RentalService.deleteCar("C001"), "active booking");
        assertNotNull(RentalService.findCar("C001"));
    }

    @Test
    public void maintenanceCanBeSwitchedOnAndOff() {
        RentalService.toggleMaintenance("C002");
        assertEquals(Car.Status.MAINTENANCE, RentalService.findCar("C002").getStatus());
        RentalService.toggleMaintenance("C002");
        assertEquals(Car.Status.AVAILABLE, RentalService.findCar("C002").getStatus());
    }

    @Test
    public void rentedVehicleCannotGoToMaintenance() {
        assertRejected(() -> RentalService.toggleMaintenance("C001"), "rented");
    }

    @Test
    public void availableListHasOnlyAvailableVehicles() {
        List<Car> list = RentalService.availableCars();
        assertEquals(6, list.size());
        for (Car c : list) {
            assertEquals(Car.Status.AVAILABLE, c.getStatus());
        }
    }

    @Test
    public void carNameReturnsFullNameOrDash() {
        assertEquals("Honda Civic", RentalService.carName("C002"));
        assertEquals("-", RentalService.carName("C999"));
    }

    @Test
    public void findCarReturnsNullForUnknownId() {
        assertNull(RentalService.findCar("C999"));
        assertTrue(RentalService.cars().size() > 0);
    }
}
