<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Administration - Infirmerie Scolaire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body class="bg-light">
    <nav class="navbar navbar-expand-lg navbar-dark bg-warning">
        <div class="container">
            <a class="navbar-brand fw-bold text-dark" href="${pageContext.request.contextPath}/">
                <i class="bi bi-hospital"></i> Infirmerie Scolaire
            </a>
            <div class="navbar-nav ms-auto">
                <span class="nav-link text-dark">
                    <i class="bi bi-person-circle"></i> ${sessionScope.userName}
                </span>
                <a class="nav-link text-dark" href="${pageContext.request.contextPath}/logout">
                    <i class="bi bi-box-arrow-right"></i> Deconnexion
                </a>
            </div>
        </div>
    </nav>

    <div class="container mt-4">
        <div class="row mb-4">
            <div class="col">
                <div class="card bg-warning">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-gear"></i> Tableau de bord Administration</h5>
                        <p class="mb-0">Vue d'ensemble des statistiques de l'infirmerie</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Statistics Cards -->
        <div class="row g-4 mb-4">
            <div class="col-md-3">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body text-center">
                        <div class="display-4 text-primary mb-2">
                            <i class="bi bi-calendar-check"></i>
                        </div>
                        <h3 class="fw-bold text-primary">${todayReservations}</h3>
                        <p class="text-muted mb-0">Reservations aujourd'hui</p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body text-center">
                        <div class="display-4 text-success mb-2">
                            <i class="bi bi-heart-pulse"></i>
                        </div>
                        <h3 class="fw-bold text-success">${todayConsultations}</h3>
                        <p class="text-muted mb-0">Consultations effectuees</p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body text-center">
                        <div class="display-4 text-warning mb-2">
                            <i class="bi bi-file-earmark-text"></i>
                        </div>
                        <h3 class="fw-bold text-warning">${todayAttestations}</h3>
                        <p class="text-muted mb-0">Attestations delivrees</p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body text-center">
                        <div class="display-4 text-info mb-2">
                            <i class="bi bi-prescription2"></i>
                        </div>
                        <h3 class="fw-bold text-info">${todayOrdonnances}</h3>
                        <p class="text-muted mb-0">Ordonnances emises</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Chart -->
        <div class="row">
            <div class="col-12">
                <div class="card shadow-sm">
                    <div class="card-header bg-white">
                        <h5 class="mb-0"><i class="bi bi-graph-up"></i> Consultations mensuelles (${java.time.Year.now()})</h5>
                    </div>
                    <div class="card-body">
                        <canvas id="monthlyChart" height="100"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Monthly chart
        const ctx = document.getElementById('monthlyChart').getContext('2d');
        const monthlyData = {
            <c:forEach var="entry" items="${monthlyData}" varStatus="status">
                "${entry.key}": ${entry.value}<c:if test="${!status.last}">,</c:if>
            </c:forEach>
        };
        
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: Object.keys(monthlyData),
                datasets: [{
                    label: 'Consultations',
                    data: Object.values(monthlyData),
                    backgroundColor: 'rgba(54, 162, 235, 0.5)',
                    borderColor: 'rgba(54, 162, 235, 1)',
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            stepSize: 1
                        }
                    }
                },
                plugins: {
                    legend: {
                        display: false
                    }
                }
            }
        });
    </script>
</body>
</html>
