<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Espace Infirmier - Infirmerie Scolaire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body class="bg-light">
    <nav class="navbar navbar-expand-lg navbar-dark bg-danger">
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
                <div class="card bg-danger text-white">
                    <div class="card-body">
                        <h5 class="card-title"><i class="bi bi-heart-pulse"></i> Espace Infirmier</h5>
                        <p class="mb-0">Consultations medicales, ordonnances et attestations</p>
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

        <!-- Patients to consult -->
        <div class="card mb-4">
            <div class="card-header bg-info text-white">
                <h5 class="mb-0"><i class="bi bi-people"></i> Patients a consulter</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty aConsulter}">
                        <p class="text-muted text-center py-3">Aucun patient en attente de consultation</p>
                    </c:when>
                    <c:otherwise>
                        <div class="accordion" id="accordionPatients">
                            <c:forEach var="r" items="${aConsulter}" varStatus="status">
                                <div class="accordion-item">
                                    <h2 class="accordion-header">
                                        <button class="accordion-button ${status.index > 0 ? 'collapsed' : ''}" type="button" 
                                                data-bs-toggle="collapse" data-bs-target="#patient${r.id}">
                                            <span class="badge bg-primary me-2">${r.numeroPassage}</span>
                                            <strong>${r.etudiant.utilisateur.prenom} ${r.etudiant.utilisateur.nom}</strong>
                                            <span class="ms-2 text-muted">(${r.etudiant.matricule} - ${r.etudiant.classe})</span>
                                            <span class="ms-auto me-3 text-muted">RDV: ${r.heureRdv}</span>
                                        </button>
                                    </h2>
                                    <div id="patient${r.id}" class="accordion-collapse collapse ${status.index == 0 ? 'show' : ''}" 
                                         data-bs-parent="#accordionPatients">
                                        <div class="accordion-body">
                                            <form action="${pageContext.request.contextPath}/infirmier" method="post">
                                                <input type="hidden" name="action" value="consulter">
                                                <input type="hidden" name="reservationId" value="${r.id}">
                                                
                                                <div class="mb-3">
                                                    <label class="form-label">Diagnostic</label>
                                                    <textarea class="form-control" name="diagnostic" rows="3" 
                                                              placeholder="Entrez le diagnostic..."></textarea>
                                                </div>
                                                
                                                <div class="mb-3">
                                                    <label class="form-label">Ordonnance / Prescription</label>
                                                    <textarea class="form-control" name="ordonnance" rows="3"
                                                              placeholder="Entrez la prescription medicale..."></textarea>
                                                </div>
                                                
                                                <div class="card bg-light mb-3">
                                                    <div class="card-body">
                                                        <div class="form-check mb-3">
                                                            <input class="form-check-input" type="checkbox" name="attestation" 
                                                                   id="attestation${r.id}" onchange="toggleAttestation(${r.id})">
                                                            <label class="form-check-label fw-bold" for="attestation${r.id}">
                                                                <i class="bi bi-file-earmark-text"></i> Delivrer une attestation d'examen manque
                                                            </label>
                                                        </div>
                                                        
                                                        <div id="attestationFields${r.id}" style="display:none;">
                                                            <div class="row">
                                                                <div class="col-md-6 mb-3">
                                                                    <label class="form-label">Motif</label>
                                                                    <input type="text" class="form-control" name="motifAttestation" 
                                                                           placeholder="Raison medicale...">
                                                                </div>
                                                                <div class="col-md-6 mb-3">
                                                                    <label class="form-label">Date de l'examen manque</label>
                                                                    <input type="date" class="form-control" name="dateExamenManque">
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                                
                                                <button type="submit" class="btn btn-success">
                                                    <i class="bi bi-check-lg"></i> Terminer la consultation
                                                </button>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- Completed Consultations -->
        <div class="card mb-4">
            <div class="card-header bg-success text-white">
                <h5 class="mb-0"><i class="bi bi-check-circle"></i> Consultations du jour</h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty consultations}">
                        <p class="text-muted text-center py-3">Aucune consultation effectuee aujourd'hui</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-striped table-hover">
                                <thead class="table-dark">
                                    <tr>
                                        <th>Heure</th>
                                        <th>Etudiant</th>
                                        <th>Diagnostic</th>
                                        <th>Ordonnance</th>
                                        <th>Attestation</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="c" items="${consultations}">
                                        <tr>
                                            <td>${c.dateConsultation.toLocalTime()}</td>
                                            <td>${c.reservation.etudiant.utilisateur.prenom} ${c.reservation.etudiant.utilisateur.nom}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty c.diagnostic}">
                                                        <span class="text-truncate d-inline-block" style="max-width:150px" 
                                                              title="${c.diagnostic}">${c.diagnostic}</span>
                                                    </c:when>
                                                    <c:otherwise>-</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty c.ordonnance}">
                                                        <span class="badge bg-info">Oui</span>
                                                    </c:when>
                                                    <c:otherwise>-</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${c.attestationExamen}">
                                                        <span class="badge bg-warning text-dark">Oui</span>
                                                    </c:when>
                                                    <c:otherwise>-</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:if test="${not empty c.ordonnance || c.attestationExamen}">
                                                    <a href="${pageContext.request.contextPath}/download-ordonnance?id=${c.id}" 
                                                       class="btn btn-outline-primary btn-sm" target="_blank">
                                                        <i class="bi bi-download"></i> PDF
                                                    </a>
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
    <script>
        function toggleAttestation(id) {
            var checkbox = document.getElementById('attestation' + id);
            var fields = document.getElementById('attestationFields' + id);
            fields.style.display = checkbox.checked ? 'block' : 'none';
        }
    </script>
</body>
</html>
