module projet1.gestiondustock {
    requires javafx.controls;
    requires javafx.web;
    requires javafx.graphics;
    requires java.sql;


    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.apache.poi.ooxml;

    opens projet1.gestiondustock to javafx.fxml;
    exports projet1.gestiondustock;
}