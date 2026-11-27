package com.bank.ui;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class DashboardView {

    private final Stage stage;
    private final Account account;
    private final AccountDAO dao = new AccountDAO();
    private final Label balanceLabel = new Label();

    public DashboardView(Stage stage, Account account) {
        this.stage = stage;
        this.account = account;
    }

    public void show() {
        Label welcome = new Label("Welcome, " + account.getFullName());
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        refreshBalance();

        TextField depositAmt = new TextField();
        depositAmt.setPromptText("Amount");
        Button depositBtn = new Button("Deposit");

        TextField withdrawAmt = new TextField();
        withdrawAmt.setPromptText("Amount");
        Button withdrawBtn = new Button("Withdraw");

        TextField transferUser = new TextField();
        transferUser.setPromptText("Recipient username");
        TextField transferAmt = new TextField();
        transferAmt.setPromptText("Amount");
        Button transferBtn = new Button("Transfer");

        Label msg = new Label();
        Button statementBtn = new Button("View statement");
        Button logout = new Button("Logout");

        statementBtn.setOnAction(e -> new StatementView(stage, account).show());

        depositBtn.setOnAction(e -> {
            Double amt = parse(depositAmt.getText());
            if (amt == null) { msg.setText("Enter a valid amount."); return; }
            if (dao.deposit(account.getId(), amt)) {
                msg.setText("Deposited " + amt);
                depositAmt.clear();
                refreshBalance();
            } else {
                msg.setText("Deposit failed.");
            }
        });

        withdrawBtn.setOnAction(e -> {
            Double amt = parse(withdrawAmt.getText());
            if (amt == null) { msg.setText("Enter a valid amount."); return; }
            if (dao.withdraw(account.getId(), amt)) {
                msg.setText("Withdrew " + amt);
                withdrawAmt.clear();
                refreshBalance();
            } else {
                msg.setText("Withdrawal failed (insufficient funds?).");
            }
        });

        transferBtn.setOnAction(e -> {
            Double amt = parse(transferAmt.getText());
            String to = transferUser.getText().trim();
            if (amt == null || to.isEmpty()) { msg.setText("Enter recipient and amount."); return; }
            if (dao.transfer(account.getId(), to, amt)) {
                msg.setText("Transferred " + amt + " to " + to);
                transferUser.clear();
                transferAmt.clear();
                refreshBalance();
            } else {
                msg.setText("Transfer failed (recipient? funds?).");
            }
        });

        logout.setOnAction(e -> new LoginView(stage).show());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Deposit:"), 0, 0);
        grid.add(depositAmt, 1, 0);
        grid.add(depositBtn, 2, 0);
        grid.add(new Label("Withdraw:"), 0, 1);
        grid.add(withdrawAmt, 1, 1);
        grid.add(withdrawBtn, 2, 1);
        grid.add(new Label("Transfer to:"), 0, 2);
        grid.add(transferUser, 1, 2);
        grid.add(new Label("Amount:"), 0, 3);
        grid.add(transferAmt, 1, 3);
        grid.add(transferBtn, 2, 3);

        HBox top = new HBox(welcome);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox footer = new HBox(10, statementBtn, logout);
        VBox root = new VBox(15, top, balanceLabel, grid, msg, footer);
        root.setPadding(new Insets(25));

        stage.setScene(new Scene(root, 480, 400));
    }

    private void refreshBalance() {
        try {
            double b = dao.getBalance(account.getId());
            account.setBalance(b);
            balanceLabel.setText(String.format("Balance: ₦%.2f", b));
            balanceLabel.setStyle("-fx-font-size: 16px;");
        } catch (SQLException e) {
            balanceLabel.setText("Balance: (error)");
        }
    }

    private Double parse(String s) {
        try {
            double v = Double.parseDouble(s.trim());
            return v > 0 ? v : null;
        } catch (Exception e) {
            return null;
        }
    }
}
