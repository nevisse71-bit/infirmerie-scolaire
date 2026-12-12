package mr.iscae.infirmerie.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthFilter implements Filter {
    
    // Paths that don't require authentication
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/", "/index.jsp", "/login", "/register", "/logout"
    );
    
    // Static resources
    private static final List<String> STATIC_EXTENSIONS = Arrays.asList(
            ".css", ".js", ".png", ".jpg", ".jpeg", ".gif", ".ico", ".woff", ".woff2"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        String path = request.getServletPath();
        
        // Allow public paths
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Allow static resources
        if (isStaticResource(path)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        
        // Check role-based access
        String role = (String) session.getAttribute("role");
        if (!isAuthorized(path, role)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        
        chain.doFilter(request, response);
    }
    
    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.contains(path) || path.isEmpty();
    }
    
    private boolean isStaticResource(String path) {
        for (String ext : STATIC_EXTENSIONS) {
            if (path.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isAuthorized(String path, String role) {
        if (role == null) {
            return false;
        }
        
        // Role-specific paths
        if (path.startsWith("/etudiant")) {
            return "ETUDIANT".equals(role);
        }
        if (path.startsWith("/secretaire")) {
            return "SECRETAIRE".equals(role);
        }
        if (path.startsWith("/infirmier")) {
            return "INFIRMIER".equals(role);
        }
        if (path.startsWith("/admin")) {
            return "ADMIN".equals(role);
        }
        
        // Download ordonnance - accessible by student, nurse, and admin
        if (path.startsWith("/download-ordonnance")) {
            return Arrays.asList("ETUDIANT", "INFIRMIER", "ADMIN").contains(role);
        }
        
        return true;
    }
}
