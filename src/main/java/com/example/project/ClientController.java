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
import java.sql.*;

public class ClientController {

    @FXML private TextField IdClient;
    @FXML private TextField Name;
    @FXML private TextField Email;

    @FXML private TableView<Client> client;

    @FXML private TableColumn<Client, Integer> idClient;
    @FXML private TableColumn<Client, Integer> name;
    @FXML private TableColumn<Client, Integer> email;

    ObservableList<Client> dataList = FXCollections.observableArrayList();
    @FXML public void handleBackClient(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/project/EditClient.fxml"));
        Stage stage = (Stage) ((Node)event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML public void handleDeleteClient(){
       Client selectedClient = client.getSelectionModel().getSelectedItem();
       if(selectedClient == null){
           new Alert(Alert.AlertType.WARNING, "Veuillez d'abord sélectionner une voiture !").show();
           return;
       }

       Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
       alert.setTitle("Confirmation du supppression");
       alert.setHeaderText("Suppression du client");
       alert.setContentText("Vous-voulez vraiment supprimer ce client ?");

       ButtonType bouttonOui = new ButtonType("Oui");
       ButtonType bouttonNon = new ButtonType("Non");
       alert.getButtonTypes().setAll(bouttonOui, bouttonNon);

       alert.showAndWait().ifPresent(response -> {
           if (response == bouttonOui) {
               try{
                   Connection conn = DBConnection.getConnection();
                   String sql = "DELETE FROM client WHERE idcli=?";
                   PreparedStatement ps = conn.prepareStatement(sql);
                   ps.setInt(1, selectedClient.getIdcli());
                   ps.executeUpdate();

                   ps.close();
                   conn.close();

                   new Alert(Alert.AlertType.INFORMATION, "Voiture supprimée avec succès !").show();

                   listClient();
               } catch (Exception e) {
                   e.printStackTrace();
                   new Alert(Alert.AlertType.ERROR, "Erreur lors de la suppression !").show();
               }
           }
       });
   }

    @FXML public void handleEditClient(){
        Client selectedClient = client.getSelectionModel().getSelectedItem();
        if(selectedClient == null){
            new Alert(Alert.AlertType.WARNING, "Veuillez d'abord sélectionner une voiture !").show();
            return;
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project/EditClient.fxml"));
            Parent root =loader.load();

            EditClient editClientController = loader.getController();
            editClientController.setClient(selectedClient);

            Stage stage = new Stage();
            stage.setTitle("Modifier l'information du client");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            listClient();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML public void initialize(){
        idClient.setCellValueFactory(new PropertyValueFactory<>("idcli"));
        name.setCellValueFactory(new PropertyValueFactory<>("nom"));
        email.setCellValueFactory(new PropertyValueFactory<>("mail"));

        listClient();
    }
    @FXML public  void listClient(){
        dataList.clear();
        try{
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM client ORDER BY idcli ASC");

            while(rs.next()){
                dataList.add(new Client(
                        rs.getInt("idcli"),
                        rs.getString("nom"),
                        rs.getString("mail")
                ));
            }

            client.setItems(dataList);

            rs.close();
            stmt.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML protected void addClient(){
        String idClientText = IdClient.getText();
        String nameText = Name.getText();
        String emailText = Email.getText();
        
        if (idClientText.isEmpty() || nameText.isEmpty() || emailText.isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING, "Veuillez remplir tous les champs !");
            alert.show();
            return;
        }
        
        try{
            Connection con = DBConnection.getConnection();
            
            String sql = "INSERT INTO client(idcli, nom, mail) VALUES(?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(idClientText));
            ps.setString(2, nameText);
            ps.setString(3, emailText);

            ps.executeUpdate();
            Alert confirm = new Alert(AlertType.INFORMATION, " Voiture ajoutée avec succès !");
            confirm.show();
            listClient();

            IdClient.clear();
            Name.clear();
            Email.clear();

            ps.close();
            con.close();
        }catch (NumberFormatException e){
            new Alert(AlertType.ERROR, " Prix et Nombre doivent être des nombres !").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, " Erreur lors de l'insertion").show();
        }
    }
}
