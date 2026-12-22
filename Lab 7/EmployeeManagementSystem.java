import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

// Lab 7 - Console JDBC application: Employee Management System (CRUD).
// Shows a menu repeatedly until the user chooses to Exit.
public class EmployeeManagementSystem {

    // Connection settings (matches the employeesdb database from setup.sql)
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "employeesdb";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private final Scanner scanner = new Scanner(System.in);
    private Connection connection;

    public static void main(String[] args) {
        new EmployeeManagementSystem().run();
    }

    private void run() {
        if (!connect()) {
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("> ");
            String choice = scanner.nextLine().trim().toUpperCase();

            switch (choice) {
                case "A":
                    insertEmployee();
                    break;
                case "B":
                    updateEmployee();
                    break;
                case "C":
                    deleteEmployee();
                    break;
                case "D":
                    displayAllEmployees();
                    break;
                case "X":
                    running = false;
                    break;
                default:
                    System.out.println("... Invalid option. Please try again.");
            }
            System.out.println();
        }

        closeConnection();
        System.out.println("... Goodbye!");
    }

    private boolean connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            connection = DriverManager.getConnection(url, USER, PASSWORD);
            System.out.println("... Connected to MySQL database " + DATABASE + ".");
            System.out.println();
            return true;
        } catch (ClassNotFoundException ex) {
            System.out.println("MySQL Connector/J driver was not found. Add mysql-connector-j-9.7.0.jar to the classpath.");
            return false;
        } catch (SQLException ex) {
            System.out.println("Connection failed: " + ex.getMessage());
            return false;
        }
    }

    private void printMenu() {
        System.out.println("EMPLOYEE MANAGEMENT SYSTEM");
        System.out.println("Please choose an action;");
        System.out.println("[A] Insert a new employee");
        System.out.println("[B] Update existing employee");
        System.out.println("[C] Delete existing employee");
        System.out.println("[D] Display all employee");
        System.out.println("[X] to Exit");
        System.out.println();
    }

    // [A] Insert a new employee
    private void insertEmployee() {
        System.out.println("  Please enter employee details:");
        System.out.print("    Emp. No   > ");
        String empNo = scanner.nextLine().trim();
        System.out.print("    Emp. Name > ");
        String empName = scanner.nextLine().trim();

        String sql = "INSERT INTO employees (emp_no, emp_name) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empNo);
            statement.setString(2, empName);
            statement.executeUpdate();
            System.out.println("... New employee has been inserted");
        } catch (SQLException ex) {
            System.out.println("... Insert failed: " + ex.getMessage());
        }
    }

    // [B] Update existing employee
    private void updateEmployee() {
        System.out.print("  Please enter the emp. no: ");
        String empNo = scanner.nextLine().trim();
        System.out.print("  Please enter new details for " + empNo + System.lineSeparator() + "    Emp. Name > ");
        String empName = scanner.nextLine().trim();

        String sql = "UPDATE employees SET emp_name = ? WHERE emp_no = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empName);
            statement.setString(2, empNo);
            int rows = statement.executeUpdate();
            if (rows > 0) {
                System.out.println("... " + empNo + " has been updated");
            } else {
                System.out.println("... No employee found with emp. no " + empNo);
            }
        } catch (SQLException ex) {
            System.out.println("... Update failed: " + ex.getMessage());
        }
    }

    // [C] Delete existing employee
    private void deleteEmployee() {
        System.out.print("  Please enter the emp. no: ");
        String empNo = scanner.nextLine().trim();

        String sql = "DELETE FROM employees WHERE emp_no = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empNo);
            int rows = statement.executeUpdate();
            if (rows > 0) {
                System.out.println("... " + empNo + " has been deleted");
            } else {
                System.out.println("... No employee found with emp. no " + empNo);
            }
        } catch (SQLException ex) {
            System.out.println("... Delete failed: " + ex.getMessage());
        }
    }

    // [D] Display all employee
    private void displayAllEmployees() {
        String sql = "SELECT emp_no, emp_name FROM employees ORDER BY emp_no";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            System.out.println("  Emp. No     Emp. Name");
            System.out.println("  -------     ---------");
            boolean any = false;
            while (resultSet.next()) {
                any = true;
                System.out.printf("  %-10s  %s%n",
                        resultSet.getString("emp_no"),
                        resultSet.getString("emp_name"));
            }
            if (!any) {
                System.out.println("  (no employees found)");
            }
        } catch (SQLException ex) {
            System.out.println("... Display failed: " + ex.getMessage());
        }
    }

    private void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ex) {
                System.out.println("Could not close connection: " + ex.getMessage());
            }
        }
    }
}
