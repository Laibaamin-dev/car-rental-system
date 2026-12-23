package carrental.service;

import carrental.model.Booking;
import carrental.model.Car;
import carrental.model.Customer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistence layer. Keeps all data in memory and saves it to a single file
 * (carrental-data.dat) next to the application. To move to a database later,
 * replace this class and keep RentalService as it is.
 */
public final class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static File file = new File("carrental-data.dat");
    private static DataStore instance;

    private final List<Car> cars = new ArrayList<Car>();
    private final List<Customer> customers = new ArrayList<Customer>();
    private final List<Booking> bookings = new ArrayList<Booking>();
    private int carSeq = 1;
    private int customerSeq = 1;
    private int bookingSeq = 1;

    private DataStore() { }

    public static synchronized DataStore get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    /**
     * Test hook: point the store at another file and forget the loaded data.
     * With fresh = true the file is deleted first, so the next get() starts from sample data.
     * With fresh = false the next get() reloads whatever is in the file (simulates a restart).
     */
    public static synchronized void useFile(File f, boolean fresh) {
        file = f;
        if (fresh && f.exists()) {
            f.delete();
        }
        instance = null;
    }

    private static DataStore load() {
        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                return (DataStore) in.readObject();
            } catch (Exception ex) {
                System.err.println("Could not read " + file + ", starting with sample data: " + ex);
            }
        }
        DataStore ds = new DataStore();
        ds.seed();
        ds.save();
        return ds;
    }

    public synchronized void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(this);
        } catch (IOException ex) {
            System.err.println("Could not save data: " + ex);
        }
    }

    public List<Car> getCars() { return cars; }
    public List<Customer> getCustomers() { return customers; }
    public List<Booking> getBookings() { return bookings; }

    public String nextCarId() { return String.format("C%03d", carSeq++); }
    public String nextCustomerId() { return String.format("U%03d", customerSeq++); }
    public String nextBookingId() { return String.format("B%04d", bookingSeq++); }

    private Car addCar(String brand, String model, String cat, int year, String plate, int seats, double rate) {
        Car c = new Car(nextCarId(), brand, model, cat, year, plate, seats, rate);
        cars.add(c);
        return c;
    }

    private Customer addCustomer(String name, String phone, String email, String lic) {
        Customer c = new Customer(nextCustomerId(), name, phone, email, lic);
        customers.add(c);
        return c;
    }

    private Booking addBooking(Customer cu, Car car, int startOffset, int endOffset) {
        LocalDate today = LocalDate.now();
        Booking b = new Booking(nextBookingId(), car.getId(), cu.getId(),
                today.plusDays(startOffset), today.plusDays(endOffset), car.getDailyRate());
        bookings.add(b);
        return b;
    }

    /** Sample data so the application looks alive the first time it runs. */
    private void seed() {
        Car corolla = addCar("Toyota", "Corolla", "Sedan", 2023, "ABC-101", 5, 45);
        Car civic = addCar("Honda", "Civic", "Sedan", 2022, "ABC-102", 5, 55);
        Car cultus = addCar("Suzuki", "Cultus", "Hatchback", 2022, "ABC-103", 4, 30);
        Car fortuner = addCar("Toyota", "Fortuner", "SUV", 2023, "ABC-104", 7, 95);
        addCar("Hyundai", "Tucson", "SUV", 2024, "ABC-105", 5, 80);
        addCar("Kia", "Sportage", "SUV", 2023, "ABC-106", 5, 75);
        Car merc = addCar("Mercedes", "C-Class", "Luxury", 2024, "ABC-107", 5, 150);
        addCar("BMW", "5 Series", "Luxury", 2024, "ABC-108", 5, 175);
        addCar("Porsche", "911", "Sports", 2023, "ABC-109", 2, 320);
        merc.setStatus(Car.Status.MAINTENANCE);

        Customer ali = addCustomer("Ali Raza", "0300-1234567", "ali.raza@example.com", "LIC-10021");
        Customer sara = addCustomer("Sara Khan", "0301-2345678", "sara.khan@example.com", "LIC-10022");
        Customer usman = addCustomer("Usman Tariq", "0302-3456789", "usman.tariq@example.com", "LIC-10023");
        Customer hira = addCustomer("Hira Malik", "0303-4567890", "hira.malik@example.com", "LIC-10024");

        LocalDate today = LocalDate.now();

        Booking active = addBooking(ali, corolla, -2, 2);
        corolla.setStatus(Car.Status.RENTED);

        Booking overdue = addBooking(usman, cultus, -6, -2);
        cultus.setStatus(Car.Status.RENTED);

        Booking done1 = addBooking(sara, civic, -12, -8);
        done1.setReturnDate(today.plusDays(-8));
        done1.setStatus(Booking.Status.RETURNED);

        Booking done2 = addBooking(hira, fortuner, -20, -15);
        done2.setReturnDate(today.plusDays(-14));
        done2.setLateFee(95 * 1.5);
        done2.setStatus(Booking.Status.RETURNED);

        if (active == null || overdue == null) {
            throw new IllegalStateException();
        }
    }
}
