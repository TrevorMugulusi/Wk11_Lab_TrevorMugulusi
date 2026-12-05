
package application;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;

public class Main extends Application {

	private Stage stage;
	private AtmService service = new AtmService();
	private Account currentAccount;

	private TextField accountNumber = new TextField();
	private PasswordField pin = new PasswordField();
	private Label loginStatus = new Label("Enter your account details.");
	private Button loginButton = new Button("Login");

	private Label balanceLabel;
	private Label dashboardStatus;

	private Button depositButton;
	private Button withdrawButton;
	private Button refreshButton;
	private Button historyButton;
	private Button logoutButton;

	// Colours used in the application
	private String blue = "#163B70";
	private String lightBlue = "#EAF1FC";
	private String background = "#F1F5FA";

	@Override
	public void start(Stage stage) {

		this.stage = stage;

		BorderPane root = new BorderPane();
		root.setStyle("-fx-background-color: " + background + ";");

		root.setTop(createHeader());

		GridPane grid = new GridPane();
		grid.setPadding(new Insets(30));
		grid.setHgap(15);
		grid.setVgap(15);

		Label heading = new Label("Welcome to Campus Bank");
		heading.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");

		Label subtitle = new Label("Please sign in to your account.");
		subtitle.setStyle("-fx-text-fill: #64748B;");

		accountNumber.setPromptText("Account number");
		pin.setPromptText("Enter PIN");

		loginButton.setStyle("-fx-background-color: " + blue + "; -fx-text-fill: white; -fx-padding: 10px 25px;");

		grid.add(heading, 0, 0, 2, 1);
		grid.add(subtitle, 0, 1, 2, 1);

		grid.add(new Label("Account Number:"), 0, 2);
		grid.add(accountNumber, 1, 2);

		grid.add(new Label("PIN:"), 0, 3);
		grid.add(pin, 1, 3);

		grid.add(loginButton, 1, 4);
		grid.add(loginStatus, 0, 5, 2, 1);

		loginButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				login();
			}
		});

		root.setCenter(grid);

		stage.setTitle("Campus Bank - ATM Simulator");
		stage.setScene(new Scene(root, 550, 420));
		stage.show();
	}

	// Blue header with a simple bank logo
	private HBox createHeader() {

		Label logo = new Label("CB");
		logo.setStyle("-fx-background-color: white;" + "-fx-text-fill: " + blue + ";" + "-fx-font-size: 18px;"
				+ "-fx-font-weight: bold;" + "-fx-padding: 10px;");

		Label title = new Label("CAMPUS BANK");
		title.setStyle("-fx-text-fill: white;" + "-fx-font-size: 23px;" + "-fx-font-weight: bold;");

		Label subtitle = new Label("ATM Banking Simulator");
		subtitle.setStyle("-fx-text-fill: #DCE8F9;");

		VBox text = new VBox(3);
		text.getChildren().addAll(title, subtitle);

		HBox header = new HBox(15);
		header.setPadding(new Insets(20));
		header.setStyle("-fx-background-color: " + blue + ";");
		header.getChildren().addAll(logo, text);

		return header;
	}

	// Login using a background thread
	private void login() {

		String number = accountNumber.getText().trim();
		String enteredPin = pin.getText();

		if (number.isEmpty() || enteredPin.isEmpty()) {
			loginStatus.setText("Please enter account number and PIN.");
			return;
		}

		loginStatus.setText("Processing...");
		loginButton.setDisable(true);

		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {

				try {
					Account account = service.login(number, enteredPin);

					Platform.runLater(new Runnable() {
						@Override
						public void run() {

							loginButton.setDisable(false);

							if (account == null) {
								loginStatus.setText("Invalid account number or PIN.");
							} else {
								pin.clear();
								showDashboard(account);
							}
						}
					});

				} catch (Exception e) {

					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							loginButton.setDisable(false);
							loginStatus.setText("Login error: " + e.getMessage());
						}
					});
				}
			}
		});

		worker.setDaemon(true);
		worker.start();
	}

	// Dashboard after successful login
	private void showDashboard(Account account) {

		currentAccount = account;

		BorderPane root = new BorderPane();
		root.setStyle("-fx-background-color: " + background + ";");
		root.setTop(createHeader());

		VBox content = new VBox(15);
		content.setPadding(new Insets(25));

		Label welcome = new Label("Welcome, " + account.getCustomerName() + "!");

		welcome.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");

		String number = account.getAccountNumber();
		String masked = "****" + number.substring(Math.max(0, number.length() - 4));

		Label accountLabel = new Label("Account: " + masked);
		accountLabel.setStyle("-fx-text-fill: #64748B;");

		Label balanceTitle = new Label("AVAILABLE BALANCE");
		balanceTitle.setStyle("-fx-text-fill: " + blue + "; -fx-font-weight: bold;");

		balanceLabel = new Label("$" + account.getBalance());
		balanceLabel.setStyle("-fx-font-size: 28px;" + "-fx-font-weight: bold;" + "-fx-text-fill: " + blue + ";");

		VBox balanceBox = new VBox(8);
		balanceBox.setPadding(new Insets(20));
		balanceBox.setStyle("-fx-background-color: " + lightBlue + ";");
		balanceBox.getChildren().addAll(balanceTitle, balanceLabel);

		depositButton = new Button("Deposit");
		withdrawButton = new Button("Withdraw");
		refreshButton = new Button("Refresh Balance");
		historyButton = new Button("Transaction History");
		logoutButton = new Button("Logout");

		styleButton(depositButton);
		styleButton(withdrawButton);
		styleButton(refreshButton);
		styleButton(historyButton);
		styleButton(logoutButton);

		GridPane buttons = new GridPane();
		buttons.setHgap(12);
		buttons.setVgap(12);

		buttons.add(depositButton, 0, 0);
		buttons.add(withdrawButton, 1, 0);
		buttons.add(refreshButton, 0, 1);
		buttons.add(historyButton, 1, 1);

		dashboardStatus = new Label("Ready.");

		content.getChildren().addAll(welcome, accountLabel, balanceBox, buttons, logoutButton, dashboardStatus);

		root.setCenter(content);

		depositButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				transaction("DEPOSIT");
			}
		});

		withdrawButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				transaction("WITHDRAWAL");
			}
		});

		refreshButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				refreshBalance();
			}
		});

		historyButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				loadHistory();
			}
		});

		logoutButton.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				currentAccount = null;
				accountNumber.clear();
				pin.clear();
				loginStatus.setText("Enter your account details.");
				start(stage);
			}
		});

		stage.setScene(new Scene(root, 550, 570));
	}

	// Give buttons the same blue style
	private void styleButton(Button button) {

		button.setPrefWidth(190);
		button.setStyle("-fx-background-color: " + blue + ";" + "-fx-text-fill: white;" + "-fx-font-size: 13px;"
				+ "-fx-padding: 12px;");
	}

	// Disable buttons during database operations
	private void setBusy(boolean busy) {

		depositButton.setDisable(busy);
		withdrawButton.setDisable(busy);
		refreshButton.setDisable(busy);
		historyButton.setDisable(busy);
		logoutButton.setDisable(busy);

		if (busy) {
			dashboardStatus.setText("Processing...");
		}
	}

	// Deposit and withdrawal operations
	private void transaction(String type) {

		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Campus Bank ATM");
		dialog.setHeaderText(type.equals("DEPOSIT") ? "Deposit Money" : "Withdraw Money");
		dialog.setContentText("Enter amount:");

		Optional<String> answer = dialog.showAndWait();

		if (!answer.isPresent()) {
			return;
		}

		BigDecimal amount;

		try {
			amount = new BigDecimal(answer.get().trim());

			if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2) {

				dashboardStatus.setText("Enter a positive amount with up to 2 decimals.");
				return;
			}

		} catch (NumberFormatException e) {
			dashboardStatus.setText("Please enter a valid amount.");
			return;
		}

		int id = currentAccount.getAccountId();

		setBusy(true);

		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {

				try {
					Account updated;

					if (type.equals("DEPOSIT")) {
						updated = service.deposit(id, amount);
					} else {
						updated = service.withdraw(id, amount);
					}

					Platform.runLater(new Runnable() {
						@Override
						public void run() {

							currentAccount = updated;
							balanceLabel.setText("$" + updated.getBalance());

							setBusy(false);

							dashboardStatus.setText(type + " successful: $" + amount);
						}
					});

				} catch (Exception e) {

					Platform.runLater(new Runnable() {
						@Override
						public void run() {

							setBusy(false);

							dashboardStatus.setText("Transaction failed: " + e.getMessage());
						}
					});
				}
			}
		});

		worker.setDaemon(true);
		worker.start();
	}

	// Refresh the balance from MySQL
	private void refreshBalance() {

		int id = currentAccount.getAccountId();

		setBusy(true);

		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {

				try {
					Account updated = service.getAccount(id);

					Platform.runLater(new Runnable() {
						@Override
						public void run() {

							currentAccount = updated;
							balanceLabel.setText("$" + updated.getBalance());

							setBusy(false);
							dashboardStatus.setText("Balance refreshed.");
						}
					});

				} catch (Exception e) {

					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							setBusy(false);
							dashboardStatus.setText("Error: " + e.getMessage());
						}
					});
				}
			}
		});

		worker.setDaemon(true);
		worker.start();
	}

	// Retrieve transaction history
	private void loadHistory() {

		int id = currentAccount.getAccountId();

		setBusy(true);

		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {

				try {
					List<BankTransaction> transactions = service.getRecentTransactions(id);

					Platform.runLater(new Runnable() {
						@Override
						public void run() {

							setBusy(false);
							dashboardStatus.setText("History loaded.");
							showHistory(transactions);
						}
					});

				} catch (Exception e) {

					Platform.runLater(new Runnable() {
						@Override
						public void run() {
							setBusy(false);
							dashboardStatus.setText("History error: " + e.getMessage());
						}
					});
				}
			}
		});

		worker.setDaemon(true);
		worker.start();
	}

	// Show history in a separate window
	private void showHistory(List<BankTransaction> transactions) {

		TableView<BankTransaction> table = new TableView<>();

		TableColumn<BankTransaction, Long> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("transactionId"));

		TableColumn<BankTransaction, String> typeColumn = new TableColumn<>("Type");
		typeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));

		TableColumn<BankTransaction, BigDecimal> amountColumn = new TableColumn<>("Amount");
		amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

		TableColumn<BankTransaction, BigDecimal> balanceColumn = new TableColumn<>("Balance After");
		balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));

		TableColumn<BankTransaction, LocalDateTime> timeColumn = new TableColumn<>("Date / Time");
		timeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionTime"));

		table.getColumns().add(idColumn);
		table.getColumns().add(typeColumn);
		table.getColumns().add(amountColumn);
		table.getColumns().add(balanceColumn);
		table.getColumns().add(timeColumn);

		table.setItems(FXCollections.observableArrayList(transactions));

		Label title = new Label("Transaction History");
		title.setStyle("-fx-font-size: 20px;" + "-fx-font-weight: bold;" + "-fx-text-fill: " + blue + ";");

		VBox layout = new VBox(15);
		layout.setPadding(new Insets(20));
		layout.setStyle("-fx-background-color: " + background + ";");
		layout.getChildren().addAll(title, table);

		Stage historyStage = new Stage();
		historyStage.setTitle("Campus Bank - Transaction History");
		historyStage.setScene(new Scene(layout, 750, 450));
		historyStage.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
