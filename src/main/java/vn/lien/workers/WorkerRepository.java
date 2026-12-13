package vn.lien.workers;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkerRepository extends JpaRepository<Worker,Long> {
 boolean existsByCodeAndIdNot(String code,Long id);
 boolean existsByDepartmentId(Long id);
}
