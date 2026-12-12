package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mr.iscae.infirmerie.model.Reservation;
import mr.iscae.infirmerie.model.StatutReservation;
import mr.iscae.infirmerie.service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

@WebServlet("/secretaire")
public class SecretaireServlet extends HttpServlet {
    private ReservationService reservationService;

    @Override
    public void init() throws ServletException {
        reservationService = new ReservationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?role=SECRETAIRE");
            return;
        }

        String role = (String) session.getAttribute("role");
        if (!"SECRETAIRE".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            // Get pending reservations
            List<Reservation> enAttente = reservationService.findTodayPending();
            
            // Get approved reservations
            List<Reservation> acceptees = reservationService.findTodayApproved();

            request.setAttribute("enAttente", enAttente);
            request.setAttribute("acceptees", acceptees);

            request.getRequestDispatcher("/WEB-INF/views/secretaire/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement du dashboard", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"SECRETAIRE".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login?role=SECRETAIRE");
            return;
        }

        String action = request.getParameter("action");
        String reservationIdStr = request.getParameter("reservationId");

        if (reservationIdStr == null || reservationIdStr.isEmpty()) {
            doGet(request, response);
            return;
        }

        Long reservationId = Long.parseLong(reservationIdStr);

        try {
            switch (action) {
                case "approuver":
                    String numeroStr = request.getParameter("numero");
                    String heureStr = request.getParameter("heureRdv");
                    if (numeroStr != null && heureStr != null && !numeroStr.isEmpty() && !heureStr.isEmpty()) {
                        int numero = Integer.parseInt(numeroStr);
                        LocalTime heureRdv = LocalTime.parse(heureStr);
                        reservationService.approveReservation(reservationId, numero, heureRdv);
                        request.setAttribute("success", "Reservation approuvee!");
                    }
                    break;
                case "refuser":
                    reservationService.refuseReservation(reservationId);
                    request.setAttribute("success", "Reservation refusee.");
                    break;
                case "en_cours":
                    reservationService.startConsultation(reservationId);
                    request.setAttribute("success", "Statut mis a jour: En cours");
                    break;
                case "terminee":
                    reservationService.finishConsultation(reservationId);
                    request.setAttribute("success", "Statut mis a jour: Terminee");
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Erreur: " + e.getMessage());
        }

        doGet(request, response);
    }
}
