package edu.erp.salary.repository;

import edu.erp.salary.entity.EmployeeSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface EmployeeSalaryRepository extends JpaRepository<EmployeeSalary, Integer> {

    /** Ids of the given employees who already have a payment between from and to (inclusive). */
    @Query("""
            select distinct s.employee.employeeId from EmployeeSalary s
            where s.employee.employeeId in :ids and s.paymentDate between :from and :to
            """)
    List<Integer> findPaidEmployeeIds(@Param("ids") Collection<Integer> ids,
                                      @Param("from") LocalDate from,
                                      @Param("to") LocalDate to);

    @Query("""
            select s from EmployeeSalary s join fetch s.employee e join fetch e.department
            where (:employeeId is null or e.employeeId = :employeeId)
              and e.title in :titles
            order by s.paymentDate desc, e.firstName
            """)
    List<EmployeeSalary> findFacultyHistory(@Param("employeeId") Integer employeeId,
                                            @Param("titles") Collection<String> titles);

    @Query("select max(s.paymentDate) from EmployeeSalary s where s.employee.employeeId = :employeeId")
    LocalDate findLastPaymentDate(@Param("employeeId") Integer employeeId);
}
