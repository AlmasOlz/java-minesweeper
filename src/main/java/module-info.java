module com.example.projectsrsp {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;

    opens com.example.projectsrsp to javafx.fxml;
    exports com.example.projectsrsp;
}