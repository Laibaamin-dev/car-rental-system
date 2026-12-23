package carrental.service;

import carrental.model.Car;
import carrental.model.Customer;

import java.io.File;
import java.time.LocalDate;

import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Every service test starts from the same fresh sample data, stored in a temporary file,
 * so tests never touch the real carrental-data.dat and never affect each other.
 *
 * Sample data used by the tests:
 *   Cars      C001 Corolla (rented), C002 Civic $55, C003 Cultus (rented), C004 Fortuner $95,
 *             C005 Tucson, C006 Sportage, C007 Mercedes (maintenance), C008 BMW, C009 Porsche $320
 *   Customers U001 Ali, U002 Sara, U003 Usman, U004 Hira
 *   Bookings  B0001 active (Ali, C001), B0002 overdue (Usman, C003),
 *             B0003 returned (Sara, C002), B0004 returned (Hira, C004)
 */
public abstract class ServiceTestBase {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    protected File dataFile;
    protected final LocalDate today = LocalDate.now();

    @Before
    public void freshSampleData() {
        dataFile = new File(tmp.getRoot(), "test-data.dat");
        DataStore.useFile(dataFile, true);
    }

    protected static Car newCar(String plate) {
        return new Car(null, "Test", "Model", "Sedan", 2024, plate, 5, 50);
    }

    protected static Customer newCustomer() {
        return new Customer(null, "Zain Ahmed", "0304-5678901", "zain@example.com", "LIC-20001");
    }

    /** Runs the action and checks it is refused with a RentalException whose message contains the text. */
    protected static void assertRejected(Runnable action, String messagePart) {
        try {
            action.run();
            fail("Expected a RentalException containing: " + messagePart);
        } catch (RentalException ex) {
            assertTrue("Message was: " + ex.getMessage(),
                    ex.getMessage().toLowerCase().contains(messagePart.toLowerCase()));
        }
    }
}
