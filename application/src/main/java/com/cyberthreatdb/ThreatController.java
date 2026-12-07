
package com.cyberthreatdb;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ThreatController {

    private final TableView<ObservableList<String>> table = new TableView<>();

    public void show(Stage stage) {
        TableColumn<ObservableList<String>, String> id =
                column("ID", 0, 55);
        TableColumn<ObservableList<String>, String> name =
                column("Threat Name", 1, 210);
        TableColumn<ObservableList<String>, String> type =
                column("Type", 2, 120);
        TableColumn<ObservableList<String>, String> severity =
                column("Severity", 3, 100);
        TableColumn<ObservableList<String>, String> description =
                column("Description", 4, 260);
        TableColumn<ObservableList<String>, String> created =
                column("Created At", 5, 160);

        table.getColumns().setAll(id, name, type, severity, description, created);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadData());

        Button back = new Button("Back to Dashboard");
        back.setOnAction(e -> {
            try {
                new Main().start(stage);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        HBox actions = new HBox(10, back, refresh);
        actions.setPadding(new Insets(12));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #F3F6FB;");

        Label heading = new Label("Threat Management");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        root.setTop(heading);
        root.setCenter(table);
        root.setBottom(actions);

        loadData();

        stage.setTitle("CyberThreatDB | Threat Management");
        stage.setScene(new Scene(root, 1100, 650));
        stage.show();
    }

    private TableColumn<ObservableList<String>, String> column(
            String title, int index, double width) {

        TableColumn<ObservableList<String>, String> col =
                new TableColumn<>(title);

        col.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().get(index)));

        col.setPrefWidth(width);
        return col;
    }

    private void loadData() {
        ObservableList<ObservableList<String>> rows =
                FXCollections.observableArrayList();

        String sql = """
                SELECT threat_id, threat_name, threat_type,
                       severity, description, created_at
                FROM THREAT
                ORDER BY threat_id
                """;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ObservableList<String> row =
                        FXCollections.observableArrayList();

                for (int i = 1; i <= 6; i++) {
                    String value = rs.getString(i);
                    row.add(value == null ? "" : value);
                }
                rows.add(row);
            }

            table.setItems(rows);

        } catch (Exception e) {
            showError("Could not load threats:\n" + e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
