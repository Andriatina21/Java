package com.example.project;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Properties;

public class MailUtils {

    @FXML public static void envoyerFactureMail(ObservableList<AchatAffichage> achats, AchatController controller) {
        for (AchatAffichage achat : achats) {
            try {
                // 1. Récupère l'e-mail via nom du client
                Client client = controller.getClientByNom(achat.getClient());

                if (client == null || client.getMail() == null || client.getMail().isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "Email non trouvé pour le client : " + achat.getClient()).show();
                    continue;
                }

                // 2. Générer le PDF
                String pdfPath = generatePdf(achat, client);

                // 3. Envoyer l’e-mail
                envoyerEmailAvecFacture(client.getMail(), pdfPath, achat, client);

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Erreur lors de l'envoi de l'email pour : " + achat.getClient()).show();
            }
        }

        new Alert(Alert.AlertType.INFORMATION, " Tous les e-mails ont été envoyés avec succès.").show();
    }

    @FXML private static String generatePdf(AchatAffichage achat, Client client) throws Exception {
        String fileName = "Facture_" + achat.getNumachat() + ".pdf";
        String filePath = System.getProperty("user.home") + "/Desktop/" + fileName;

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        document.add(new Paragraph("FACTURE "));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Numéro d'achat : " + achat.getNumachat()));
        document.add(new Paragraph("Client          : " + client.getNom()));
        document.add(new Paragraph("Voiture         : " + achat.getVoiture()));
        document.add(new Paragraph("Date            : " + achat.getDate()));
        document.add(new Paragraph("Quantité        : " + achat.getQte()));
        document.add(new Paragraph("Prix Unitaire   : " + achat.getPrix() + " Ar"));
        document.add(new Paragraph("Total           : " + (achat.getPrix() * achat.getQte()) + " Ar"));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Merci pour votre confiance !"));

        document.close();
        return filePath;
    }

@FXML private static void envoyerEmailAvecFacture(String toEmail, String pdfPath, AchatAffichage achat, Client client) throws Exception {
        final String fromEmail = "andriatinaraelison@gmail.com";
        final String password = "vttk ryzv sdel vndw";

        // SMTP config (Gmail)
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject("Votre facture - Achat numéro " + achat.getNumachat());

        BodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setText("Bonjour " + client.getNom() + ",\n\nMerci pour votre achat !\nVeuillez trouver ci-joint votre facture.\n\nCordialement,\n ");

        MimeBodyPart attachmentPart = new MimeBodyPart();
        FileDataSource source = new FileDataSource(pdfPath);
        attachmentPart.setDataHandler(new DataHandler(source));
        attachmentPart.setFileName(new File(pdfPath).getName());

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageBodyPart);
        multipart.addBodyPart(attachmentPart);
        message.setContent(multipart);

        Transport.send(message);
    }
}