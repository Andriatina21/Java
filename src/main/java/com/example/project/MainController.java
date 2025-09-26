package com.example.project;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import java.io.IOException;

public class MainController {
    @FXML private BorderPane BorderPane;
    @FXML private Button btnVoit;
    @FXML private Button btnCli;
    @FXML private Button btnAcha;
    @FXML private Button btnPlus;
    @FXML private Button btnAcceuil;

    @FXML void initialize(){
        btnVoit.setOnAction(e -> loadUI("hello-view"));
        btnCli.setOnAction(e -> loadUI("Client"));
        btnAcha.setOnAction(e -> loadUI("Achat"));
        btnPlus.setOnAction(e -> loadUI("Statistiques"));
        btnAcceuil.setOnAction(e -> loadUI("Acceuil"));
    }

    private void loadUI(String ui){
        try{
            Parent View = FXMLLoader.load(getClass().getResource("/com/example/project/" + ui + ".fxml"));
            BorderPane.setCenter(View);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
