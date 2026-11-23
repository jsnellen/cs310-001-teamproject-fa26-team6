# Time and Attendance System

This is our team project for CS 310 (Fall 2026) at Jacksonville State University. We are Team 6.

Team members: Kunal Khadka, Dhanraj Sah, Mohammad Shazadul Hasan, Gaurav Duwedi, Jamal Stone

## What it does

This is a Java library for a time and attendance system at a manufacturing company. It saves employee punches in a MySQL database, adjusts them using the shift rules (rounding, grace period, dock penalty, lunch), and works out hours worked and absenteeism. It can also give reports and punch data as JSON. We only built the library, so there is no user interface.

## What you need

- Java JDK (we developed with version 25)
- MySQL server (it must be running) and the MySQL client or Workbench
- NetBeans, or another IDE that can run JUnit 4 tests
- These libraries on the classpath: JUnit 4, Hamcrest 1, MySQL Connector/J, and json-simple

## Setting it up

1. Import the database file `tas_fa26_v2.sql`. In the MySQL client, run `source` followed by the path to the file. This creates a database called `tas_fa26_v2`.
2. Create the MySQL user for the project and give it access. Use the username and password from the course setup instructions:

```
create user '<username>'@'localhost' identified by '<password>';
grant select, insert, update, delete on tas_fa26_v2.* to '<username>'@'localhost';
```

If the user already exists from the earlier version of the database, you only need the `grant` line.

3. Make sure `dao.properties` in the `dao` package points to `tas_fa26_v2` and uses that user.
4. Open the project in NetBeans and add the libraries listed above.

## Running it

Make sure MySQL is running first, or every test will fail with a connection error. Run `Main` to check the database connection. It prints a test badge if everything is set up right. To run the tests, right-click the project in NetBeans and choose Test. They should all pass.

## Where things are

- `src/edu/jsu/mcis/cs310/tas_fa26`: the model classes
- `src/edu/jsu/mcis/cs310/tas_fa26/dao`: the DAO classes, `DAOUtility`, `ReportDAO`, and `dao.properties`
- `test/edu/jsu/mcis/cs310/tas_fa26`: the JUnit tests
