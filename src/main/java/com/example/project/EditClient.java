package com.example.project;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class EditClient {
    @FXML private TextField txtId;
    @FXML private TextField txtNom;
    @FXML private TextField txtMail;
    @FXML private Button btnSaveClient;
    @FXML private Button btnCancelClient;

    private Client client;

    public void setClient(Client client) {
        this.client = client;

        txtId.setText(String.valueOf(client.getIdcli()));
        txtId.setEditable(false);
        txtNom.setText(client.getNom());
        txtMail.setText(client.getMail());
    }

    @FXML public void handleSaveClient() {
        try{
            String name =  txtNom.getText();
            String mail = txtMail.getText();

            Connection con = DBConnection.getConnection();
            String sql = "UPDATE client SET nom = ?, mail = ? WHERE idcli = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, mail);
            ps.setInt(3, client.getIdcli());

            int rowsUpdate = ps.executeUpdate();

            if (rowsUpdate > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Voiture modifiée avec succès !").show();
                btnSaveClient.getScene().getWindow().hide();
            }
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, " Erreur pendant la modification !").show();
        }
    }

    @FXML public void handleCancelClient() {
        btnCancelClient.getScene().getWindow().hide();
    }
}
