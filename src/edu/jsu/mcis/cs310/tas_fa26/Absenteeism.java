package edu.jsu.mcis.cs310.tas_fa26;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * <p>Stores one employee's absenteeism percentage for a pay period.</p>
 * @author Mohammad
 */

public class Absenteeism {
    
    /**
    * <p>The employee this record belongs to.</p>
    */
    private final Employee employee;
    
    /**
     * <p>The start of the pay period.</p>
     */
    private final LocalDate payperiod;
    
    /**
     * <p>The absenteeism percentage for the pay period.</p>
     */
    private final BigDecimal percentage;

    /**
     * <p>Creates an absenteeism record. The date is adjusted to
     * the start of its pay period.</p>
     * @param employee the employee
     * @param payperiod a date within the pay period
     * @param percentage the absenteeism percentage
     */
    public Absenteeism(Employee employee, LocalDate payperiod,
            BigDecimal percentage) {

        this.employee = employee;
        this.payperiod = payperiod.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        this.percentage = percentage;
    }

    /**
     * <p>Gets the employee.</p>
     * @return the employee
     */
    public Employee getEmployee() {
        return employee;
    }

    /**
     * <p>Gets the start of the pay period.</p>
     * @return the pay period start date
     */
    public LocalDate getPayperiod() {
        return payperiod;
    }

    /**
     * <p>Gets the absenteeism percentage.</p>
     * @return the percentage
     */
    public BigDecimal getPercentage() {
        return percentage;
    }

    /**
     * <p>Formats this record as a string.
     * Returns the badge ID, pay period start date, and absenteeism
     * percentage as a string.</p>
     * @return the formatted string
     */
    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM-dd-yyyy");

        return "#" + employee.getBadge().getId()+ " (Pay Period Starting "+ payperiod.format(formatter)+ "): " + percentage.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString() + "%";
    }
}
    