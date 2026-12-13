package vn.lien.workers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service @Transactional public class ManagementService {
 private final DepartmentRepository departments; private final WorkerRepository workers;
 public ManagementService(DepartmentRepository d,WorkerRepository w){departments=d;workers=w;}
 public Department department(Long id){return departments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 public Worker worker(Long id){return workers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 public void saveDepartment(Department d){if(d.getId()!=null)department(d.getId());departments.save(d);}
 public void saveWorker(Worker w){if(w.getId()!=null){Worker old=worker(w.getId());w.workerType=old.workerType;w.position=old.position;w.employmentStatus=old.employmentStatus;w.contractStart=old.contractStart;w.contractEnd=old.contractEnd;w.baseSalary=old.baseSalary;w.hourlyRate=old.hourlyRate;w.productRate=old.productRate;w.allowance=old.allowance;w.allowanceFactor=old.allowanceFactor;w.kpiBonus=old.kpiBonus;}w.setDepartment(department(w.getDepartment().getId()));workers.save(w);}
 public void deleteWorker(Long id){workers.delete(worker(id));}
 public void deleteDepartment(Long id){Department d=department(id);if(workers.existsByDepartmentId(id))throw new IllegalArgumentException("Phòng ban còn công nhân. Hãy chuyển công nhân sang phòng khác trước khi xóa.");departments.delete(d);}
}
