package com.company.checkin;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.company.checkin.CheckInDao.CheckInRecord;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import com.company.checkin.ServerRoomCheckDao.ServerRoomCheckRecord;

public class Ui {
  public void start(Stage stage) {
    CheckInService svc = new CheckInService(new CheckInDao(Db.get()));

    // --- Tab 1: Check In/Out form ---------------------------------------------
    TextField name = new TextField();
    name.setPromptText("Your name");

    TextArea purpose = new TextArea();
    purpose.setPromptText("What are you doing in the server room?");
    purpose.setPrefRowCount(4);

    Label status = new Label();
    Button checkIn = new Button("Check In");
    Button checkOut = new Button("Check Out");

    checkIn.setOnAction(e -> {
      try {
        status.setText(svc.handleCheckIn(name.getText(), purpose.getText()));
        purpose.clear();
      } catch (Exception ex) {
        status.setText("Error: " + ex.getMessage());
      }
    });

    checkOut.setOnAction(e -> {
      try {
        status.setText(svc.handleCheckOut(name.getText()));
      } catch (Exception ex) {
        status.setText("Error: " + ex.getMessage());
      }
    });

    VBox form = new VBox(10,
        new Label("Employee Name"), name,
        new Label("Activity / Purpose"), purpose,
        new HBox(10, checkIn, checkOut),
        status);
    form.setPadding(new Insets(16));

    Tab tabCheckIn = new Tab("Check In / Out", form);
    tabCheckIn.setClosable(false);

    // --- Tab 2: Past Visits ---------------------------------------------------
    TableView<CheckInRecord> table = new TableView<>();

    TableColumn<CheckInRecord, String> colName = new TableColumn<>("Employee");
    colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().employeeName()));

    TableColumn<CheckInRecord, String> colPurpose = new TableColumn<>("Purpose");
    colPurpose.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().purpose()));

    TableColumn<CheckInRecord, String> colEntered = new TableColumn<>("Entered At");
    colEntered.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().enteredAt().toString()));

    TableColumn<CheckInRecord, String> colExited = new TableColumn<>("Exited At");
    colExited.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().exitedAt() == null ? "" : c.getValue().exitedAt().toString()));

    // --- Tab 3: Server Room Check ---------------------------------------------
    TextField empNameCheck = new TextField();
    empNameCheck.setPromptText("Your name");

    DatePicker datePicker = new DatePicker();
    Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 12);
    Spinner<Integer> minuteSpinner = new Spinner<>(0, 59, 0);

    CheckBox serverOkBox = new CheckBox("Server OK?");

    TextField airConditionField = new TextField();
    airConditionField.setPromptText("Air Condition Temperature");

    ChoiceBox<String> approveBox = new ChoiceBox<>(FXCollections.observableArrayList("Yes", "No"));
    approveBox.setValue("Yes");

    Label checkStatus = new Label();

    Button submitCheck = new Button("Submit Check");
    ServerRoomCheckService checkSvc = new ServerRoomCheckService(new ServerRoomCheckDao(Db.get()));

    submitCheck.setOnAction(e -> {
      try {
        java.time.LocalDate date = datePicker.getValue();
        int hour = hourSpinner.getValue();
        int minute = minuteSpinner.getValue();
        java.time.LocalDateTime when = date.atTime(hour, minute);

        boolean serverOk = serverOkBox.isSelected();
        int airCondition = Integer.parseInt(airConditionField.getText());
        boolean approved = approveBox.getValue().equalsIgnoreCase("Yes");

        String result = checkSvc.handleCheck(empNameCheck.getText(), when, serverOk, airCondition, approved);
        checkStatus.setText(result);

        if (result.startsWith("Server room check recorded")) {
          // Clear form after successful submit
          empNameCheck.clear();
          datePicker.setValue(null);
          hourSpinner.getValueFactory().setValue(12);
          minuteSpinner.getValueFactory().setValue(0);
          serverOkBox.setSelected(false);
          airConditionField.clear();
          approveBox.setValue("Yes");
        }

      } catch (Exception ex) {
        checkStatus.setText("Error: " + ex.getMessage());
      }
    });

    // --- Tab 4: Server Room Check History -------------------------------------
    TableView<ServerRoomCheckRecord> checkTable = new TableView<>();

    TableColumn<ServerRoomCheckRecord, String> colEmp = new TableColumn<>("Employee");
    colEmp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().employeeName()));

    TableColumn<ServerRoomCheckRecord, String> colTime = new TableColumn<>("Check Time");
    colTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().checkTime().toString()));

    TableColumn<ServerRoomCheckRecord, String> colServer = new TableColumn<>("Server OK");
    colServer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().serverOk() ? "✓" : "✗"));

    TableColumn<ServerRoomCheckRecord, String> colAir = new TableColumn<>("Air Condition");
    colAir.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().airConditionValue())));

    TableColumn<ServerRoomCheckRecord, String> colApproved = new TableColumn<>("Approved");
    colApproved.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().approved() ? "Yes" : "No"));

    checkTable.getColumns().addAll(colEmp, colTime, colServer, colAir, colApproved);

    // Refresh button for Server Room Check History
    Button refreshChecks = new Button("Refresh");
    ServerRoomCheckService checkHistorySvc = new ServerRoomCheckService(new ServerRoomCheckDao(Db.get()));

    Runnable loadChecks = () -> {
      try {
        checkTable.getItems().setAll(checkHistorySvc.listRecent(50)); // show last 50
      } catch (Exception ex) {
        checkStatus.setText("Error loading server checks: " + ex.getMessage());
      }
    };

    refreshChecks.setOnAction(e -> loadChecks.run());

    VBox checkHistoryBox = new VBox(10, refreshChecks, checkTable);
    checkHistoryBox.setPadding(new Insets(16));

    Tab tabCheckHistory = new Tab("Check History", checkHistoryBox);
    tabCheckHistory.setClosable(false);

    // Auto-load entries once when UI builds
    loadChecks.run();

    // auto-refresh every time tab is selected
    tabCheckHistory.setOnSelectionChanged(event -> {
      if (tabCheckHistory.isSelected()) {
        loadChecks.run();
      }
    });

    VBox checkForm = new VBox(10,
        new Label("Employee Name"), empNameCheck,
        new Label("Date"), datePicker,
        new HBox(5, new Label("Hour"), hourSpinner, new Label("Minute"), minuteSpinner),
        serverOkBox,
        new Label("Air Condition Value"), airConditionField,
        new Label("Approve?"), approveBox,
        submitCheck,
        checkStatus);
    checkForm.setPadding(new Insets(16));

    Tab tabCheck = new Tab("Server Room Check", checkForm);
    tabCheck.setClosable(false);

    // Refresh button for Past Visits
    Button refresh = new Button("Refresh");
    refresh.setOnAction(e -> {
      try {
        table.getItems().setAll(svc.listRecent(50)); // show last 50
      } catch (Exception ex) {
        status.setText("Error loading history: " + ex.getMessage());
      }
    });

    VBox historyBox = new VBox(10, refresh, table);
    historyBox.setPadding(new Insets(16));

    Tab tabHistory = new Tab("Past Visits", historyBox);
    tabHistory.setClosable(false);

    Runnable loadVisits = () -> {
      try {
        table.getItems().setAll(svc.listRecent(50));
      } catch (Exception ex) {
        status.setText("Error loading visits: " + ex.getMessage());
      }
    };

    refresh.setOnAction(e -> loadVisits.run());

    // auto-load once
    loadVisits.run();

    // auto-refresh every time tab is selected
    tabHistory.setOnSelectionChanged(event -> {
      if (tabHistory.isSelected()) {
        loadVisits.run();
      }
    });

    table.getColumns().addAll(colName, colPurpose, colEntered, colExited);

    // --- TabPane ---
    TabPane tabs = new TabPane(tabCheckIn, tabHistory, tabCheck, tabCheckHistory);

    Scene scene = new Scene(tabs, 640, 600);
    stage.setTitle("Server Room Check-In");
    stage.setScene(scene);
    stage.setMinWidth(640);
    stage.setMinHeight(400);
    stage.show();
  }
}
