module iku.proyects.supermercado_vega {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.jdi;
    requires java.sql;
    requires java.desktop;


    opens iku.proyects.supermercado_vega to javafx.fxml;
    exports iku.proyects.supermercado_vega;
    exports iku.proyects.supermercado_vega.controller;
    opens iku.proyects.supermercado_vega.controller to javafx.fxml;
}