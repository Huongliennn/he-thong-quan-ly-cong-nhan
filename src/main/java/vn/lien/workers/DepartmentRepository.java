package vn.lien.workers;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long> { boolean existsByCodeAndIdNot(String code,Long id); }
