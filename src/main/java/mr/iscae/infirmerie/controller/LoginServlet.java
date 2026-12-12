package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mr.iscae.infirmerie.model.Role;
import mr.iscae.infirmerie.model.Utilisateur;
import mr.iscae.infirmerie.service.AuthService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private AuthService authService;

    @Override
    public void init() throws ServletException {
        authService = new AuthService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = request.getParameter("role");
        request.setAttribute("selectedRole", role);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String expectedRole = request.getParameter("role");

        try {
            Utilisateur user = authService.authenticate(email, password);

            if (user != null) {
                // Verify role matches
                if (expectedRole != null && !expectedRole.isEmpty() && 
                    !user.getRole().name().equals(expectedRole)) {
                    request.setAttribute("error", "Acces non autorise pour ce role");
                    request.setAttribute("selectedRole", expectedRole);
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                    return;
                }

                HttpSession session = request.getSession();
                session.setAttribute("userId", user.getId());
                session.setAttribute("role", user.getRole().name());
                session.setAttribute("userName", user.getNomComplet());

                // Redirect based on role
                String redirectPath = switch (user.getRole()) {
                    case ETUDIANT -> "/etudiant";
                    case SECRETAIRE -> "/secretaire";
                    case INFIRMIER -> "/infirmier";
                    case ADMIN -> "/admin";
                };
                response.sendRedirect(request.getContextPath() + redirectPath);
            } else {
                request.setAttribute("error", "Email ou mot de passe incorrect");
                request.setAttribute("selectedRole", expectedRole);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de l'authentification", e);
        }
    }
}
