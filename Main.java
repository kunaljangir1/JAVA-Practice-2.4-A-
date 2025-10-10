import java.sql.*;
import java.util.*;

// ===== Model =====
class Employee {
    private int empId;
    private String name;
    private double salary;

    public Employee() {}
    public Employee(int empId, String name, double salary) {
        this.empId = empId;
        this.name = name;
        this.salary = salary;
    }

    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
}

// ===== Data Access Object (DAO) =====
class EmployeeDAO {
    private String url = "jdbc:mysql://localhost:3306/CompanyDB";
    private String username = "root";      // Change as needed
    private String password = "password";  // Change as needed

    public EmployeeDAO() {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { e.printStackTrace(); }
    }

    // CREATE
    public void addEmployee(Employee emp) {
        String sql = "INSERT INTO Employee (EmpID, Name, Salary) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, emp.getEmpId());
            stmt.setString(2, emp.getName());
            stmt.setDouble(3, emp.getSalary());
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // READ
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM Employee";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("EmpID"),
                        rs.getString("Name"),
                        rs.getDouble("Salary")
                );
                employees.add(emp);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return employees;
    }

    // UPDATE
    public void updateEmployee(Employee emp) {
        String sql = "UPDATE Employee SET Name=?, Salary=? WHERE EmpID=?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, emp.getName());
            stmt.setDouble(2, emp.getSalary());
            stmt.setInt(3, emp.getEmpId());
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // DELETE
    public void deleteEmployee(int empId) {
        String sql = "DELETE FROM Employee WHERE EmpID=?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, empId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}

// ===== View =====
class EmployeeView {
    public void printEmployeeDetails(List<Employee> employees) {
        System.out.println("EmpID\tName\tSalary");
        for (Employee emp : employees) {
            System.out.println(emp.getEmpId() + "\t" + emp.getName() + "\t" + emp.getSalary());
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}

// ===== Controller =====
class EmployeeController {
    private EmployeeDAO model;
    private EmployeeView view;

    public EmployeeController(EmployeeDAO model, EmployeeView view) {
        this.model = model;
        this.view = view;
    }

    public void addEmployee(Employee emp) {
        model.addEmployee(emp);
        view.showMessage("Employee added successfully!");
    }

    public void updateEmployee(Employee emp) {
        model.updateEmployee(emp);
        view.showMessage("Employee updated successfully!");
    }

    public void deleteEmployee(int empId) {
        model.deleteEmployee(empId);
        view.showMessage("Employee deleted successfully!");
    }

    public void displayAllEmployees() {
        List<Employee> employees = model.getAllEmployees();
        view.printEmployeeDetails(employees);
    }
}

// ===== Main Program =====
public class Main {
    public static void main(String[] args) {
        EmployeeDAO model = new EmployeeDAO();
        EmployeeView view = new EmployeeView();
        EmployeeController controller = new EmployeeController(model, view);

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Employee Management ===");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Update Employee");
            System.out.println("4. Delete Employee");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter EmpID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Salary: ");
                    double salary = sc.nextDouble();
                    sc.nextLine();
                    controller.addEmployee(new Employee(id, name, salary));
                    break;

                case 2:
                    controller.displayAllEmployees();
                    break;

                case 3:
                    System.out.print("Enter EmpID to update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter New Name: ");
                    String newName = sc.nextLine();
                    System.out.print("Enter New Salary: ");
                    double newSalary = sc.nextDouble();
                    sc.nextLine();
                    controller.updateEmployee(new Employee(updateId, newName, newSalary));
                    break;

                case 4:
                    System.out.print("Enter EmpID to delete: ");
                    int deleteId = sc.nextInt();
                    sc.nextLine();
                    controller.deleteEmployee(deleteId);
                    break;

                case 5:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 5);

        sc.close();
    }
}
