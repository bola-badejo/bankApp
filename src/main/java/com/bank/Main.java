package com.bank;

import com.bank.db.Database;
import com.bank.ui.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Database.init();
        new LoginView(stage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
