package vn.lien.workers;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
@Controller public class WebController {
 private final DepartmentRepository departments;private final WorkerRepository workers;private final ManagementService service;
 public WebController(DepartmentRepository d,WorkerRepository w,ManagementService s){departments=d;workers=w;service=s;}
 @GetMapping("/login") String login(){return "login";}
 @GetMapping("/") String home(Model m){m.addAttribute("workerCount",workers.count());m.addAttribute("departmentCount",departments.count());return "home";}
 @GetMapping("/departments") String departments(@RequestParam(defaultValue="") String q,Model m){String key=q.trim().toLowerCase(java.util.Locale.ROOT);m.addAttribute("items",departments.findAll().stream().filter(d->(d.getCode()+" "+d.getName()).toLowerCase(java.util.Locale.ROOT).contains(key)).toList());m.addAttribute("q",q);return "departments";}
 @GetMapping("/workers") String workers(@RequestParam(defaultValue="") String q,@RequestParam(required=false) Long departmentId,Model m){String key=q.trim().toLowerCase(java.util.Locale.ROOT);m.addAttribute("items",workers.findAll().stream().filter(w->(w.getCode()+" "+w.getName()+" "+w.getPhone()).toLowerCase(java.util.Locale.ROOT).contains(key)).filter(w->departmentId==null||w.getDepartment().getId().equals(departmentId)).toList());m.addAttribute("departments",departments.findAll());m.addAttribute("departmentId",departmentId);m.addAttribute("q",q);return "workers";}
 @GetMapping("/departments/new") String newDepartment(Model m){m.addAttribute("department",new Department());return "department-form";}
 @GetMapping("/departments/{id}/edit") String editDepartment(@PathVariable Long id,Model m){m.addAttribute("department",service.department(id));return "department-form";}
 @PostMapping("/departments/save") String saveDepartment(@Valid @ModelAttribute Department department,BindingResult r,RedirectAttributes a){if(departments.existsByCodeAndIdNot(department.getCode(),department.getId()==null?-1L:department.getId()))r.rejectValue("code","duplicate","Mã phòng ban đã tồn tại");if(r.hasErrors())return "department-form";try{service.saveDepartment(department);}catch(DataIntegrityViolationException e){r.rejectValue("code","duplicate","Mã phòng ban đã tồn tại");return "department-form";}a.addFlashAttribute("success","Đã lưu phòng ban.");return "redirect:/departments";}
 @GetMapping("/workers/new") String newWorker(Model m){m.addAttribute("worker",new Worker());m.addAttribute("departments",departments.findAll());return "worker-form";}
 @GetMapping("/workers/{id}/edit") String editWorker(@PathVariable Long id,Model m){m.addAttribute("worker",service.worker(id));m.addAttribute("departments",departments.findAll());return "worker-form";}
 @PostMapping("/workers/save") String saveWorker(@Valid @ModelAttribute Worker worker,BindingResult r,Model m,RedirectAttributes a){if(workers.existsByCodeAndIdNot(worker.getCode(),worker.getId()==null?-1L:worker.getId()))r.rejectValue("code","duplicate","Mã công nhân đã tồn tại");if(r.hasErrors()){m.addAttribute("departments",departments.findAll());return "worker-form";}try{service.saveWorker(worker);}catch(DataIntegrityViolationException e){r.rejectValue("code","duplicate","Mã công nhân trùng hoặc phòng ban không còn tồn tại");m.addAttribute("departments",departments.findAll());return "worker-form";}a.addFlashAttribute("success","Đã lưu công nhân.");return "redirect:/workers";}
 @PostMapping("/workers/{id}/delete") String deleteWorker(@PathVariable Long id,RedirectAttributes a){try{service.deleteWorker(id);a.addFlashAttribute("success","Đã xóa công nhân.");}catch(DataIntegrityViolationException e){a.addFlashAttribute("error","Hồ sơ đã có tài khoản, chấm công hoặc lương. Hãy chuyển trạng thái Ngừng làm trong mục Hợp đồng để giữ lịch sử.");}return "redirect:/workers";}
 @PostMapping("/departments/{id}/delete") String deleteDepartment(@PathVariable Long id,RedirectAttributes a){try{service.deleteDepartment(id);a.addFlashAttribute("success","Đã xóa phòng ban.");}catch(IllegalArgumentException|DataIntegrityViolationException e){a.addFlashAttribute("error","Phòng ban còn công nhân, không thể xóa.");}return "redirect:/departments";}
}
