
package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.EmployeeDAO;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Additional tests for EmployeeDAO create, update, and delete.
 *
 * @author Dhanraj Sah
 */
public class Version2_EmployeeDAOEdgeCaseTest {

    @Test
    public void testCreateNullEmployee() {

        DAOFactory factory = new DAOFactory("tas.jdbc");
        EmployeeDAO employeeDAO = factory.getEmployeeDAO();

        assertNull(employeeDAO.create(null));
    }

    @Test
    public void testUpdateNullEmployee() {

        DAOFactory factory = new DAOFactory("tas.jdbc");
        EmployeeDAO employeeDAO = factory.getEmployeeDAO();

        assertFalse(employeeDAO.update(null));
    }

    @Test
    public void testDeleteNonexistentEmployee() {

        DAOFactory factory = new DAOFactory("tas.jdbc");
        EmployeeDAO employeeDAO = factory.getEmployeeDAO();

        assertFalse(employeeDAO.delete(-1));
    }
}
