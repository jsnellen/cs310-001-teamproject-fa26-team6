package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.io.*;
import java.util.Properties;

/**
 * <p>Reads database settings from the dao.properties file.</p>
 * @author Dhanraj Sah, Mohammad Shazadul Hasan, Kunal Khadka, Gaurav Duwedi, Jamal Stone
 */

public class DAOProperties {

    /**
     * <p>The name of the properties file.</p>
     */
    private static final String PROPERTIES_FILE = "dao.properties";
    
    /**
     * <p>The properties loaded from the properties file.</p>
     */
    private static final Properties PROPERTIES = new Properties();

    /**
     * <p>The prefix added to each property key, such as "tas.jdbc".</p>
     */
    private final String prefix;

    // Loads the properties file when the class is first used.
    static {

        try {

            InputStream file = DAOProperties.class.getResourceAsStream(PROPERTIES_FILE);
            PROPERTIES.load(file);

        } catch (IOException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * <p>Creates a DAOProperties object that looks up keys under the given
     * prefix.</p>
     * @param prefix the prefix of the property keys
     */

    public DAOProperties(String prefix) {

        this.prefix = prefix;

    }

    /**
     * <p>Gets the value of a property, using the prefix and the key.</p>
     * @param key the property key, without the prefix
     * @return the property value, or null if it is missing or blank
     */
    public String getProperty(String key) {

        String fullKey = prefix + "." + key;
        String property = PROPERTIES.getProperty(fullKey);

        if (property == null || property.trim().length() == 0) {
            property = null;
        }

        return property;

    }

}
