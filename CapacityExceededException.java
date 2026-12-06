package com.mycompany.libyanheritageproject;

/**
 * Exception raised when a heritage site reaches its daily visitor limit.
 *
 * @author Student 03463
 */
public class CapacityExceededException extends Exception {

    /**
     * Creates a new capacity exceeded exception with a detail message.
     *
     * @param message explanation of the capacity limit error
     */
    public CapacityExceededException(String message) {
        super(message);
    }
}
