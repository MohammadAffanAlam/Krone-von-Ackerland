package edu.kit.kastel;

/**
 * An exception class for any errors in reading arguments from program start.
 * @author uurce
 */
public class ArgumentReadException extends Exception {
    /**
     * Creates an exception for an error that occurs when reading arguments from program start.
     * @param message The error message to be outputted
     */
    public ArgumentReadException(String message) {
        super(message);
    }
}
