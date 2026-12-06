module br.ufn.museu {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens br.ufn.museu to javafx.fxml;
    opens br.ufn.museu.controller to javafx.fxml;
    opens br.ufn.museu.model to javafx.base;

    exports br.ufn.museu;
}