package com.example.project;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class EditVoiture {
    @FXML private TextField txtId;
    @FXML private TextField txtDesign;
    @FXML private TextField txtPrix;
    @FXML private TextField txtNombre;
    @FXML private Button btnSaveVoiture;
    @FXML private Button btnCancelVoiture;

    private Voiture voiture;

    public void setVoiture(Voiture voiture) {
        this.voiture = voiture;

        txtId.setText(String.valueOf(voiture.getIdvoit()));
        txtId.setEditable(false);
        txtDesign.setText(voiture.getDesign());
        txtPrix.setText(String.valueOf(voiture.getPrix()));
        txtNombre.setText(String.valueOf(voiture.getNombre()));
    }

    @FXML public void handleSaveVoiture() {

        try {
            String design = txtDesign.getText();
            int Prix = Integer.parseInt(txtPrix.getText());
            int Nombre = Integer.parseInt(txtNombre.getText());

            Connection con = DBConnection.getConnection();
            String sql = "UPDATE voiture SET design=?, prix=?, nombre=? WHERE idvoit=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, design);
            ps.setInt(2, Prix);
            ps.setInt(3, Nombre);
            ps.setInt(4, voiture.getIdvoit());

            int rowsUpdate = ps.executeUpdate();

            if(rowsUpdate > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Voiture modifiée avec succès !").show();
                btnSaveVoiture.getScene().getWindow().hide();
            }
            ps.close();
            con.close();
        }catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, " Erreur pendant la modification !").show();
        }
    }

    @FXML public void handleCancelVoiture() {
        btnCancelVoiture.getScene().getWindow().hide();
    }
}
