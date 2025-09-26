package com.example.project;

import javafx.scene.control.Alert;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.sql.*;
import java.util.ResourceBundle;
import java.time.LocalDate;
import java.sql.Date;

public class PDFUtils {

    public static void genererFacturePDF(String numFacture, String nomClient, String emailClient, LocalDate dateFacture, List<AchatAffichage> achats) {
        try {
            String fileName = "Facture_" + numFacture + "_" + nomClient.replaceAll("\\s+", "_") + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // Titre centré et en gras
            Paragraph titre = new Paragraph("Facture N°" + numFacture, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            titre.setAlignment(Element.ALIGN_CENTER);
            document.add(titre);

            document.add(new Paragraph(" ")); // Espace

            // Date de facturation
            String dateStr = dateFacture.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            document.add(new Paragraph("Date de facturation : " + dateStr));
            document.add(new Paragraph("Nom du Client : " + nomClient));
            document.add(new Paragraph("Email : " + emailClient));
            document.add(new Paragraph(" ")); // Espace

            // Table des achats
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 1, 2, 2});

            // En-têtes
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            table.addCell(new PdfPCell(new Phrase("Désignation", fontHeader)));
            table.addCell(new PdfPCell(new Phrase("Quantité", fontHeader)));
            table.addCell(new PdfPCell(new Phrase("Prix Unitaire", fontHeader)));
            table.addCell(new PdfPCell(new Phrase("Total", fontHeader)));

            int totalFacture = 0;
            for (AchatAffichage achat : achats) {
                table.addCell(achat.getVoiture());
                table.addCell(String.valueOf(achat.getQte()));
                table.addCell(String.format("%,d AR", achat.getPrix()));
                int total = achat.getQte() * achat.getPrix();
                table.addCell(String.format("%,d AR", total));
                totalFacture += total;
            }


            PdfPCell cellTotal = new PdfPCell(new Phrase(""));
            cellTotal.setColspan(3);
            cellTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(cellTotal);
            PdfPCell cellTotalValue = new PdfPCell(new Phrase(String.format("%,d AR", totalFacture), fontHeader));
            table.addCell(cellTotalValue);

            document.add(table);

            document.close();

            new Alert(Alert.AlertType.INFORMATION, "PDF généré : " + fileName).show();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur lors de la génération du PDF !").show();
        }
    }

    public static String genererNumeroFacture() {
        String numero = "";
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM achat")) {
            if (rs.next()) {
                int count = rs.getInt("total") + 1;
                numero = String.format("%03d", count); // ex: 001, 002, 003...
            }
        } catch (SQLException e) {
            e.printStackTrace();
            numero = "001";
        }
        return numero;
    }
}