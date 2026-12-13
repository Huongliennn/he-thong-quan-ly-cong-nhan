package vn.lien.workers;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
/** Check the database on each request so an account lock also stops existing sessions. */
class AccountSessionFilter extends OncePerRequestFilter {
 private final AccountRepository accounts;
 AccountSessionFilter(AccountRepository accounts){this.accounts=accounts;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth!=null&&auth.isAuthenticated()&&!(auth instanceof AnonymousAuthenticationToken)){
   Account a=accounts.findByUsername(auth.getName()).orElse(null);
   if(a==null||!a.enabled){SecurityContextHolder.clearContext();if(request.getSession(false)!=null)request.getSession(false).invalidate();response.sendError(403,"Tài khoản không hoạt động");return;}
  }
  chain.doFilter(request,response);
 }
}
