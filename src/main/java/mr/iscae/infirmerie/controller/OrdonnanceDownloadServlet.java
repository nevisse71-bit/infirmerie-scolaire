package mr.iscae.infirmerie.controller;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mr.iscae.infirmerie.model.Consultation;
import mr.iscae.infirmerie.service.ConsultationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

@WebServlet("/download-ordonnance")
public class OrdonnanceDownloadServlet extends HttpServlet {
    private ConsultationService consultationService;

    @Override
    public void init() throws ServletException {
        consultationService = new ConsultationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String consultationIdStr = request.getParameter("id");
        
        if (consultationIdStr == null || consultationIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de consultation manquant");
            return;
        }

        try {
            Long consultationId = Long.parseLong(consultationIdStr);
            Consultation consultation = consultationService.findById(consultationId);
            
            if (consultation == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Consultation non trouvee");
                return;
            }

            // Generate PDF
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", 
                    "attachment; filename=ordonnance_" + consultationId + ".pdf");

            Document document = new Document();
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            // Header
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.DARK_GRAY);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 11);
            Font smallFont = new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC, BaseColor.GRAY);

            Paragraph title = new Paragraph("INFIRMERIE SCOLAIRE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("ORDONNANCE MEDICALE", headerFont));
            document.add(Chunk.NEWLINE);

            // Patient info
            String patientName = consultation.getReservation().getEtudiant().getUtilisateur().getPrenom() + " " +
                                 consultation.getReservation().getEtudiant().getUtilisateur().getNom();
            String matricule = consultation.getReservation().getEtudiant().getMatricule();
            String classe = consultation.getReservation().getEtudiant().getClasse();
            
            document.add(new Paragraph("Patient: " + patientName, normalFont));
            document.add(new Paragraph("Matricule: " + matricule, normalFont));
            document.add(new Paragraph("Classe: " + classe, normalFont));
            document.add(new Paragraph("Date: " + consultation.getDateConsultation().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), normalFont));
            document.add(Chunk.NEWLINE);

            // Diagnostic
            if (consultation.getDiagnostic() != null && !consultation.getDiagnostic().isEmpty()) {
                document.add(new Paragraph("Diagnostic:", headerFont));
                document.add(new Paragraph(consultation.getDiagnostic(), normalFont));
                document.add(Chunk.NEWLINE);
            }

            // Prescription
            if (consultation.getOrdonnance() != null && !consultation.getOrdonnance().isEmpty()) {
                document.add(new Paragraph("Prescription:", headerFont));
                document.add(new Paragraph(consultation.getOrdonnance(), normalFont));
                document.add(Chunk.NEWLINE);
            }

            // Attestation if applicable
            if (consultation.isAttestationExamen()) {
                document.add(Chunk.NEWLINE);
                Paragraph attestationTitle = new Paragraph("ATTESTATION D'EXAMEN MANQUE", headerFont);
                attestationTitle.setAlignment(Element.ALIGN_CENTER);
                document.add(attestationTitle);
                document.add(Chunk.NEWLINE);
                
                document.add(new Paragraph("L'etudiant(e) " + patientName + " (Matricule: " + matricule + 
                        ") a ete examine(e) a l'infirmerie scolaire et est autorise(e) a repasser " +
                        "l'examen manque.", normalFont));
                
                if (consultation.getMotifAttestation() != null && !consultation.getMotifAttestation().isEmpty()) {
                    document.add(new Paragraph("Motif: " + consultation.getMotifAttestation(), normalFont));
                }
                
                if (consultation.getDateExamenManque() != null) {
                    document.add(new Paragraph("Date de l'examen manque: " + 
                            consultation.getDateExamenManque().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont));
                }
            }

            // Footer
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("Signature de l'infirmier(e)", smallFont));

            document.close();

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID invalide");
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de la generation du PDF", e);
        } catch (DocumentException e) {
            throw new ServletException("Erreur lors de la creation du PDF", e);
        }
    }
}
