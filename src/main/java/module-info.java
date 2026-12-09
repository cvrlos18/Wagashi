module cl.duoc.wagashi {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.wagashi to javafx.fxml;
    opens cl.duoc.wagashi.controller to javafx.fxml;

    exports cl.duoc.wagashi;
}