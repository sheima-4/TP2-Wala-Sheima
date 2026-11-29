module ca.qc.bdeb.sim.tp2walasheima {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;


    opens ca.qc.bdeb.sim.tp2walasheima to javafx.fxml;
    exports ca.qc.bdeb.sim.tp2walasheima;
}