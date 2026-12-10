package com.mycompany.libyanheritageproject;

/**
 * Exception raised when a ticket is not found, cancelled, expired, or already scanned.
 *
 * @author Student 03463
 */
public class InvalidTicketException extends Exception {

    /**
     * Creates a new invalid ticket exception with a detail message.
     *
     * @param message explanation of why the ticket cannot be accepted
     */
    public InvalidTicketException(String message) {
        super(message);
    }
}
