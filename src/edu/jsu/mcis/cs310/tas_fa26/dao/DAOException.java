package edu.jsu.mcis.cs310.tas_fa26.dao;

/**
 * <p>An unchecked exception thrown when a database operation fails.</p>
 * @author Dhanraj Sah, Mohammad Shazadul Hasan, Kunal Khadka, Gaurav Duwedi, Jamal Stone
 */
public class DAOException extends RuntimeException {

    /**
     * <p>Creates a DAOException with the given message.</p>
     * @param message the error message
     */
    public DAOException(String message) {
        super(message);
    }

}
