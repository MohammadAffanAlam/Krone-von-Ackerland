package edu.kit.kastel.commandhandler;

/**
 * An exception class for any errors in the execution of commands.
 * @author uurce
 */
public class CommandExecutionException extends Exception {
    /**
     * Creates an exception for an error that occurs when running a command.
     * @param message The error message to be outputted
     */
    public CommandExecutionException(String message) {
        super(message);
    }
}
