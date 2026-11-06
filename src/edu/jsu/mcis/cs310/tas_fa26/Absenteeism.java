package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * <p>Stores one employee's absenteeism percentage for a pay period.</p>
 * @author Mohammad
 */
public class Absenteeism implements Jsonable {

    /** <p>The employee this record belongs to.</p> */
    private final Employee employee;
    /** <p>The start of the pay period.</p> */
    private final LocalDate payperiod;
    /** <p>The absenteeism percentage for the pay period.</p> */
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

    /** @return the employee */
    public Employee getEmployee() {
        return employee;
    }

    /** @return the pay period start date */
    public LocalDate getPayperiod() {
        return payperiod;
    }

    /** @return the percentage */
    public BigDecimal getPercentage() {
        return percentage;
    }

    /** Returns this absenteeism record as JSON. */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /** Writes JSON with the nested employee object. */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        json.put("payperiod", payperiod.format(
                DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        // Preserve four decimal places, as in the professor's JSON example.
        json.put("percentage", percentage.setScale(4, RoundingMode.HALF_UP));
        json.put("employee", employee);
        return json;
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
