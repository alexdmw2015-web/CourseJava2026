module com.example.library {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    // Для Gson (чтобы работал с Book)
    opens com.example.library.model to com.google.gson;

    // ДЛЯ FXML (чтобы работали @FXML-поля в контроллерах)
    opens com.example.library.ui to javafx.fxml;

    exports com.example.library;
    exports com.example.library.ui;
}
