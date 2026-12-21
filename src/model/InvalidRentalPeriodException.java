package model;
import java.time.LocalDate;
public class InvalidRentalPeriodException extends Exception {
    public InvalidRentalPeriodException(String message) { super(message); }
}

