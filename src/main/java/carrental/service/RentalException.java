package carrental.service;

/** Thrown when a business rule is broken (invalid input, car unavailable, etc.). */
public class RentalException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RentalException(String message) { super(message); }
}
