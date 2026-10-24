package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p> The types of employee: part-time or full time.</p>
 */
public enum EmployeeType {

    /**
     * <p>A temporary or part-time employee.</p>
     */
    PART_TIME("Temporary / Part-Time"),
    /**
     * <p>A full-time employee.</p>
     */
    FULL_TIME("Full-Time");
    /**
     * <p>The description of this employee type.</p>
     */
    private final String description;

    /**
     * <p>Creates an employee type.</p>
     * @param d the description
     */
    private EmployeeType(String d) {
        description = d;
    }

    /**
     * <p>Returns the description this employee type.</p>
     * @return the description
     */
    @Override
    public String toString() {
        return description;
    }
    
}
