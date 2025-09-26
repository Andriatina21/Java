package com.example.project;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class EditAchat implements Initializable {

    @FXML private TextField txtNumAchat;
    @FXML private ComboBox<String> comboNom;
    @FXML private ComboBox<String> comboVoiture;
    @FXML private DatePicker dateAchat;
    @FXML private TextField txtQte;
    @FXML private Button btnCancelEditAchat;
    @FXML private Button btnSaveEditAchat;

    private int achatId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadClients();
        loadVoitures();
    }

    private void loadClients() {
        comboNom.getItems().clear();
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT nom FROM client")) {
            while (rs.next()) {
                comboNom.getItems().add(rs.getString("nom"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadVoitures() {
        comboVoiture.getItems().clear();
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT design FROM voiture")) {
            while (rs.next()) {
                comboVoiture.getItems().add(rs.getString("design"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Appelée par le controller principal après ouverture de la fenêtre
    public void setAchatData(AchatAffichage achat) {
        txtNumAchat.setText(String.valueOf(achat.getNumachat()));
        comboNom.setValue(achat.getClient());
        comboVoiture.setValue(achat.getVoiture());
        dateAchat.setValue(achat.getDate().toLocalDate());
        txtQte.setText(String.valueOf(achat.getQte()));
        achatId = achat.getNumachat();
    }

    @FXML
    private void handleCancelEditAchat() {
        Stage stage = (Stage) btnCancelEditAchat.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSaveEditAchat() {
        String numAchat = txtNumAchat.getText();
        String nomClient = comboNom.getValue();
        String designVoiture = comboVoiture.getValue();
        LocalDate localDate = dateAchat.getValue();
        String qteStr = txtQte.getText();

        if (numAchat.isEmpty() || nomClient == null || designVoiture == null || localDate == null || qteStr.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez remplir tous les champs !").show();
            return;
        }

        try {
            int qte = Integer.parseInt(qteStr);

            Connection con = DBConnection.getConnection();

            // Récupérer l'id du client
            PreparedStatement psClient = con.prepareStatement("SELECT idcli FROM client WHERE nom = ?");
            psClient.setString(1, nomClient);
            ResultSet rsClient = psClient.executeQuery();
            int idcli = 0;
            if (rsClient.next()) {
                idcli = rsClient.getInt("idcli");
            }

            // Récupérer l'id de la voiture
            PreparedStatement psVoiture = con.prepareStatement("SELECT idvoit FROM voiture WHERE design = ?");
            psVoiture.setString(1, designVoiture);
            ResultSet rsVoiture = psVoiture.executeQuery();
            int idvoit = 0;
            if (rsVoiture.next()) {
                idvoit = rsVoiture.getInt("idvoit");
            }

            // Mise à jour de l'achat
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE achat SET numachat=?, date=?, qte=?, idcli=?, idvoit=? WHERE numachat=?"
            );
            psUpdate.setInt(1, Integer.parseInt(numAchat));
            psUpdate.setDate(2, java.sql.Date.valueOf(localDate));
            psUpdate.setInt(3, qte);
            psUpdate.setInt(4, idcli);
            psUpdate.setInt(5, idvoit);
            psUpdate.setInt(6, achatId);

            psUpdate.executeUpdate();

            new Alert(Alert.AlertType.INFORMATION, "Achat modifié avec succès !").show();

            Stage stage = (Stage) btnSaveEditAchat.getScene().getWindow();
            stage.close();

            psUpdate.close();
            con.close();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "La quantité doit être un nombre !").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur lors de la modification !").show();
        }
    }
}