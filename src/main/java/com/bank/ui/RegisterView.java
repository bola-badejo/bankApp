package com.bank.ui;

import com.bank.dao.AccountDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegisterView {

    private final Stage stage;
    private final AccountDAO dao = new AccountDAO();

    public RegisterView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField fullName = new TextField();
        fullName.setPromptText("Full name");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button createBtn = new Button("Register");
        Button backBtn = new Button("Back to login");
        Label msg = new Label();

        createBtn.setOnAction(e -> {
            String u = username.getText().trim();
            String p = password.getText();
            String n = fullName.getText().trim();
            if (u.isEmpty() || p.isEmpty() || n.isEmpty()) {
                msg.setText("All fields required.");
                return;
            }
            if (dao.register(u, p, n)) {
                msg.setText("Account created. You can log in.");
            } else {
                msg.setText("Username already taken.");
            }
        });

        backBtn.setOnAction(e -> new LoginView(stage).show());

        VBox root = new VBox(10, title, fullName, username, password, createBtn, backBtn, msg);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 360, 380));
    }
}
