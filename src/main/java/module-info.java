module cl.duoc.wagashi {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.wagashi to javafx.fxml;
    exports cl.duoc.wagashi;
}