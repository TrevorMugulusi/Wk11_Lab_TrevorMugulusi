module Wk11_Lab_TrevorMugulusi {
    requires javafx.controls;
    requires java.sql;

    opens application to javafx.graphics;
    opens ca.campusbank.atm.model to javafx.base;
}