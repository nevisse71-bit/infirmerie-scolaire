package mr.iscae.infirmerie.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mr.iscae.infirmerie.service.StatsService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private StatsService statsService;

    @Override
    public void init() throws ServletException {
        statsService = new StatsService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?role=ADMIN");
            return;
        }

        String role = (String) session.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            // Get today's statistics
            int todayReservations = statsService.getTodayReservations();
            int todayConsultations = statsService.getTodayConsultations();
            int todayAttestations = statsService.getTodayAttestations();
            int todayOrdonnances = statsService.getTodayOrdonnances();
            
            // Get monthly data for chart
            Map<String, Integer> monthlyData = statsService.getMonthlyConsultations();

            request.setAttribute("todayReservations", todayReservations);
            request.setAttribute("todayConsultations", todayConsultations);
            request.setAttribute("todayAttestations", todayAttestations);
            request.setAttribute("todayOrdonnances", todayOrdonnances);
            request.setAttribute("monthlyData", monthlyData);

            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement des statistiques", e);
        }
    }
}
