<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Espace Etudiant - Infirmerie Scolaire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body class="bg-light">
    <nav class="navbar navbar-expand-lg navbar-dark bg-success">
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
                <div class="card bg-success text-white">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-mortarboard"></i> Espace Etudiant</h5>
                        <p class="mb-0">Bienvenue, ${etudiant.utilisateur.prenom} ${etudiant.utilisateur.nom} | Matricule: ${etudiant.matricule} | Classe: ${etudiant.classe}</p>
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

        <!-- Reservation Button -->
        <div class="card mb-4">
            <div class="card-body text-center py-4">
                <h5 class="mb-3">Prendre un rendez-vous a l'infirmerie</h5>
                <form action="${pageContext.request.contextPath}/etudiant" method="post" class="d-inline">
                    <input type="hidden" name="action" value="reserver">
                    <button type="submit" class="btn btn-success btn-lg">
                        <i class="bi bi-calendar-plus"></i> Envoyer une demande de reservation
                    </button>
                </form>
                <p class="text-muted mt-2 small">Une seule reservation par jour est autorisee</p>
            </div>
        </div>

        <!-- My Reservations -->
        <div class="card mb-4">
            <div class="card-header bg-white">
                <h5 class="mb-0"><i class="bi bi-list-check"></i> Mes Reservations</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty mesReservations}">
                        <p class="text-muted text-center py-3">Aucune reservation trouvee</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-striped table-hover">
                                <thead class="table-dark">
                                    <tr>
                                        <th>ID</th>
                                        <th>Date</th>
                                        <th>Heure demande</th>
                                        <th>Numero</th>
                                        <th>Heure RDV</th>
                                        <th>Statut</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${mesReservations}">
                                        <tr>
                                            <td>${r.id}</td>
                                            <td>${r.dateReservation}</td>
                                            <td>${r.heureDemande}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.numeroPassage != null}">${r.numeroPassage}</c:when>
                                                    <c:otherwise>-</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.heureRdv != null}">${r.heureRdv}</c:when>
                                                    <c:otherwise>-</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.statut == 'EN_ATTENTE'}">
                                                        <span class="badge bg-warning text-dark">En attente</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'ACCEPTEE'}">
                                                        <span class="badge bg-info">Acceptee</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'EN_COURS'}">
                                                        <span class="badge bg-primary">En cours</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'TERMINEE'}">
                                                        <span class="badge bg-success">Terminee</span>
                                                    </c:when>
                                                    <c:when test="${r.statut == 'REFUSEE'}">
                                                        <span class="badge bg-danger">Refusee</span>
                                                    </c:when>
                                                </c:choose>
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

        <!-- Waiting Queue -->
        <div class="card mb-4">
            <div class="card-header bg-white">
                <h5 class="mb-0"><i class="bi bi-people"></i> File d'attente du jour</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty fileAttente}">
                        <p class="text-muted text-center py-3">Aucune reservation acceptee pour aujourd'hui</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-striped">
                                <thead class="table-secondary">
                                    <tr>
                                        <th>Numero</th>
                                        <th>Heure RDV</th>
                                        <th>Statut</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${fileAttente}">
                                        <tr class="${r.etudiantId == etudiant.id ? 'table-success fw-bold' : ''}">
                                            <td>
                                                ${r.numeroPassage}
                                                <c:if test="${r.etudiantId == etudiant.id}">
                                                    <span class="badge bg-success">Vous</span>
                                                </c:if>
                                            </td>
                                            <td>${r.heureRdv}</td>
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
