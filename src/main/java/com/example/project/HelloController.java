package com.example.project;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;


/*import javax.imageio.IOException;*/
/*import java.awt.event.ActionEvent;*/
import java.sql.*;

public class HelloController {

    @FXML private TextField idVoiture;
    @FXML private TextField Designation;
    @FXML private TextField Price;
    @FXML private TextField Nbr;

    @FXML private TableView<Voiture> voiture;

    @FXML private TableColumn<Voiture, Integer> idvoiture;
    @FXML private TableColumn<Voiture, Integer> designation;
    @FXML private TableColumn<Voiture, Integer> price;
    @FXML private TableColumn<Voiture, Integer> nbr;

    @FXML private TextField searchField;

    ObservableList<Voiture> dataList = FXCollections.observableArrayList();

    @FXML public void handleBackVoiture(ActionEvent event) throws IOException {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/project/Client.fxml"));
            Stage stage = (Stage) ((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        }

    @FXML public void handleSearchVoiture(){
        String keyword = searchField.getText().trim();
        System.out.println(keyword);


        dataList.clear();

        String sql;
        PreparedStatement stmt;
        try{
            Connection conn = DBConnection.getConnection();
            if(keyword.isEmpty()){
                sql = "SELECT * FROM voiture ORDER BY idvoit ASC ";
                stmt = conn.prepareStatement(sql);
            }else {
                sql = "SELECT * FROM voiture WHERE CAST(idvoit AS TEXT) LIKE ? OR design LIKE ? ORDER BY idvoit ASC";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, "%" + keyword + "%");
                stmt.setString(2, "%" + keyword + "%");
            }
            
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                dataList.add(new Voiture(
                        rs.getInt("idvoit"),
                        rs.getString("design"),
                        rs.getInt("prix"),
                        rs.getInt("nombre")
                ));
            }
            voiture.setItems(dataList);

            rs.close();
            stmt.close();
            conn.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    @FXML public  void handleDeleteVoiture(){
        Voiture selectedVoiture = voiture.getSelectionModel().getSelectedItem();
        if (selectedVoiture == null){
            new Alert(AlertType.WARNING, "Veuillez d'abord sélectionner une voiture !").show();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation du supppression");
        alert.setHeaderText("Suppression de la voiture");
        alert.setContentText("Vous-voulez vraiment supprimer cette voiture ?");

        ButtonType bouttonOui = new ButtonType("Oui");
        ButtonType bouttonNon = new ButtonType("Non");
        alert.getButtonTypes().setAll(bouttonOui, bouttonNon);

        alert.showAndWait().ifPresent(response -> {
            if (response == bouttonOui) {
                try{
                    Connection conn = DBConnection.getConnection();
                    String sql = "DELETE FROM voiture WHERE idvoit=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, selectedVoiture.getIdvoit());
                    ps.executeUpdate();

                    ps.close();
                    conn.close();

                    new Alert(Alert.AlertType.INFORMATION, "Voiture supprimée avec succès !").show();

                    listVoiture();
                } catch (Exception e) {
                    e.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "Erreur lors de la suppression !").show();
                }
            }
        });
    }

    @FXML public void handleEditVoiture(){
        Voiture selectedVoiture = voiture.getSelectionModel().getSelectedItem();
        if(selectedVoiture == null){
            new Alert(Alert.AlertType.WARNING, "Veuillez d'abord sélectionner une voiture !").show();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project/Edit.fxml"));
            Parent root =loader.load();

            EditVoiture editVoiureController = loader.getController();
            editVoiureController.setVoiture(selectedVoiture);

            Stage stage = new Stage();
            stage.setTitle("Modifier l'information du Voiture");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            listVoiture();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML public void initialize() {
        idvoiture.setCellValueFactory(new PropertyValueFactory<>("idvoit"));
        designation.setCellValueFactory(new PropertyValueFactory<>("design"));
        price.setCellValueFactory(new PropertyValueFactory<>("prix"));
        nbr.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        listVoiture();
    }

    @FXML public void listVoiture() {
        dataList.clear();
        try{
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT  * FROM voiture ORDER BY idvoit ASC");

            while (rs.next()){
                dataList.add(new Voiture(
                        rs.getInt("idvoit"),
                        rs.getString("design"),
                        rs.getInt("prix"),
                        rs.getInt("nombre")
                ));
            }

            voiture.setItems(dataList);

            rs.close();
            stmt.close();
            con.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    @FXML
    protected void addVoiture() {
        String idVoitureText = idVoiture.getText();
        String Designations = Designation.getText();
        String Prices = Price.getText();
        String Nbrs = Nbr.getText();

        if (idVoitureText.isEmpty() || Designations.isEmpty() || Prices.isEmpty() || Nbrs.isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING, "Veuillez remplir tous les champs !");
            alert.show();
            return;
        }

        try {
            int Prix = Integer.parseInt(Prices);
            int Nombre = Integer.parseInt(Nbrs);

            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO voiture(idvoit , design , prix , nombre) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(idVoitureText));
            ps.setString(2, Designations);
            ps.setInt(3, Prix);
            ps.setInt(4, Nombre);

            ps.executeUpdate();

            Alert confirm = new Alert(AlertType.INFORMATION, " Voiture ajoutée avec succès !");
            confirm.show();
            listVoiture();

            idVoiture.clear();
            Designation.clear();
            Price.clear();
            Nbr.clear();

            ps.close();
            con.close();

        } catch (NumberFormatException e) {
            new Alert(AlertType.ERROR, " Prix et Nombre doivent être des nombres !").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, " Erreur lors de l'insertion").show();
        }
    }
}