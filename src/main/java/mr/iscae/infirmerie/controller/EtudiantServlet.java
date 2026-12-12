package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mr.iscae.infirmerie.model.Etudiant;
import mr.iscae.infirmerie.model.Reservation;
import mr.iscae.infirmerie.service.AuthService;
import mr.iscae.infirmerie.service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/etudiant")
public class EtudiantServlet extends HttpServlet {
    private AuthService authService;
    private ReservationService reservationService;

    @Override
    public void init() throws ServletException {
        authService = new AuthService();
        reservationService = new ReservationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?role=ETUDIANT");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (!"ETUDIANT".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            Etudiant etudiant = authService.findEtudiantByUtilisateurId(userId);
            if (etudiant == null) {
                response.sendRedirect(request.getContextPath() + "/logout");
                return;
            }

            // Get student's reservations
            List<Reservation> mesReservations = reservationService.findByEtudiantId(etudiant.getId());
            
            // Get today's queue (all reservations for today)
            List<Reservation> fileAttente = reservationService.findTodayApproved();

            request.setAttribute("etudiant", etudiant);
            request.setAttribute("mesReservations", mesReservations);
            request.setAttribute("fileAttente", fileAttente);

            request.getRequestDispatcher("/WEB-INF/views/etudiant/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement du dashboard", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?role=ETUDIANT");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String action = request.getParameter("action");

        try {
            if ("reserver".equals(action)) {
                Etudiant etudiant = authService.findEtudiantByUtilisateurId(userId);
                if (etudiant != null) {
                    try {
                        reservationService.createReservation(etudiant.getId());
                        request.setAttribute("success", "Reservation envoyee avec succes!");
                    } catch (SQLException e) {
                        request.setAttribute("error", e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Erreur lors de la reservation");
        }

        doGet(request, response);
    }
}
