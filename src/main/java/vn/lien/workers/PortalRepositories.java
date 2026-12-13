package vn.lien.workers;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface AccountRepository extends JpaRepository<Account,Long>{Optional<Account> findByUsername(String username);}
interface ShiftRepository extends JpaRepository<Shift,Long>{}
interface AssignmentRepository extends JpaRepository<Assignment,Long>{}
interface AttendanceRepository extends JpaRepository<Attendance,Long>{Optional<Attendance> findByAssignmentId(Long id);}
interface WorkRequestRepository extends JpaRepository<WorkRequest,Long>{}
interface PayrollRepository extends JpaRepository<Payroll,Long>{Optional<Payroll> findByWorkerIdAndPeriod(Long id,String period);}
interface PaySettingsRepository extends JpaRepository<PaySettings,Long>{}
