<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Espace Secretaire - Infirmerie Scolaire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body class="bg-light">
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">
                <i class="bi bi-hospital"></i> Infirmerie Scolaire
            </a>
            <div class="navbar-nav ms-auto">
                <span class="nav-link text-white">
                    <i class="bi bi-person-circle"></i> ${sessionScope.userName}
                </span>
                <a class="nav-link" href="${pageContext.request.contextPath}/logout">
                    <i class="bi bi-box-arrow-right"></i> Deconnexion
                </a>
            </div>
        </div>
    </nav>

    <div class="container mt-4">
        <div class="row mb-4">
            <div class="col">
                <div class="card bg-primary text-white">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-person-workspace"></i> Espace Secretaire</h5>
                        <p class="mb-0">Gestion des reservations et attribution des numeros de passage</p>
                    </div>
                </div>
            </div>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Pending Reservations -->
        <div class="card mb-4">
            <div class="card-header bg-warning text-dark">
                <h5 class="mb-0"><i class="bi bi-hourglass-split"></i> Reservations en attente</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty enAttente}">
                        <p class="text-muted text-center py-3">Aucune reservation en attente</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-striped table-hover">
                                <thead class="table-dark">
                                    <tr>
                                        <th>ID</th>
                                        <th>Etudiant</th>
                                        <th>Matricule</th>
                                        <th>Classe</th>
                                        <th>Heure demande</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${enAttente}">
                                        <tr>
                                            <td>${r.id}</td>
                                            <td>${r.etudiant.utilisateur.prenom} ${r.etudiant.utilisateur.nom}</td>
                                            <td>${r.etudiant.matricule}</td>
                                            <td>${r.etudiant.classe}</td>
                                            <td>${r.heureDemande}</td>
                                            <td>
                                                <form action="${pageContext.request.contextPath}/secretaire" method="post" class="d-inline">
                                                    <input type="hidden" name="action" value="approuver">
                                                    <input type="hidden" name="reservationId" value="${r.id}">
                                                    <div class="input-group input-group-sm">
                                                        <input type="number" name="numero" class="form-control" placeholder="N°" min="1" required style="width:60px">
                                                        <input type="time" name="heureRdv" class="form-control" required>
                                                        <button type="submit" class="btn btn-success btn-sm">
                                                            <i class="bi bi-check"></i>
                                                        </button>
                                                    </div>
                                                </form>
                                                <form action="${pageContext.request.contextPath}/secretaire" method="post" class="d-inline mt-1">
                                                    <input type="hidden" name="action" value="refuser">
                                                    <input type="hidden" name="reservationId" value="${r.id}">
                                                    <button type="submit" class="btn btn-outline-danger btn-sm">
                                                        <i class="bi bi-x"></i> Refuser
                                                    </button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- Approved Reservations -->
        <div class="card mb-4">
            <div class="card-header bg-success text-white">
                <h5 class="mb-0"><i class="bi bi-check-circle"></i> Reservations acceptees - Gestion des statuts</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty acceptees}">
                        <p class="text-muted text-center py-3">Aucune reservation acceptee pour aujourd'hui</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-striped table-hover">
                                <thead class="table-dark">
                                    <tr>
                                        <th>N°</th>
                                        <th>Heure RDV</th>
                                        <th>Etudiant</th>
                                        <th>Matricule</th>
                                        <th>Statut</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${acceptees}">
                                        <tr>
                                            <td><strong>${r.numeroPassage}</strong></td>
                                            <td>${r.heureRdv}</td>
                                            <td>${r.etudiant.utilisateur.prenom} ${r.etudiant.utilisateur.nom}</td>
                                            <td>${r.etudiant.matricule}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.statut == 'ACCEPTEE'}">
                                                        <span class="badge bg-info">En attente</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'EN_COURS'}">
                                                        <span class="badge bg-primary">En consultation</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'TERMINEE'}">
                                                        <span class="badge bg-success">Termine</span>
                                                    </c:when>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:if test="${r.statut == 'ACCEPTEE'}">
                                                    <form action="${pageContext.request.contextPath}/secretaire" method="post" class="d-inline">
                                                        <input type="hidden" name="action" value="en_cours">
                                                        <input type="hidden" name="reservationId" value="${r.id}">
                                                        <button type="submit" class="btn btn-primary btn-sm">
                                                            <i class="bi bi-play"></i> Entrer
                                                        </button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${r.statut == 'EN_COURS'}">
                                                    <form action="${pageContext.request.contextPath}/secretaire" method="post" class="d-inline">
                                                        <input type="hidden" name="action" value="terminee">
                                                        <input type="hidden" name="reservationId" value="${r.id}">
                                                        <button type="submit" class="btn btn-success btn-sm">
                                                            <i class="bi bi-check"></i> Terminer
                                                        </button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${r.statut == 'TERMINEE'}">
                                                    <span class="text-success"><i class="bi bi-check-circle-fill"></i></span>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
