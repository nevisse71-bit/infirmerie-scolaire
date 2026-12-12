<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Infirmerie Scolaire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        .hero { min-height: 60vh; display: flex; align-items: center; }
        .role-card { transition: transform 0.3s, box-shadow 0.3s; cursor: pointer; }
        .role-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.15); }
        .role-icon { font-size: 3rem; margin-bottom: 1rem; }
        .etudiant-card { border-left: 4px solid #198754; }
        .secretaire-card { border-left: 4px solid #0d6efd; }
        .infirmier-card { border-left: 4px solid #dc3545; }
        .admin-card { border-left: 4px solid #ffc107; }
    </style>
</head>
<body class="bg-light">
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">
                <i class="bi bi-hospital"></i> Infirmerie Scolaire
            </a>
        </div>
    </nav>

    <div class="hero">
        <div class="container">
            <div class="text-center mb-5">
                <h1 class="display-4 fw-bold text-primary">Systeme de Gestion des Rendez-vous</h1>
                <p class="lead text-muted">Selectionnez votre profil pour acceder a votre espace</p>
            </div>

            <div class="row g-4 justify-content-center">
                <!-- Etudiant -->
                <div class="col-md-6 col-lg-3">
                    <div class="card role-card etudiant-card h-100" onclick="window.location='${pageContext.request.contextPath}/login?role=ETUDIANT'">
                        <div class="card-body text-center py-4">
                            <div class="role-icon text-success">
                                <i class="bi bi-mortarboard"></i>
                            </div>
                            <h5 class="card-title">Etudiant</h5>
                            <p class="card-text text-muted small">Prendre un rendez-vous et suivre votre file d'attente</p>
                        </div>
                        <div class="card-footer bg-transparent border-0 text-center pb-3">
                            <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-success btn-sm">
                                Creer un compte
                            </a>
                        </div>
                    </div>
                </div>

                <!-- Secretaire -->
                <div class="col-md-6 col-lg-3">
                    <div class="card role-card secretaire-card h-100" onclick="window.location='${pageContext.request.contextPath}/login?role=SECRETAIRE'">
                        <div class="card-body text-center py-4">
                            <div class="role-icon text-primary">
                                <i class="bi bi-person-workspace"></i>
                            </div>
                            <h5 class="card-title">Secretaire</h5>
                            <p class="card-text text-muted small">Gerer les reservations et attribuer les numeros</p>
                        </div>
                    </div>
                </div>

                <!-- Infirmier -->
                <div class="col-md-6 col-lg-3">
                    <div class="card role-card infirmier-card h-100" onclick="window.location='${pageContext.request.contextPath}/login?role=INFIRMIER'">
                        <div class="card-body text-center py-4">
                            <div class="role-icon text-danger">
                                <i class="bi bi-heart-pulse"></i>
                            </div>
                            <h5 class="card-title">Infirmier</h5>
                            <p class="card-text text-muted small">Consulter les patients et delivrer les ordonnances</p>
                        </div>
                    </div>
                </div>

                <!-- Admin -->
                <div class="col-md-6 col-lg-3">
                    <div class="card role-card admin-card h-100" onclick="window.location='${pageContext.request.contextPath}/login?role=ADMIN'">
                        <div class="card-body text-center py-4">
                            <div class="role-icon text-warning">
                                <i class="bi bi-gear"></i>
                            </div>
                            <h5 class="card-title">Administration</h5>
                            <p class="card-text text-muted small">Consulter les statistiques et rapports</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-auto">
        <div class="container">
            <small>&copy; 2026 Infirmerie Scolaire - Tous droits reserves</small>
        </div>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
