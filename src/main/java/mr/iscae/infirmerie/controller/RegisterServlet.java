package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mr.iscae.infirmerie.model.Utilisateur;
import mr.iscae.infirmerie.service.AuthService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private AuthService authService;

    @Override
    public void init() throws ServletException {
        authService = new AuthService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String nom = request.getParameter("nom");
        String prenom = request.getParameter("prenom");
        String matricule = request.getParameter("matricule");
        String classe = request.getParameter("classe");

        // Validation
        if (password == null || !password.equals(confirmPassword)) {
            request.setAttribute("error", "Les mots de passe ne correspondent pas");
            forwardWithData(request, response, email, nom, prenom, matricule, classe);
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("error", "Le mot de passe doit contenir au moins 6 caracteres");
            forwardWithData(request, response, email, nom, prenom, matricule, classe);
            return;
        }

        try {
            Utilisateur user = authService.register(email, password, nom, prenom, matricule, classe);
            request.setAttribute("success", "Compte cree avec succes! Vous pouvez maintenant vous connecter.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", e.getMessage());
            forwardWithData(request, response, email, nom, prenom, matricule, classe);
        }
    }

    private void forwardWithData(HttpServletRequest request, HttpServletResponse response,
                                  String email, String nom, String prenom, String matricule, String classe)
            throws ServletException, IOException {
        request.setAttribute("email", email);
        request.setAttribute("nom", nom);
        request.setAttribute("prenom", prenom);
        request.setAttribute("matricule", matricule);
        request.setAttribute("classe", classe);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }
}
