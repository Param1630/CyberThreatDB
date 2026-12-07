
package com.cyberthreatdb;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class DataTableScreen {

    private static final String BG = "#081321";
    private static final String PANEL = "#0C1B2B";
    private static final String BORDER = "#29415E";
    private static final String TEXT = "#E5EDF8";
    private static final String MUTED = "#8FA9C5";
    private static final String CYAN = "#8DDFFF";

    private final TableView<Map<String, Object>> table =
            new TableView<>();

    private final ObservableList<Map<String, Object>> rows =
            FXCollections.observableArrayList();

    private final FilteredList<Map<String, Object>> filteredRows =
            new FilteredList<>(rows, item -> true);

    private final Stage stage;
    private final String section;
    private final Runnable backAction;

    private TextField searchField;
    private String sql;

    private DataTableScreen(
            Stage stage, String section, Runnable backAction) {
        this.stage = stage;
        this.section = section;
        this.backAction = backAction;
    }

    public static void show(
            Stage stage, String section, Runnable backAction) {
        new DataTableScreen(stage, section, backAction).build();
    }

    private void build() {
        sql = queryFor(section);

        Label heading = new Label(section);
        heading.setStyle(
                "-fx-font-size: 25px; -fx-font-weight: bold; " +
                        "-fx-text-fill: #F1F7FF;"
        );

        Label subtitle = new Label(descriptionFor(section));
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + "; -fx-font-size: 13px;"
        );

        VBox titleBox = new VBox(7, heading, subtitle);
        titleBox.setPadding(new Insets(25, 28, 18, 28));
        titleBox.setStyle("-fx-background-color: " + BG + ";");

        searchField = new TextField();
        searchField.setPromptText("Search records...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> filterRows(newValue)
        );

        Button back = new Button("← Dashboard");
        back.setOnAction(e -> backAction.run());

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadData());

        HBox actions = new HBox(10, back, refresh, searchField);

        Button viewDetails = new Button("View Details");
        viewDetails.setOnAction(e -> showSelectedDetails());
        actions.getChildren().add(viewDetails);

        if (section.equals("Threats")
                || section.equals("Indicators")
                || section.equals("Security Events")) {

            Button deleteButton = new Button("Delete Selected");
            deleteButton.setStyle(
                    "-fx-background-color: #B91C1C;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;"
            );
            deleteButton.setOnAction(e -> deleteSelected());
            actions.getChildren().add(deleteButton);
        }

        if (section.equals("Threats")) {
            Button addThreat = new Button("+ Add Threat");
            addThreat.setOnAction(e -> addThreat());
            actions.getChildren().add(addThreat);
        }

        if (section.equals("Indicators")) {
            Button addIndicator = new Button("+ Add Indicator");
            addIndicator.setOnAction(e -> addIndicator());
            actions.getChildren().add(addIndicator);
        }

        if (section.equals("Security Events")) {
            Button addEvent = new Button("+ Add Event");
            addEvent.setOnAction(e -> addEvent());

            Button assignEvent = new Button("Assign to Investigation");
            assignEvent.setOnAction(e -> assignToInvestigation());

            Button createIncident = new Button("Create Incident from Event");
            createIncident.setOnAction(e -> createIncidentFromEvent());

            actions.getChildren().addAll(
                    addEvent, assignEvent, createIncident
            );
        }

        if (section.equals("Incidents")) {
            Button addIncident = new Button("+ Create Incident");
            addIncident.setOnAction(e -> addIncident());

            Button updateStatus = new Button("Update Status");
            updateStatus.setOnAction(e -> updateIncidentStatus());

            actions.getChildren().addAll(addIncident, updateStatus);
        }

        if (section.equals("Correlation Reports")) {
            Button correlate = new Button("Run Correlation");
            correlate.setOnAction(e -> runCorrelation());
            actions.getChildren().add(correlate);
        }

        actions.setPadding(new Insets(15, 0, 0, 0));
        actions.setStyle("-fx-background-color: " + BG + ";");

        table.setItems(filteredRows);
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
        table.setPlaceholder(new Label("No records found."));
        table.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-control-inner-background: " + PANEL + ";" +
                        "-fx-control-inner-background-alt: #102238;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-table-cell-border-color: #20354B;"
        );

        VBox bottom = new VBox(actions);
        bottom.setPadding(new Insets(0, 28, 24, 28));
        bottom.setStyle("-fx-background-color: " + BG + ";");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setTop(titleBox);
        root.setCenter(table);
        root.setBottom(bottom);

        BorderPane.setMargin(table, new Insets(0, 28, 15, 28));

        loadData();

        stage.setTitle("CyberThreatDB | " + section);

        Scene scene = new Scene(root, 1200, 720);
        scene.getStylesheets().add(
                DataTableScreen.class
                        .getResource("/cybertheme.css")
                        .toExternalForm()
        );

        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    private String queryFor(String name) {
        return switch (name) {
            case "Threats" -> """
                    SELECT threat_id, threat_name, threat_type, severity,
                           description, created_at
                    FROM THREAT ORDER BY threat_id
                    """;

            case "Indicators" -> """
                    SELECT ti.indicator_id, ti.threat_id, t.threat_name,
                           ti.indicator_type, ti.indicator_value,
                           ti.confidence, ti.created_at
                    FROM THREAT_INDICATOR ti
                    JOIN THREAT t ON t.threat_id = ti.threat_id
                    ORDER BY ti.indicator_id
                    """;

            case "Security Events" -> """
                    SELECT event_id, incident_id, event_type, source_ip,
                           destination_ip, source_port, destination_port,
                           event_url, file_hash, event_time, severity, description
                    FROM SECURITY_EVENT ORDER BY event_time DESC
                    """;

            case "Incidents" -> """
                    SELECT i.incident_id, i.incident_title, t.threat_name,
                           i.severity, i.status, u.username AS investigator,
                           i.created_at, i.resolved_at, i.remarks
                    FROM INCIDENT i
                    JOIN THREAT t ON t.threat_id = i.threat_id
                    JOIN `USER` u ON u.user_id = i.user_id
                    ORDER BY i.incident_id
                    """;

            case "Correlation Reports" -> """
                    SELECT event_id, event_type, source_ip, event_url,
                           file_hash, indicator_type, matched_indicator,
                           confidence, threat_name, threat_severity,
                           incident_title, incident_status, matched_at
                    FROM vw_cti_correlation_analysis ORDER BY event_id
                    """;

            case "Unmatched Events" -> """
                    SELECT event_id, event_type, source_ip, event_url,
                           file_hash, event_time, severity, description
                    FROM vw_unmatched_security_events ORDER BY event_time DESC
                    """;

            case "Audit Logs" -> """
                    SELECT audit_id, incident_id, old_status, new_status,
                           changed_at, remarks
                    FROM AUDIT_LOG ORDER BY audit_id DESC
                    """;

            default -> "SELECT 1 AS information";
        };
    }

    private String descriptionFor(String name) {
        return switch (name) {
            case "Threats" ->
                    "Browse and register known cyber threats.";
            case "Indicators" ->
                    "Manage IP addresses, URLs, hashes and confidence scores.";
            case "Security Events" ->
                    "Review events or add a new security event.";
            case "Incidents" ->
                    "Review incidents and update their response status.";
            case "Correlation Reports" ->
                    "Inspect matched indicators and run correlation.";
            case "Unmatched Events" ->
                    "Find events that have not matched known indicators.";
            case "Audit Logs" ->
                    "Review automatically recorded incident status changes.";
            default -> "CyberThreatDB database records.";
        };
    }

    private void loadData() {
        rows.clear();
        table.getColumns().clear();

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int count = meta.getColumnCount();

            for (int i = 1; i <= count; i++) {
                String columnName = meta.getColumnLabel(i);

                TableColumn<Map<String, Object>, String> column =
                        new TableColumn<>(
                                columnName.replace('_', ' ').toUpperCase()
                        );

                column.setCellValueFactory(data -> {
                    Object value = data.getValue().get(columnName);
                    return new SimpleStringProperty(
                            value == null ? "—" : value.toString()
                    );
                });

                column.setPrefWidth(switch (columnName) {
                    case "event_id", "incident_id", "source_port",
                         "destination_port", "confidence" -> 95;
                    case "event_type", "severity", "indicator_type" -> 140;
                    case "source_ip", "destination_ip" -> 155;
                    case "event_url", "file_hash", "description",
                         "matched_indicator", "incident_title" -> 260;
                    case "event_time", "created_at", "matched_at" -> 190;
                    default -> 160;
                });

                table.getColumns().add(column);
            }

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= count; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }

                rows.add(row);
            }

            filterRows(searchField == null ? "" : searchField.getText());

        } catch (SQLException e) {
            showError("Could not load " + section + ":\n" + e.getMessage());
        }
    }

    private void filterRows(String query) {
        String search = query == null
                ? "" : query.trim().toLowerCase();

        filteredRows.setPredicate(row -> {
            if (search.isEmpty()) return true;

            return row.values().stream()
                    .anyMatch(value -> value != null
                            && value.toString().toLowerCase().contains(search));
        });
    }

    private void deleteSelected() {
        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a record first.");
            return;
        }

        String idColumn;
        String tableName;
        String recordDescription;

        switch (section) {
            case "Threats" -> {
                idColumn = "threat_id";
                tableName = "THREAT";
                recordDescription = "threat";
            }
            case "Indicators" -> {
                idColumn = "indicator_id";
                tableName = "THREAT_INDICATOR";
                recordDescription = "indicator";
            }
            case "Security Events" -> {
                idColumn = "event_id";
                tableName = "SECURITY_EVENT";
                recordDescription = "security event";
            }
            default -> {
                showError("Deletion is not available for this section.");
                return;
            }
        }

        Object idValue = selected.get(idColumn);

        if (!(idValue instanceof Number)) {
            showError("Could not identify the selected record.");
            return;
        }

        int id = ((Number) idValue).intValue();

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete this " + recordDescription + " (ID " + id + ")?\n\n"
                        + "The database may reject deletion if related records exist.",
                ButtonType.YES,
                ButtonType.NO
        );

        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete selected record?");
        applyDarkDialog(confirm);

        confirm.showAndWait().ifPresent(choice -> {
            if (choice != ButtonType.YES) return;

            String deleteSql = "DELETE FROM " + tableName
                    + " WHERE " + idColumn + " = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(deleteSql)) {

                ps.setInt(1, id);
                int affected = ps.executeUpdate();

                loadData();

                if (affected > 0) {
                    showInfo("Record deleted successfully.");
                } else {
                    showInfo("No record was deleted.");
                }

            } catch (SQLException e) {
                showError(
                        "Deletion failed. The record may have related data.\n\n"
                                + e.getMessage()
                );
            }
        });
    }

    private void showSelectedDetails() {
        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a row first.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(section + " - Full Details");
        dialog.setHeaderText("Complete record information");

        GridPane grid = formGrid();
        grid.setPadding(new Insets(20));

        int rowIndex = 0;

        for (Map.Entry<String, Object> entry : selected.entrySet()) {
            Label field = new Label(
                    entry.getKey().replace('_', ' ').toUpperCase()
            );
            field.setStyle(
                    "-fx-font-weight: bold; -fx-text-fill: " + CYAN + ";"
            );

            TextArea value = new TextArea(
                    entry.getValue() == null
                            ? "" : entry.getValue().toString()
            );

            value.setEditable(false);
            value.setWrapText(true);
            value.setPrefRowCount(
                    entry.getValue() != null
                            && entry.getValue().toString().length() > 80
                            ? 3 : 1
            );
            value.setPrefWidth(580);

            grid.add(field, 0, rowIndex);
            grid.add(value, 1, rowIndex);
            GridPane.setHgrow(value, Priority.ALWAYS);
            rowIndex++;
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(850);
        scroll.setPrefViewportHeight(520);

        dialog.getDialogPane().setContent(scroll);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(950);
        dialog.getDialogPane().setPrefHeight(650);

        applyDarkDialog(dialog);
        dialog.showAndWait();
    }

    private void addThreat() {
        TextField name = new TextField();
        name.setPromptText("Threat name");

        TextField type = new TextField();
        type.setPromptText("e.g. Phishing, Malware, Brute Force");

        TextField userId = new TextField();
        userId.setPromptText("Existing USER ID, e.g. 2");

        ComboBox<String> severity = new ComboBox<>(
                FXCollections.observableArrayList(
                        "LOW", "MEDIUM", "HIGH", "CRITICAL"
                )
        );
        severity.setValue("HIGH");

        TextField description = new TextField();
        description.setPromptText("Description (optional)");

        GridPane grid = formGrid();
        grid.addRow(0, new Label("Threat name *"), name);
        grid.addRow(1, new Label("Threat type *"), type);
        grid.addRow(2, new Label("Owner USER ID *"), userId);
        grid.addRow(3, new Label("Severity"), severity);
        grid.addRow(4, new Label("Description"), description);

        showForm("Add Threat", grid, () -> {
            if (name.getText().isBlank() || type.getText().isBlank()
                    || userId.getText().isBlank()) {
                showError("Threat name, type and owner USER ID are required.");
                return false;
            }

            int owner;

            try {
                owner = Integer.parseInt(userId.getText().trim());
            } catch (NumberFormatException e) {
                showError("Owner USER ID must be a number.");
                return false;
            }

            String insert = """
                    INSERT INTO THREAT
                    (user_id, threat_name, threat_type, severity, description)
                    VALUES (?, ?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(insert)) {

                ps.setInt(1, owner);
                ps.setString(2, name.getText().trim());
                ps.setString(3, type.getText().trim());
                ps.setString(4, severity.getValue());
                setOptional(ps, 5, description.getText());

                ps.executeUpdate();
                loadData();
                showInfo("Threat added successfully.");
                return true;

            } catch (SQLException e) {
                showError("Could not add threat:\n" + e.getMessage());
                return false;
            }
        });
    }

    private void addIndicator() {
        TextField threatId = new TextField();
        threatId.setPromptText("Existing THREAT ID, e.g. 1");

        ComboBox<String> type = new ComboBox<>(
                FXCollections.observableArrayList("IP", "URL", "HASH")
        );
        type.setValue("IP");

        TextField value = new TextField();
        value.setPromptText("IP address, URL or file hash");

        TextField confidence = new TextField("90");

        GridPane grid = formGrid();
        grid.addRow(0, new Label("Threat ID *"), threatId);
        grid.addRow(1, new Label("Indicator type"), type);
        grid.addRow(2, new Label("Indicator value *"), value);
        grid.addRow(3, new Label("Confidence (0–100)"), confidence);

        showForm("Add Threat Indicator", grid, () -> {
            if (threatId.getText().isBlank() || value.getText().isBlank()) {
                showError("Threat ID and indicator value are required.");
                return false;
            }

            int id;
            int score;

            try {
                id = Integer.parseInt(threatId.getText().trim());
                score = Integer.parseInt(confidence.getText().trim());
            } catch (NumberFormatException e) {
                showError("Threat ID and confidence must be numbers.");
                return false;
            }

            if (score < 0 || score > 100) {
                showError("Confidence must be between 0 and 100.");
                return false;
            }

            String insert = """
                    INSERT INTO THREAT_INDICATOR
                    (threat_id, indicator_type, indicator_value, confidence)
                    VALUES (?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(insert)) {

                ps.setInt(1, id);
                ps.setString(2, type.getValue());
                ps.setString(3, value.getText().trim());
                ps.setInt(4, score);

                ps.executeUpdate();
                loadData();
                showInfo("Threat indicator added successfully.");
                return true;

            } catch (SQLException e) {
                showError("Could not add indicator:\n" + e.getMessage());
                return false;
            }
        });
    }

    private void addEvent() {
        TextField eventType = new TextField();
        eventType.setPromptText("e.g. SSH Login Failure");

        TextField sourceIp = new TextField();
        TextField destinationIp = new TextField();
        TextField eventUrl = new TextField();
        TextField fileHash = new TextField();
        TextField description = new TextField();

        ComboBox<String> severity = new ComboBox<>(
                FXCollections.observableArrayList(
                        "LOW", "MEDIUM", "HIGH", "CRITICAL"
                )
        );
        severity.setValue("MEDIUM");

        GridPane grid = formGrid();
        grid.addRow(0, new Label("Event type *"), eventType);
        grid.addRow(1, new Label("Source IP"), sourceIp);
        grid.addRow(2, new Label("Destination IP"), destinationIp);
        grid.addRow(3, new Label("Event URL"), eventUrl);
        grid.addRow(4, new Label("File hash"), fileHash);
        grid.addRow(5, new Label("Severity"), severity);
        grid.addRow(6, new Label("Description"), description);

        showForm("Add Security Event", grid, () -> {
            if (eventType.getText().isBlank()) {
                showError("Event type is required.");
                return false;
            }

            String insert = """
                    INSERT INTO SECURITY_EVENT
                    (event_type, source_ip, destination_ip, event_time,
                     severity, description, event_url, file_hash)
                    VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?, ?, ?, ?)
                    """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(insert)) {

                ps.setString(1, eventType.getText().trim());
                setOptional(ps, 2, sourceIp.getText());
                setOptional(ps, 3, destinationIp.getText());
                ps.setString(4, severity.getValue());
                setOptional(ps, 5, description.getText());
                setOptional(ps, 6, eventUrl.getText());
                setOptional(ps, 7, fileHash.getText());

                ps.executeUpdate();
                loadData();
                showInfo(
                        "Security event added successfully. " +
                                "Run correlation to check for matches."
                );
                return true;

            } catch (SQLException e) {
                showError("Could not add event:\n" + e.getMessage());
                return false;
            }
        });
    }

    private void addIncident() {
        TextField threatId = new TextField();
        threatId.setPromptText("Existing THREAT ID, e.g. 1");

        TextField userId = new TextField();
        userId.setPromptText("Existing USER ID, e.g. 2");

        TextField title = new TextField();
        title.setPromptText("Incident title");

        ComboBox<String> severity = new ComboBox<>(
                FXCollections.observableArrayList(
                        "LOW", "MEDIUM", "HIGH", "CRITICAL"
                )
        );
        severity.setValue("HIGH");

        ComboBox<String> status = new ComboBox<>(
                FXCollections.observableArrayList(
                        "OPEN", "INVESTIGATING", "RESOLVED"
                )
        );
        status.setValue("OPEN");

        TextField remarks = new TextField();
        remarks.setPromptText("Optional remarks");

        GridPane grid = formGrid();
        grid.addRow(0, new Label("Threat ID *"), threatId);
        grid.addRow(1, new Label("User ID *"), userId);
        grid.addRow(2, new Label("Incident title *"), title);
        grid.addRow(3, new Label("Severity"), severity);
        grid.addRow(4, new Label("Status"), status);
        grid.addRow(5, new Label("Remarks"), remarks);

        showForm("Create Incident", grid, () -> {
            if (threatId.getText().isBlank()
                    || userId.getText().isBlank()
                    || title.getText().isBlank()) {
                showError("Threat ID, User ID and title are required.");
                return false;
            }

            int tid;
            int uid;

            try {
                tid = Integer.parseInt(threatId.getText().trim());
                uid = Integer.parseInt(userId.getText().trim());
            } catch (NumberFormatException e) {
                showError("Threat ID and User ID must be numbers.");
                return false;
            }

            String insert = """
                INSERT INTO INCIDENT
                (threat_id, user_id, incident_title, severity,
                 status, resolved_at, remarks)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(insert)) {

                ps.setInt(1, tid);
                ps.setInt(2, uid);
                ps.setString(3, title.getText().trim());
                ps.setString(4, severity.getValue());
                ps.setString(5, status.getValue());

                if ("RESOLVED".equals(status.getValue())) {
                    ps.setTimestamp(
                            6, new Timestamp(System.currentTimeMillis())
                    );
                } else {
                    ps.setNull(6, Types.TIMESTAMP);
                }

                setOptional(ps, 7, remarks.getText());
                ps.executeUpdate();

                loadData();
                showInfo("Incident created successfully.");
                return true;

            } catch (SQLException e) {
                showError("Could not create incident:\n" + e.getMessage());
                return false;
            }
        });
    }

    private void assignToInvestigation() {
        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a security event first.");
            return;
        }

        int eventId = ((Number) selected.get("event_id")).intValue();

        ObservableList<String> incidents =
                FXCollections.observableArrayList();

        Map<String, Integer> incidentIds = new LinkedHashMap<>();

        String query = """
            SELECT incident_id, incident_title
            FROM INCIDENT
            ORDER BY incident_id
            """;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("incident_id");
                String label = "ID " + id + " - "
                        + rs.getString("incident_title");

                incidents.add(label);
                incidentIds.put(label, id);
            }

        } catch (SQLException e) {
            showError("Could not load incidents:\n" + e.getMessage());
            return;
        }

        if (incidents.isEmpty()) {
            showError("No incidents exist. Create an incident first.");
            return;
        }

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>(incidents.get(0), incidents);

        dialog.setTitle("Assign Security Event");
        dialog.setHeaderText("Security Event ID: " + eventId);
        dialog.setContentText("Select the investigation:");
        applyDarkDialog(dialog);

        dialog.showAndWait().ifPresent(choice -> {
            Integer incidentId = incidentIds.get(choice);
            if (incidentId == null) return;

            String update = """
                UPDATE SECURITY_EVENT
                SET incident_id = ?
                WHERE event_id = ?
                """;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(update)) {

                ps.setInt(1, incidentId);
                ps.setInt(2, eventId);
                ps.executeUpdate();

                loadData();
                showInfo("Security event " + eventId
                        + " assigned to incident " + incidentId + ".");

            } catch (SQLException e) {
                showError("Could not assign event:\n" + e.getMessage());
            }
        });
    }

    private void createIncidentFromEvent() {
        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a security event first.");
            return;
        }

        int eventId = ((Number) selected.get("event_id")).intValue();

        Object currentIncident = selected.get("incident_id");
        if (currentIncident != null) {
            showError("This event is already linked to incident "
                    + currentIncident + ". Use Assign to Investigation "
                    + "if you need to change its investigation.");
            return;
        }

        TextField title = new TextField();
        title.setText("Investigation: "
                + selected.get("event_type") + " (Event " + eventId + ")");

        ComboBox<String> threatChoice = new ComboBox<>();
        Map<String, Integer> threatIds = new LinkedHashMap<>();

        ComboBox<String> analystChoice = new ComboBox<>();
        Map<String, Integer> analystIds = new LinkedHashMap<>();

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT threat_id, threat_name FROM THREAT ORDER BY threat_id")) {
                while (rs.next()) {
                    int id = rs.getInt("threat_id");
                    String label = "ID " + id + " - "
                            + rs.getString("threat_name");
                    threatChoice.getItems().add(label);
                    threatIds.put(label, id);
                }
            }

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT user_id, username FROM `USER` ORDER BY user_id")) {
                while (rs.next()) {
                    int id = rs.getInt("user_id");
                    String label = "ID " + id + " - "
                            + rs.getString("username");
                    analystChoice.getItems().add(label);
                    analystIds.put(label, id);
                }
            }

        } catch (SQLException e) {
            showError("Could not load threats and analysts:\n" + e.getMessage());
            return;
        }

        if (threatChoice.getItems().isEmpty()
                || analystChoice.getItems().isEmpty()) {
            showError("At least one threat and one user must exist first.");
            return;
        }

        threatChoice.getSelectionModel().selectFirst();
        analystChoice.getSelectionModel().selectFirst();

        ComboBox<String> severity = new ComboBox<>(
                FXCollections.observableArrayList(
                        "LOW", "MEDIUM", "HIGH", "CRITICAL"
                )
        );
        severity.setValue(
                selected.get("severity") == null
                        ? "HIGH" : selected.get("severity").toString()
        );

        TextArea remarks = new TextArea(
                "Created after reviewing security event " + eventId
                        + ". Event type: " + selected.get("event_type")
                        + "; Source IP: " + selected.get("source_ip")
        );
        remarks.setWrapText(true);
        remarks.setPrefRowCount(3);

        GridPane grid = formGrid();
        grid.addRow(0, new Label("Event ID"),
                new Label(String.valueOf(eventId)));
        grid.addRow(1, new Label("Event type"),
                new Label(String.valueOf(selected.get("event_type"))));
        grid.addRow(2, new Label("Source IP"),
                new Label(String.valueOf(selected.get("source_ip"))));
        grid.addRow(3, new Label("Incident title *"), title);
        grid.addRow(4, new Label("Threat *"), threatChoice);
        grid.addRow(5, new Label("Assigned analyst *"), analystChoice);
        grid.addRow(6, new Label("Severity"), severity);
        grid.addRow(7, new Label("Remarks"), remarks);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Incident from Event");
        dialog.setHeaderText("Review the event and start an investigation");

        ButtonType save = new ButtonType(
                "Create and Link", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(650);
        applyDarkDialog(dialog);

        dialog.setResultConverter(button -> button);

        dialog.showAndWait().ifPresent(result -> {
            if (result != save) return;

            if (title.getText().isBlank()
                    || threatChoice.getValue() == null
                    || analystChoice.getValue() == null) {
                showError("Incident title, threat and analyst are required.");
                return;
            }

            Integer threatId = threatIds.get(threatChoice.getValue());
            Integer analystId = analystIds.get(analystChoice.getValue());

            if (threatId == null || analystId == null) {
                showError("Select a valid threat and analyst.");
                return;
            }

            String insertIncident = """
                INSERT INTO INCIDENT
                (threat_id, user_id, incident_title, severity,
                 status, resolved_at, remarks)
                VALUES (?, ?, ?, ?, 'OPEN', NULL, ?)
                """;

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                try {
                    int newIncidentId;

                    try (PreparedStatement ps = con.prepareStatement(
                            insertIncident, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, threatId);
                        ps.setInt(2, analystId);
                        ps.setString(3, title.getText().trim());
                        ps.setString(4, severity.getValue());
                        setOptional(ps, 5, remarks.getText());

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException(
                                        "Could not retrieve the new incident ID."
                                );
                            }
                            newIncidentId = keys.getInt(1);
                        }
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE SECURITY_EVENT SET incident_id = ? "
                                    + "WHERE event_id = ? AND incident_id IS NULL")) {

                        ps.setInt(1, newIncidentId);
                        ps.setInt(2, eventId);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "The event could not be linked. "
                                            + "It may already belong to another incident."
                            );
                        }
                    }

                    con.commit();
                    loadData();

                    showInfo("Incident created successfully!\n"
                            + "Incident ID: " + newIncidentId
                            + "\nEvent ID: " + eventId
                            + "\nStatus: OPEN"
                            + "\nThe event is now linked to this incident.");

                } catch (Exception e) {
                    con.rollback();
                    showError(
                            "Incident creation failed. Changes were rolled back.\n"
                                    + e.getMessage()
                    );
                } finally {
                    con.setAutoCommit(true);
                }

            } catch (SQLException e) {
                showError("Database operation failed:\n" + e.getMessage());
            }
        });
    }

    private void updateIncidentStatus() {
        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select an incident row first.");
            return;
        }

        int incidentId =
                ((Number) selected.get("incident_id")).intValue();

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                "INVESTIGATING", "OPEN", "INVESTIGATING", "RESOLVED"
        );
        dialog.setTitle("Update Incident");
        dialog.setHeaderText("Incident ID: " + incidentId);
        dialog.setContentText("Choose new status:");
        applyDarkDialog(dialog);

        dialog.showAndWait().ifPresent(status -> {
            try (Connection con = DBConnection.getConnection();
                 CallableStatement call = con.prepareCall(
                         "{CALL sp_update_incident_status(?, ?)}")) {

                call.setInt(1, incidentId);
                call.setString(2, status);
                call.execute();

                loadData();
                showInfo("Incident status updated to " + status + ".");

            } catch (SQLException e) {
                showError("Could not update incident:\n" + e.getMessage());
            }
        });
    }

    private void runCorrelation() {
        try (Connection con = DBConnection.getConnection();
             CallableStatement call =
                     con.prepareCall("{CALL sp_correlate_events()}")) {

            call.execute();
            loadData();
            showInfo("Correlation completed. The report has been refreshed.");

        } catch (SQLException e) {
            showError("Could not run correlation:\n" + e.getMessage());
        }
    }

    private GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(18));
        grid.setStyle("-fx-background-color: " + PANEL + ";");

        return grid;
    }

    private void showForm(
            String title, GridPane grid, SaveAction saveAction) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Fields marked * are required.");

        ButtonType save =
                new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes()
                .addAll(save, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setMinWidth(560);

        applyDarkDialog(dialog);

        dialog.showAndWait().ifPresent(result -> {
            if (result == save) saveAction.save();
        });
    }

    private void applyDarkDialog(Dialog<?> dialog) {
        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + PANEL + ";"
        );

        String css = DataTableScreen.class
                .getResource("/cybertheme.css").toExternalForm();

        if (!dialog.getDialogPane().getStylesheets().contains(css)) {
            dialog.getDialogPane().getStylesheets().add(css);
        }
    }

    @FunctionalInterface
    private interface SaveAction {
        boolean save();
    }

    private void setOptional(
            PreparedStatement ps, int index, String value)
            throws SQLException {

        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        applyDarkDialog(alert);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        applyDarkDialog(alert);
        alert.showAndWait();
    }
}
