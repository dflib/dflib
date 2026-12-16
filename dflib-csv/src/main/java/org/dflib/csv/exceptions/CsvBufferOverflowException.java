package org.dflib.csv.exceptions;

/**
 * Thrown when a CSV record exceeds the scanner's character buffer limit.
 */
public class CsvBufferOverflowException extends CsvParseException {

    /**
     * Creates a new exception with the specified message.
     *
     * @param message exception detail message
     */
    public CsvBufferOverflowException(String message) {
        super(message);
    }
}
