package carrental.service;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuthenticationTest {

    @Test
    public void adminWithCorrectPasswordIsAccepted() {
        assertTrue(RentalService.authenticate("admin", "admin123"));
    }

    @Test
    public void wrongPasswordIsRejected() {
        assertFalse(RentalService.authenticate("admin", "wrong"));
    }

    @Test
    public void wrongUsernameIsRejected() {
        assertFalse(RentalService.authenticate("someone", "admin123"));
    }

    @Test
    public void emptyCredentialsAreRejected() {
        assertFalse(RentalService.authenticate("", ""));
    }

    @Test
    public void passwordIsCaseSensitive() {
        assertFalse(RentalService.authenticate("admin", "ADMIN123"));
    }

    @Test
    public void usernameIsCaseSensitive() {
        assertFalse(RentalService.authenticate("Admin", "admin123"));
    }
}
