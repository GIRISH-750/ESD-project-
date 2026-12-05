package edu.erp.salary.repository;

import edu.erp.salary.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("select e from Employee e join fetch e.department where lower(e.email) = lower(:email)")
    Optional<Employee> findByEmailIgnoreCase(@Param("email") String email);

    /** Faculty = employees whose title is one of the configured faculty titles. */
    @Query("""
            select e from Employee e join fetch e.department d
            where e.title in :titles and (:departmentId is null or d.departmentId = :departmentId)
            order by d.name, e.firstName, e.lastName
            """)
    List<Employee> findFaculty(@Param("titles") Collection<String> titles,
                               @Param("departmentId") Integer departmentId);
}
