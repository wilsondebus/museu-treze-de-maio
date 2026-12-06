module br.ufn.museu {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens br.ufn.museu to javafx.fxml;
    exports br.ufn.museu;
}