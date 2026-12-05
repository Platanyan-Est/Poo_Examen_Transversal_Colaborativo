module dev.platanyan.poo_examen {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;

    opens dev.platanyan.poo_examen.controller to javafx.fxml;
    exports dev.platanyan.poo_examen;
}