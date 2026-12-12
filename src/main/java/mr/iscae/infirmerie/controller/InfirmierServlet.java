package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mr.iscae.infirmerie.model.Consultation;
import mr.iscae.infirmerie.model.Reservation;
import mr.iscae.infirmerie.service.ConsultationService;
import mr.iscae.infirmerie.service.ReservationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/infirmier")
public class InfirmierServlet extends HttpServlet {
    private ReservationService reservationService;
    private ConsultationService consultationService;

    @Override
    public void init() throws ServletException {
        reservationService = new ReservationService();
        consultationService = new ConsultationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?role=INFIRMIER");
            return;
        }

        String role = (String) session.getAttribute("role");
        if (!"INFIRMIER".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            // Get accepted reservations (ready for consultation)
            List<Reservation> aConsulter = reservationService.findTodayAccepted();
            
            // Get today's completed consultations
            List<Consultation> consultations = consultationService.findTodayConsultations();

            request.setAttribute("aConsulter", aConsulter);
            request.setAttribute("consultations", consultations);

            request.getRequestDispatcher("/WEB-INF/views/infirmier/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement du dashboard", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"INFIRMIER".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login?role=INFIRMIER");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String action = request.getParameter("action");
        String reservationIdStr = request.getParameter("reservationId");

        if (reservationIdStr == null || reservationIdStr.isEmpty()) {
            doGet(request, response);
            return;
        }

        Long reservationId = Long.parseLong(reservationIdStr);

        try {
            if ("consulter".equals(action)) {
                String diagnostic = request.getParameter("diagnostic");
                String ordonnance = request.getParameter("ordonnance");
                boolean attestation = "on".equals(request.getParameter("attestation"));
                String motifAttestation = request.getParameter("motifAttestation");
                String dateExamenStr = request.getParameter("dateExamenManque");
                
                LocalDate dateExamenManque = null;
                if (dateExamenStr != null && !dateExamenStr.isEmpty()) {
                    dateExamenManque = LocalDate.parse(dateExamenStr);
                }

                consultationService.createConsultation(reservationId, diagnostic, ordonnance,
                        attestation, motifAttestation, dateExamenManque, userId);
                
                request.setAttribute("success", "Consultation enregistree avec succes!");
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Erreur: " + e.getMessage());
        }

        doGet(request, response);
    }
}
