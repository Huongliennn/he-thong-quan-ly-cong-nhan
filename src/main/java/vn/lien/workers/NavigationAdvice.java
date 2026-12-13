package vn.lien.workers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** One navigation model shared by the portal and the existing CRUD pages. */
@ControllerAdvice
public class NavigationAdvice {
    @ModelAttribute
    public void navigation(HttpServletRequest request, Authentication authentication, Model model) {
        String path = request.getServletPath();
        String active = "overview";
        if (path.startsWith("/workers")) active = "workers";
        else if (path.startsWith("/departments")) active = "departments";
        else if (path.startsWith("/portal")) {
            String tab = request.getParameter("tab");
            if (tab != null) active = tab;
        }
        boolean hr = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_HR"));
        boolean manager = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER"));
        model.addAttribute("menuHr", hr);
        model.addAttribute("menuUsername", authentication == null ? "" : authentication.getName());
        model.addAttribute("menuRole", hr ? "Nhân sự" : manager ? "Quản đốc" : "Công nhân");
        model.addAttribute("menuActive", active);
    }
}
