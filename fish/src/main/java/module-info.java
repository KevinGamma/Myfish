module com.example.fish {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;
    requires java.management;
    requires java.desktop;
    requires javafx.media;
    requires java.logging;

    opens com.example.fish to javafx.fxml;
    exports com.example.fish;
    exports com.example.fish.controller;
    opens com.example.fish.controller to javafx.fxml;
    exports com.example.fish.util;
    opens com.example.fish.util to javafx.fxml;
    exports com.example.fish.model;
    opens com.example.fish.model to javafx.fxml;
}