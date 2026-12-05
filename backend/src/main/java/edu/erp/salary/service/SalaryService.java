package edu.erp.salary.service;

import edu.erp.salary.dto.*;
import edu.erp.salary.entity.Employee;
import edu.erp.salary.entity.EmployeeSalary;
import edu.erp.salary.exception.BusinessRuleException;
import edu.erp.salary.exception.NotFoundException;
import edu.erp.salary.repository.DepartmentRepository;
import edu.erp.salary.repository.EmployeeRepository;
import edu.erp.salary.repository.EmployeeSalaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Business logic for use case 6.4: Faculty Disburse Salary. */
@Service
@Transactional(readOnly = true)
public class SalaryService {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final EmployeeRepository employees;
    private final EmployeeSalaryRepository salaries;
    private final DepartmentRepository departments;
    private final ErpProperties props;
    private final Clock clock;

    public SalaryService(EmployeeRepository employees, EmployeeSalaryRepository salaries,
                         DepartmentRepository departments, ErpProperties props, Clock clock) {
        this.employees = employees;
        this.salaries = salaries;
        this.departments = departments;
        this.props = props;
        this.clock = clock;
    }

    public List<DepartmentView> listDepartments() {
        return departments.findAll().stream()
                .filter(d -> !d.getName().equalsIgnoreCase(props.adminDepartment()))
                .map(d -> new DepartmentView(d.getDepartmentId(), d.getName()))
                .sorted(Comparator.comparing(DepartmentView::name))
                .toList();
    }

    public List<FacultySalaryView> listFaculty(Integer departmentId) {
        if (departmentId != null && !departments.existsById(departmentId)) {
            throw new NotFoundException("Department " + departmentId + " does not exist");
        }
        YearMonth thisMonth = YearMonth.now(clock);
        return employees.findFaculty(props.facultyTitles(), departmentId).stream()
                .map(e -> toView(e, thisMonth))
                .toList();
    }

    @Transactional
    public FacultySalaryView updateSalary(Integer employeeId, BigDecimal newSalary) {
        Employee faculty = getFaculty(employeeId);
        faculty.setSalary(newSalary);
        return toView(faculty, YearMonth.now(clock));
    }

    /**
     * Pays each selected faculty member their current salary for the month of the payment date.
     * All or nothing: if any one of them cannot be paid, nobody is paid and the reasons are returned.
     */
    @Transactional
    public DisburseResult disburse(DisburseRequest request) {
        LocalDate payDate = request.paymentDate() != null ? request.paymentDate() : LocalDate.now(clock);
        YearMonth month = YearMonth.from(payDate);
        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(request.employeeIds()));

        Map<Integer, Employee> found = employees.findAllById(ids).stream()
                .collect(Collectors.toMap(Employee::getEmployeeId, Function.identity()));
        List<Integer> missing = ids.stream().filter(id -> !found.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new NotFoundException("No employee found with id(s) " + missing);
        }

        Set<Integer> alreadyPaid = new HashSet<>(
                salaries.findPaidEmployeeIds(ids, month.atDay(1), month.atEndOfMonth()));

        Map<String, String> problems = new LinkedHashMap<>();
        for (Integer id : ids) {
            Employee e = found.get(id);
            String key = id + " (" + e.getFullName() + ")";
            if (!isFaculty(e)) {
                problems.put(key, "is not a faculty member");
            } else if (e.getSalary() == null || e.getSalary().signum() <= 0) {
                problems.put(key, "has no salary set");
            } else if (alreadyPaid.contains(id)) {
                problems.put(key, "has already been paid for " + month.format(MONTH));
            }
        }
        if (!problems.isEmpty()) {
            throw new BusinessRuleException(
                    "Salary was not disbursed. Fix these and try again.", problems);
        }

        String description = request.description() == null || request.description().isBlank()
                ? "Salary for " + month.format(MONTH)
                : request.description().trim();

        List<EmployeeSalary> saved = salaries.saveAll(ids.stream()
                .map(id -> new EmployeeSalary(found.get(id), payDate, found.get(id).getSalary(), description))
                .toList());

        BigDecimal total = saved.stream().map(EmployeeSalary::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DisburseResult(payDate, saved.size(), total,
                saved.stream().map(SalaryPaymentView::of).toList());
    }

    public List<SalaryPaymentView> history(Integer employeeId) {
        if (employeeId != null) {
            getFaculty(employeeId);
        }
        return salaries.findFacultyHistory(employeeId, props.facultyTitles()).stream()
                .map(SalaryPaymentView::of).toList();
    }

    /** Salary history of the logged-in faculty member. */
    public List<SalaryPaymentView> myHistory(Integer employeeId) {
        return history(employeeId);
    }

    public boolean isFaculty(Employee e) {
        return props.facultyTitles().contains(e.getTitle());
    }

    private Employee getFaculty(Integer employeeId) {
        Employee e = employees.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("No employee found with id " + employeeId));
        if (!isFaculty(e)) {
            throw new BusinessRuleException(e.getFullName() + " is not a faculty member");
        }
        return e;
    }

    private FacultySalaryView toView(Employee e, YearMonth thisMonth) {
        LocalDate last = salaries.findLastPaymentDate(e.getEmployeeId());
        boolean paidThisMonth = last != null && YearMonth.from(last).equals(thisMonth);
        return new FacultySalaryView(e.getEmployeeId(), e.getFullName(), e.getEmail(), e.getTitle(),
                e.getDepartment().getName(), e.getSalary(), last, paidThisMonth);
    }
}
