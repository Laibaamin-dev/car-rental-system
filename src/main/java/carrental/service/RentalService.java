package carrental.service;

import carrental.model.Booking;
import carrental.model.Car;
import carrental.model.Customer;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Business logic layer. The UI only talks to this class, never to DataStore directly. */
public final class RentalService {
    public static final String CURRENCY = "$";
    public static final double LATE_FEE_MULTIPLIER = 1.5;
    public static final String[] CATEGORIES = {"Hatchback", "Sedan", "SUV", "Luxury", "Sports"};

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    private RentalService() { }

    private static DataStore db() { return DataStore.get(); }

    // ---------------------------------------------------------------- helpers

    public static boolean authenticate(String user, String pass) {
        return ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass);
    }

    public static String money(double v) {
        return String.format("%s%,.2f", CURRENCY, v);
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new RentalException("Enter dates as yyyy-MM-dd, for example " + LocalDate.now() + ".");
        }
    }

    // ------------------------------------------------------------------- cars

    public static List<Car> cars() { return new ArrayList<Car>(db().getCars()); }

    public static List<Car> availableCars() {
        List<Car> out = new ArrayList<Car>();
        for (Car c : db().getCars()) {
            if (c.getStatus() == Car.Status.AVAILABLE) out.add(c);
        }
        return out;
    }

    public static Car findCar(String id) {
        for (Car c : db().getCars()) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public static String carName(String id) {
        Car c = findCar(id);
        return c == null ? "-" : c.getFullName();
    }

    /** Adds a car (draft id is null) or updates an existing one. */
    public static void saveCar(Car draft) {
        if (draft.getBrand().trim().isEmpty() || draft.getModel().trim().isEmpty()) {
            throw new RentalException("Brand and model are required.");
        }
        if (draft.getPlate().trim().isEmpty()) {
            throw new RentalException("Plate number is required.");
        }
        if (draft.getYear() < 1990 || draft.getYear() > LocalDate.now().getYear() + 1) {
            throw new RentalException("Enter a realistic model year.");
        }
        if (draft.getSeats() < 1 || draft.getSeats() > 15) {
            throw new RentalException("Seats must be between 1 and 15.");
        }
        if (draft.getDailyRate() <= 0) {
            throw new RentalException("Daily rate must be greater than zero.");
        }
        for (Car other : db().getCars()) {
            boolean samePlate = other.getPlate().equalsIgnoreCase(draft.getPlate().trim());
            if (samePlate && !other.getId().equals(draft.getId())) {
                throw new RentalException("Another vehicle already uses plate " + draft.getPlate() + ".");
            }
        }
        if (draft.getId() == null) {
            draft.setId(db().nextCarId());
            db().getCars().add(draft);
        } else {
            Car cur = findCar(draft.getId());
            cur.setBrand(draft.getBrand().trim());
            cur.setModel(draft.getModel().trim());
            cur.setCategory(draft.getCategory());
            cur.setYear(draft.getYear());
            cur.setPlate(draft.getPlate().trim());
            cur.setSeats(draft.getSeats());
            cur.setDailyRate(draft.getDailyRate());
        }
        db().save();
    }

    public static void deleteCar(String id) {
        for (Booking b : db().getBookings()) {
            if (b.getCarId().equals(id) && b.getStatus() == Booking.Status.ACTIVE) {
                throw new RentalException("This vehicle has an active booking. Process the return first.");
            }
        }
        db().getCars().remove(findCar(id));
        db().save();
    }

    public static void toggleMaintenance(String id) {
        Car c = findCar(id);
        if (c.getStatus() == Car.Status.RENTED) {
            throw new RentalException("This vehicle is rented out. Process the return first.");
        }
        c.setStatus(c.getStatus() == Car.Status.MAINTENANCE ? Car.Status.AVAILABLE : Car.Status.MAINTENANCE);
        db().save();
    }

    // -------------------------------------------------------------- customers

    public static List<Customer> customers() { return new ArrayList<Customer>(db().getCustomers()); }

    public static Customer findCustomer(String id) {
        for (Customer c : db().getCustomers()) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public static String customerName(String id) {
        Customer c = findCustomer(id);
        return c == null ? "-" : c.getName();
    }

    public static int rentalCount(String customerId) {
        int n = 0;
        for (Booking b : db().getBookings()) {
            if (b.getCustomerId().equals(customerId) && b.getStatus() != Booking.Status.CANCELLED) n++;
        }
        return n;
    }

    public static void saveCustomer(Customer draft) {
        if (draft.getName().trim().isEmpty()) {
            throw new RentalException("Customer name is required.");
        }
        if (!draft.getPhone().trim().matches("[0-9+\\- ]{7,20}")) {
            throw new RentalException("Enter a valid phone number (digits, spaces, + or -).");
        }
        if (!draft.getEmail().trim().isEmpty() && !draft.getEmail().contains("@")) {
            throw new RentalException("Enter a valid email address.");
        }
        if (draft.getLicenseNo().trim().isEmpty()) {
            throw new RentalException("Driving licence number is required.");
        }
        if (draft.getId() == null) {
            draft.setId(db().nextCustomerId());
            db().getCustomers().add(draft);
        } else {
            Customer cur = findCustomer(draft.getId());
            cur.setName(draft.getName().trim());
            cur.setPhone(draft.getPhone().trim());
            cur.setEmail(draft.getEmail().trim());
            cur.setLicenseNo(draft.getLicenseNo().trim());
        }
        db().save();
    }

    public static void deleteCustomer(String id) {
        for (Booking b : db().getBookings()) {
            if (b.getCustomerId().equals(id) && b.getStatus() == Booking.Status.ACTIVE) {
                throw new RentalException("This customer has an active rental. Process the return first.");
            }
        }
        db().getCustomers().remove(findCustomer(id));
        db().save();
    }

    // --------------------------------------------------------------- bookings

    public static List<Booking> bookings() {
        List<Booking> out = new ArrayList<Booking>(db().getBookings());
        Collections.reverse(out);
        return out;
    }

    public static List<Booking> activeBookings() {
        List<Booking> out = new ArrayList<Booking>();
        for (Booking b : bookings()) {
            if (b.getStatus() == Booking.Status.ACTIVE) out.add(b);
        }
        return out;
    }

    public static Booking findBooking(String id) {
        for (Booking b : db().getBookings()) {
            if (b.getId().equals(id)) return b;
        }
        return null;
    }

    public static boolean isOverdue(Booking b) {
        return b.getStatus() == Booking.Status.ACTIVE && LocalDate.now().isAfter(b.getEndDate());
    }

    public static String displayStatus(Booking b) {
        return isOverdue(b) ? "OVERDUE" : b.getStatus().name();
    }

    public static Booking createBooking(String customerId, String carId, LocalDate start, LocalDate end) {
        Customer cu = findCustomer(customerId);
        Car car = findCar(carId);
        if (cu == null || car == null) {
            throw new RentalException("Select a customer and a vehicle.");
        }
        if (car.getStatus() != Car.Status.AVAILABLE) {
            throw new RentalException(car.getFullName() + " is not available right now.");
        }
        if (start.isBefore(LocalDate.now())) {
            throw new RentalException("Pick-up date can't be in the past.");
        }
        if (end.isBefore(start)) {
            throw new RentalException("Return date can't be before the pick-up date.");
        }
        Booking b = new Booking(db().nextBookingId(), carId, customerId, start, end, car.getDailyRate());
        car.setStatus(Car.Status.RENTED);
        db().getBookings().add(b);
        db().save();
        return b;
    }

    public static long lateDays(Booking b, LocalDate returnDate) {
        return Math.max(0, ChronoUnit.DAYS.between(b.getEndDate(), returnDate));
    }

    public static double lateFee(Booking b, LocalDate returnDate) {
        return lateDays(b, returnDate) * b.getDailyRate() * LATE_FEE_MULTIPLIER;
    }

    public static Booking returnCar(String bookingId, LocalDate returnDate) {
        Booking b = findBooking(bookingId);
        if (b == null || b.getStatus() != Booking.Status.ACTIVE) {
            throw new RentalException("Select an active rental to return.");
        }
        if (returnDate.isBefore(b.getStartDate())) {
            throw new RentalException("Return date can't be before the pick-up date.");
        }
        b.setLateFee(lateFee(b, returnDate));
        b.setReturnDate(returnDate);
        b.setStatus(Booking.Status.RETURNED);
        Car car = findCar(b.getCarId());
        if (car != null) car.setStatus(Car.Status.AVAILABLE);
        db().save();
        return b;
    }

    public static void cancelBooking(String bookingId) {
        Booking b = findBooking(bookingId);
        if (b == null || b.getStatus() != Booking.Status.ACTIVE) {
            throw new RentalException("Only active bookings can be cancelled.");
        }
        b.setStatus(Booking.Status.CANCELLED);
        Car car = findCar(b.getCarId());
        if (car != null) car.setStatus(Car.Status.AVAILABLE);
        db().save();
    }

    // ---------------------------------------------------------------- reports

    /** Snapshot of headline numbers for the dashboard and reports. */
    public static final class Stats {
        public int totalCars, available, rented, maintenance, active, overdue, completed;
        public double revenue, lateFees;
    }

    public static Stats stats() {
        Stats s = new Stats();
        for (Car c : db().getCars()) {
            s.totalCars++;
            if (c.getStatus() == Car.Status.AVAILABLE) s.available++;
            else if (c.getStatus() == Car.Status.RENTED) s.rented++;
            else s.maintenance++;
        }
        for (Booking b : db().getBookings()) {
            if (b.getStatus() == Booking.Status.ACTIVE) {
                s.active++;
                if (isOverdue(b)) s.overdue++;
            } else if (b.getStatus() == Booking.Status.RETURNED) {
                s.completed++;
                s.revenue += b.getTotal();
                s.lateFees += b.getLateFee();
            }
        }
        return s;
    }

    /** One line of a grouped report. */
    public static final class ReportRow {
        public final String label;
        public int count;
        public double revenue;

        ReportRow(String label) { this.label = label; }
    }

    private static List<ReportRow> group(boolean byCategory) {
        Map<String, ReportRow> map = new LinkedHashMap<String, ReportRow>();
        for (Booking b : db().getBookings()) {
            if (b.getStatus() != Booking.Status.RETURNED) continue;
            Car car = findCar(b.getCarId());
            if (car == null) continue;
            String key = byCategory ? car.getCategory() : car.getFullName();
            ReportRow row = map.get(key);
            if (row == null) {
                row = new ReportRow(key);
                map.put(key, row);
            }
            row.count++;
            row.revenue += b.getTotal();
        }
        List<ReportRow> rows = new ArrayList<ReportRow>(map.values());
        Collections.sort(rows, new Comparator<ReportRow>() {
            @Override
            public int compare(ReportRow a, ReportRow b) { return Double.compare(b.revenue, a.revenue); }
        });
        return rows;
    }

    public static List<ReportRow> revenueByCategory() { return group(true); }

    public static List<ReportRow> revenueByVehicle() { return group(false); }

    public static void exportCsv(File file) throws IOException {
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            out.println("Booking,Customer,Vehicle,Pick-up,Return due,Returned,Days,Rental,Late fee,Total,Status");
            for (Booking b : db().getBookings()) {
                out.println(csv(b.getId()) + "," + csv(customerName(b.getCustomerId())) + ","
                        + csv(carName(b.getCarId())) + "," + b.getStartDate() + "," + b.getEndDate() + ","
                        + (b.getReturnDate() == null ? "" : b.getReturnDate().toString()) + ","
                        + b.getDays() + "," + b.getBaseCost() + "," + b.getLateFee() + ","
                        + b.getTotal() + "," + displayStatus(b));
            }
        }
    }

    private static String csv(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
