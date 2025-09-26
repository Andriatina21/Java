module com.example.project {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.github.librepdf.openpdf;

    requires jakarta.mail;
    requires jakarta.activation;

    requires com.dlsc.formsfx;
    requires java.desktop;

    opens com.example.project to javafx.fxml;
    exports com.example.project;
}