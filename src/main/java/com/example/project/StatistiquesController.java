package com.example.project;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

public class StatistiquesController {


    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private TableView<Voiture> tableVoituresNonVendues;
    @FXML private TableColumn<Voiture, String> colDesign;
    @FXML private TableColumn<Voiture, Integer> colPrix;
    @FXML private TableColumn<Voiture, Integer> colStock;


    @FXML private TableView<RecetteMois> tableRecette;
    @FXML private TableColumn<RecetteMois, String> colMois;
    @FXML private TableColumn<RecetteMois, Integer> colRecette;

    @FXML
    public void initialize() {

        colDesign.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDesign()));
        colPrix.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getPrix()).asObject());
        colStock.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getNombre()).asObject());

        colMois.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getMois()));
        colRecette.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getRecette()).asObject());

        chargerRecette6DerniersMois();
    }

    @FXML
    public void listerVoituresNonVendues() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        if (debut == null || fin == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner les deux dates !").show();
            return;
        }

        ObservableList<Voiture> list = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT v.* FROM voiture v WHERE v.idvoit NOT IN (" +
                             "SELECT a.idvoit FROM achat a WHERE a.date BETWEEN ? AND ?)"
             )) {
            ps.setDate(1, java.sql.Date.valueOf(debut));
            ps.setDate(2, java.sql.Date.valueOf(fin));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Voiture(
                        rs.getInt("idvoit"),
                        rs.getString("design"),
                        rs.getInt("prix"),
                        rs.getInt("nombre")
                ));
            }
            tableVoituresNonVendues.setItems(list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void chargerRecette6DerniersMois() {
        ObservableList<RecetteMois> list = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection()) {
            for (int i = 5; i >= 0; i--) {
                YearMonth ym = YearMonth.now().minusMonths(i);
                String mois = ym.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH) + " " + ym.getYear();

                PreparedStatement ps = con.prepareStatement(
                        "SELECT SUM(a.qte * v.prix) AS total " +
                                "FROM achat a INNER JOIN voiture v ON a.idvoit = v.idvoit " +
                                "WHERE EXTRACT(YEAR FROM a.date) = ? AND EXTRACT(MONTH FROM a.date) = ?"
                );
                ps.setInt(1, ym.getYear());
                ps.setInt(2, ym.getMonthValue());
                ResultSet rs = ps.executeQuery();
                int total = 0;
                if (rs.next()) {
                    total = rs.getInt("total");
                }
                list.add(new RecetteMois(mois, total));
                rs.close();
                ps.close();
            }
            tableRecette.setItems(list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static class Voiture {
        private int idvoit;
        private String design;
        private int prix;
        private int nombre;

        public Voiture(int idvoit, String design, int prix, int nombre) {
            this.idvoit = idvoit;
            this.design = design;
            this.prix = prix;
            this.nombre = nombre;
        }
        public int getIdvoit() { return idvoit; }
        public String getDesign() { return design; }
        public int getPrix() { return prix; }
        public int getNombre() { return nombre; }
    }


    public static class RecetteMois {
        private String mois;
        private int recette;

        public RecetteMois(String mois, int recette) {
            this.mois = mois;
            this.recette = recette;
        }
        public String getMois() { return mois; }
        public int getRecette() { return recette; }
    }
}