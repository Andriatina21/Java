package com.example.project;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;


/*import javax.imageio.IOException;*/
/*import java.awt.event.ActionEvent;*/
import java.sql.*;
import java.util.ResourceBundle;
import java.util.ArrayList;
import java.time.LocalDate;
import java.sql.Date;


public class AchatController implements Initializable {

    @FXML private ComboBox<String> Name;
    @FXML private ComboBox<String> VoitureExist;
    @FXML private TextField NumAchat;
    @FXML private DatePicker Dates;
    @FXML private TextField Qtes;

    @FXML private TableView<AchatAffichage> achat;

    @FXML private TableColumn<AchatAffichage, Integer> NumeroAchat;
    @FXML private TableColumn<AchatAffichage, String> VoitureAchat;
    @FXML private TableColumn<AchatAffichage, String> Names;
    @FXML private TableColumn<AchatAffichage, Date> DatesCol;
    @FXML private TableColumn<AchatAffichage, Integer> qtess;
    @FXML private TableColumn<AchatAffichage, Integer> pu;

    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;

    ObservableList<AchatAffichage> dataList = FXCollections.observableArrayList();

    @FXML  public Client getClientByNom(String nomClient) {
        Client client = null;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT idcli, nom, mail FROM client WHERE nom = ?")) {
            ps.setString(1, nomClient);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                client = new Client(
                        rs.getInt("idcli"),
                        rs.getString("nom"),
                        rs.getString("mail")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return client;
    }

    @FXML public void handleGenererPDF(){
        ObservableList<AchatAffichage> selection = achat.getSelectionModel().getSelectedItems();

        if (selection == null || selection.isEmpty()){
            new Alert(Alert.AlertType.WARNING, "Sélectionnez au moins un achat !").show();
            return;
        }

        String client = selection.get(0).getClient();
        Date date = selection.get(0).getDate();
        Boolean memeClientEtDate = selection.stream()
                .allMatch(a -> a.getClient().equals(client) && a.getDate().equals(date));

        if (!memeClientEtDate){
            new Alert(Alert.AlertType.ERROR, "Veuillez sélectionner uniquement des achats du même client et de la même date !").show();
            return;
        }

        Client clientObj = getClientByNom(client);
        String emailClient = clientObj != null ? clientObj.getMail() : "";
        String numFacture = PDFUtils.genererNumeroFacture();

        PDFUtils.genererFacturePDF(
                numFacture, client, emailClient, date.toLocalDate(), new ArrayList<>(selection));
    }

    @FXML
    public void handleEnvoyerMail() {
        ObservableList<AchatAffichage> selection = achat.getSelectionModel().getSelectedItems();
        if (selection == null || selection.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez au moins un achat !").show();
            return;
        }
       MailUtils.envoyerFactureMail(selection, this);
    }

    @FXML
    public void rechercherAchatParDate() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        if (debut == null || fin == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner les deux dates !").show();
            return;
        }

        ObservableList<AchatAffichage> dataList = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT a.numachat, v.design AS voiture, c.nom AS client, a.date, a.qte, v.prix " +
                             "FROM achat a " +
                             "INNER JOIN client c ON c.idcli = a.idcli " +
                             "INNER JOIN voiture v ON v.idvoit = a.idvoit " +
                             "WHERE a.date BETWEEN ? AND ? " +
                             "ORDER BY a.numachat"
             )) {
            ps.setDate(1, java.sql.Date.valueOf(debut));
            ps.setDate(2, java.sql.Date.valueOf(fin));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                dataList.add(new AchatAffichage(
                        rs.getInt("numachat"),
                        rs.getString("voiture"),
                        rs.getString("client"),
                        rs.getDate("date"),
                        rs.getInt("qte"),
                        rs.getInt("prix")
                ));
            }
            achat.setItems(dataList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML public  void handleDeleteVoiture(){
        AchatAffichage selectedAchat = achat.getSelectionModel().getSelectedItem();
        if (selectedAchat == null){
            new Alert(AlertType.WARNING, "Veuillez d'abord sélectionner une achat !").show();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation du supppression");
        alert.setHeaderText("Suppression de l' achat");
        alert.setContentText("Vous-voulez vraiment supprimer cette achat ?");

        ButtonType bouttonOui = new ButtonType("Oui");
        ButtonType bouttonNon = new ButtonType("Non");
        alert.getButtonTypes().setAll(bouttonOui, bouttonNon);

        alert.showAndWait().ifPresent(response -> {
            if (response == bouttonOui) {
                try{
                    Connection conn = DBConnection.getConnection();
                    String sql = "DELETE FROM achat WHERE numachat=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, selectedAchat.getNumachat());
                    ps.executeUpdate();

                    ps.close();
                    conn.close();

                    new Alert(Alert.AlertType.INFORMATION, "Voiture supprimée avec succès !").show();

                    listAchat();
                } catch (Exception e) {
                    e.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "Erreur lors de la suppression !").show();
                }
            }
        });
    }

    @FXML
    public void handleEditAchat() {
        AchatAffichage selectedAchat = achat.getSelectionModel().getSelectedItem();
        if (selectedAchat == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez d'abord sélectionner un achat !").show();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project/EditAchat.fxml"));
            Parent root = loader.load();

            EditAchat editAchatController = loader.getController();
            editAchatController.setAchatData(selectedAchat); // Pré-remplir les champs

            Stage stage = new Stage();
            stage.setTitle("Modifier l'information de l'achat");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            listAchat(); // Rafraîchir la liste après modification
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void listAchat() {
        dataList.clear();
        try {
            Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT a.numachat, v.design AS voiture, c.nom AS client, a.date, a.qte, v.prix " +
                             "FROM achat a " +
                             "INNER JOIN client c ON c.idcli = a.idcli " +
                             "INNER JOIN voiture v ON v.idvoit = a.idvoit " +
                             "ORDER BY a.numachat"
             );
            while (rs.next()) {
                dataList.add(new AchatAffichage(
                        rs.getInt("numachat"),
                        rs.getString("voiture"),
                        rs.getString("client"),
                        rs.getDate("date"),
                        rs.getInt("qte"),
                        rs.getInt("prix")
                ));
            }
            achat.setItems(dataList);

            rs.close();
            stmt.close();
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void addAchat() {
        String numAchat = NumAchat.getText();
        LocalDate localDate = Dates.getValue();
        String qtes = Qtes.getText();
        String nomClient = Name.getSelectionModel().getSelectedItem();
        String designVoiture = VoitureExist.getSelectionModel().getSelectedItem();

        // Vérification des champs obligatoires
        if (numAchat.isEmpty() || nomClient == null || designVoiture == null || qtes.isEmpty() || localDate == null) {
            Alert alert = new Alert(AlertType.WARNING, "Veuillez remplir tous les champs !");
            alert.show();
            return;
        }

        try {
            int qte = Integer.parseInt(qtes);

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
            PreparedStatement psVoiture = con.prepareStatement("SELECT idvoit, nombre FROM voiture WHERE design = ?");
            psVoiture.setString(1, designVoiture);
            ResultSet rsVoiture = psVoiture.executeQuery();
            int idvoit = 0;
            int stock = 0;
            if (rsVoiture.next()) {
                idvoit = rsVoiture.getInt("idvoit");
                stock = rsVoiture.getInt("nombre");
            }

            if(stock < qte){
                new Alert(AlertType.ERROR, "Stock insuffisant ! Stock actuel : " + stock).show();
                con.close();
                return;
            }

            // Insertion de l'achat
            PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO achat (numachat, date, qte, idcli, idvoit) VALUES (?,?,?,?,?)"
            );
            psInsert.setInt(1, Integer.parseInt(numAchat));
            psInsert.setDate(2, Date.valueOf(localDate));
            psInsert.setInt(3, qte);
            psInsert.setInt(4, idcli);
            psInsert.setInt(5, idvoit);

            psInsert.executeUpdate();

            //Decrementer le stock de la voiture
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE voiture SET nombre = nombre - ? WHERE idvoit = ?"
            );
            psUpdate.setInt(1,qte);
            psUpdate.setInt(2,idvoit);
            psUpdate.executeUpdate();

            new Alert(AlertType.INFORMATION, "Achat ajouté avec succès ! Stock restant : " + (stock - qte)).show();

            listAchat();

            // Réinitialisation des champs
            NumAchat.clear();
            Name.getSelectionModel().clearSelection();
            VoitureExist.getSelectionModel().clearSelection();
            Dates.setValue(null);
            Qtes.clear();

            psInsert.close();
            psUpdate.close();
            con.close();

        } catch (NumberFormatException e) {
            new Alert(AlertType.ERROR, "La quantité doit être un nombre !").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Erreur lors de l'insertion !").show();
        }
    }

     @Override
     public void initialize(URL location, ResourceBundle resources){

        NumeroAchat.setCellValueFactory(new PropertyValueFactory<>("numachat"));
        VoitureAchat.setCellValueFactory(new PropertyValueFactory<>("voiture"));
        Names.setCellValueFactory(new PropertyValueFactory<>("client"));
        DatesCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        qtess.setCellValueFactory(new PropertyValueFactory<>("qte"));
        pu.setCellValueFactory(new PropertyValueFactory<>("prix"));


        achat.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ContextMenu contextMenu = new ContextMenu();

        MenuItem itemPDF = new MenuItem("Génerer un PDF");
        itemPDF.setOnAction(e -> handleGenererPDF());

        MenuItem itemEmail = new MenuItem("Génerer un Email");
        itemEmail.setOnAction(e ->handleEnvoyerMail());

        contextMenu.getItems().addAll(itemPDF, itemEmail);

        achat.setContextMenu(contextMenu);

         loadClients();
         loadVoitures();

         listAchat();

    }

    @FXML public  void loadClients(){
        try (Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT nom FROM client")){
            while(rs.next()){
                Name.getItems().add(rs.getString("nom"));
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    @FXML public  void loadVoitures(){
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT design FROM voiture")){
            while(rs.next()){
                VoitureExist.getItems().add(rs.getString("design"));
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
    }
}
