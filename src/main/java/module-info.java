module iku.proyects.supermercado_vega {
    requires javafx.controls;
    requires javafx.fxml;


    opens iku.proyects.supermercado_vega to javafx.fxml;
    exports iku.proyects.supermercado_vega;
    exports iku.proyects.supermercado_vega.controller;
    opens iku.proyects.supermercado_vega.controller to javafx.fxml;
}