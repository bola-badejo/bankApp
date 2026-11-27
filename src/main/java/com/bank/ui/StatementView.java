package com.bank.ui;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.Transaction;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class StatementView {

    private final Stage stage;
    private final Account account;
    private final AccountDAO dao = new AccountDAO();

    public StatementView(Stage stage, Account account) {
        this.stage = stage;
        this.account = account;
    }

    public void show() {
        Label title = new Label("Statement — " + account.getFullName());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Transaction> table = new TableView<>();
        table.setPlaceholder(new Label("No transactions yet."));

        TableColumn<Transaction, String> when = new TableColumn<>("When");
        when.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        when.setPrefWidth(150);

        TableColumn<Transaction, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(new PropertyValueFactory<>("type"));
        type.setPrefWidth(110);

        TableColumn<Transaction, String> counterparty = new TableColumn<>("Counterparty");
        counterparty.setCellValueFactory(new PropertyValueFactory<>("counterpartyUsername"));
        counterparty.setPrefWidth(130);

        TableColumn<Transaction, Double> amount = new TableColumn<>("Amount");
        amount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amount.setPrefWidth(100);

        TableColumn<Transaction, Double> balance = new TableColumn<>("Balance After");
        balance.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));
        balance.setPrefWidth(120);

        table.getColumns().add(when);
        table.getColumns().add(type);
        table.getColumns().add(counterparty);
        table.getColumns().add(amount);
        table.getColumns().add(balance);

        table.setItems(FXCollections.observableArrayList(dao.getStatement(account.getId())));

        Button back = new Button("Back");
        back.setOnAction(e -> new DashboardView(stage, account).show());

        HBox actions = new HBox(10, back);
        VBox root = new VBox(15, title, table, actions);
        root.setPadding(new Insets(25));

        stage.setScene(new Scene(root, 680, 460));
    }
}
