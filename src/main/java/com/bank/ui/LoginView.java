package com.bank.ui;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private final Stage stage;
    private final AccountDAO dao = new AccountDAO();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label title = new Label("Mini Bank — Login");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button loginBtn = new Button("Login");
        Button registerBtn = new Button("Create account");
        Label msg = new Label();

        loginBtn.setOnAction(e -> {
            Account acc = dao.login(username.getText().trim(), password.getText());
            if (acc == null) {
                msg.setText("Invalid credentials.");
            } else {
                new DashboardView(stage, acc).show();
            }
        });

        registerBtn.setOnAction(e -> new RegisterView(stage).show());

        VBox root = new VBox(10, title, username, password, loginBtn, registerBtn, msg);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Mini Bank");
        stage.setScene(new Scene(root, 360, 320));
        stage.show();
    }
}
