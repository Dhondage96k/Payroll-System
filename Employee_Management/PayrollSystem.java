import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

// ------------------ Employee ------------------
class Employee {
    private int id;
    private String name;
    private BigDecimal basicSalary;
    private String department;

    public Employee(int id, String name, BigDecimal basicSalary, String department) {
        this.id = id;
        this.name = name;
        this.basicSalary = basicSalary;
        this.department = department;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBasicSalary() { return basicSalary; }
    public String getDepartment() { return department; }
}

// ------------------ SalaryComponent ------------------
enum ComponentType { ALLOWANCE, DEDUCTION }

class SalaryComponent {
    private String name;
    private ComponentType type;
    private BigDecimal amount;

    public SalaryComponent(String name, ComponentType type, BigDecimal amount) {
        this.name = name;
        this.type = type;
        this.amount = amount;
    }

    public ComponentType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getName() { return name; }
}

// ------------------ Payroll ------------------
class Payroll {
    private Employee employee;
    private BigDecimal gross;
    private BigDecimal tax;
    private BigDecimal net;
    private LocalDate date;

    public Payroll(Employee employee, BigDecimal gross, BigDecimal tax, BigDecimal net) {
        this.employee = employee;
        this.gross = gross;
        this.tax = tax;
        this.net = net;
        this.date = LocalDate.now();
    }

    @Override
    public String toString() {
        return "Payroll{" +
                "Employee=" + employee.getName() +
                ", Gross=" + gross +
                ", Tax=" + tax +
                ", Net=" + net +
                ", Date=" + date +
                '}';
    }
}

// ------------------ PayrollCalculator ------------------
class PayrollCalculator {
    public static Payroll calculate(Employee emp, List<SalaryComponent> components) {
        // Allowances
        BigDecimal allowances = components.stream()
                .filter(c -> c.getType() == ComponentType.ALLOWANCE)
                .map(SalaryComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Deductions
        BigDecimal deductions = components.stream()
                .filter(c -> c.getType() == ComponentType.DEDUCTION)
                .map(SalaryComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Gross
        BigDecimal gross = emp.getBasicSalary().add(allowances);

        // Tax (simple 10% of gross for demo)
        BigDecimal tax = gross.multiply(BigDecimal.valueOf(0.10));

        // Net = gross - tax - deductions
        BigDecimal net = gross.subtract(tax).subtract(deductions);

        return new Payroll(emp, gross, tax, net);
    }
}

// ------------------ Main ------------------
public class PayrollSystem {
    public static void main(String[] args) {
        // Employees
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Rohit", new BigDecimal("30000"), "IT"),
                new Employee(2, "Sneha", new BigDecimal("40000"), "HR"),
                new Employee(3, "Amit", new BigDecimal("50000"), "Finance")
        );

        // Salary components map
        Map<Integer, List<SalaryComponent>> empComponents = new HashMap<>();
        empComponents.put(1, Arrays.asList(
                new SalaryComponent("HRA", ComponentType.ALLOWANCE, new BigDecimal("5000")),
                new SalaryComponent("PF", ComponentType.DEDUCTION, new BigDecimal("2000"))
        ));
        empComponents.put(2, Arrays.asList(
                new SalaryComponent("Bonus", ComponentType.ALLOWANCE, new BigDecimal("6000")),
                new SalaryComponent("PF", ComponentType.DEDUCTION, new BigDecimal("2500"))
        ));
        empComponents.put(3, Arrays.asList(
                new SalaryComponent("Travel", ComponentType.ALLOWANCE, new BigDecimal("4000")),
                new SalaryComponent("PF", ComponentType.DEDUCTION, new BigDecimal("3000"))
        ));

        // Multithreading: calculate payrolls in parallel
        ExecutorService service = Executors.newFixedThreadPool(3);
        List<Future<Payroll>> results = new ArrayList<>();

        for (Employee e : employees) {
            results.add(service.submit(() -> 
                PayrollCalculator.calculate(e, empComponents.get(e.getId()))
            ));
        }

        service.shutdown();

        // Display results
        results.forEach(f -> {
            try {
                System.out.println(f.get());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
