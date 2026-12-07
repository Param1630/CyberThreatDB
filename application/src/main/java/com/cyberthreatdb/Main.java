package com.cyberthreatdb;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main extends Application {

    private Stage stage;
    private final String[] sections = {
            "Dashboard", "Threats", "Indicators",
            "Security Events", "Incidents",
            "Correlation Reports", "Unmatched Events", "Audit Logs"
    };

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showDashboard();
    }

    private void showDashboard() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("dashboard-root");

        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(28, 14, 24, 14));
        sidebar.setPrefWidth(238);
        sidebar.setStyle("-fx-background-color: #111827;");

        Label brand = new Label("◈ CyberThreatDB");
        brand.setTextFill(Color.WHITE);
        brand.setFont(Font.font("Arial", 22));
        brand.setPadding(new Insets(0, 0, 3, 4));

        Label sub = new Label("THREAT INTELLIGENCE");
        sub.setTextFill(Color.web("#94A3B8"));
        sub.setFont(Font.font("Arial", 10));
        sub.setPadding(new Insets(0, 0, 18, 5));

        sidebar.getChildren().addAll(brand, sub, new Separator());

        for (String section : sections) {
            Button button = new Button(section.equals("Dashboard")
                    ? "▦   " + section : "     " + section);

            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setPrefHeight(43);
            button.setStyle(section.equals("Dashboard")
                    ? activeNavStyle() : navStyle());

            button.setOnAction(e -> {
                if (section.equals("Dashboard")) {
                    showDashboard();
                } else {
                    DataTableScreen.show(stage, section, this::showDashboard);
                }
            });

            sidebar.getChildren().add(button);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("CYBERSECURITY ANALYTICS\nMySQL · JavaFX · JDBC");
        footer.setTextFill(Color.web("#94A3B8"));
        footer.setFont(Font.font("Arial", 10));
        footer.setPadding(new Insets(15, 4, 0, 4));
        sidebar.getChildren().addAll(spacer, new Separator(), footer);

        Label eyebrow = new Label("OVERVIEW  /  SECURITY OPERATIONS");
        eyebrow.setStyle("-fx-text-fill: #78a8d5; -fx-font-size: 11px;");

        Label heading = new Label("Security Dashboard");
        heading.setFont(Font.font("Arial", 29));
        heading.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Monitor threats, security events and incident response."
        );
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(9, eyebrow, heading, subtitle);
        header.setPadding(new Insets(28, 30, 22, 30));

        Label threatValue = new Label("—");
        Label eventValue = new Label("—");
        Label incidentValue = new Label("—");
        Label indicatorValue = new Label("—");

        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(16);

        cards.add(statCard("TOTAL THREATS", threatValue, "#2563EB", "Threat intelligence records"), 0, 0);
        cards.add(statCard("SECURITY EVENTS", eventValue, "#0891B2", "Collected event records"), 1, 0);
        cards.add(statCard("TOTAL INCIDENTS", incidentValue, "#D97706", "Tracked security incidents"), 0, 1);
        cards.add(statCard("THREAT INDICATORS", indicatorValue, "#7C3AED", "IPs, URLs and file hashes"), 1, 1);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        cards.getColumnConstraints().addAll(c1, c2);

        Label severityTitle = new Label("INCIDENT STATUS");
        severityTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #172033;");

        HBox statusCards = new HBox(12);
        statusCards.getChildren().addAll(
                miniStatus("OPEN", "#DC2626"),
                miniStatus("INVESTIGATING", "#D97706"),
                miniStatus("RESOLVED", "#059669")
        );

        VBox lower = new VBox(14, severityTitle, statusCards);
        lower.setPadding(new Insets(24, 30, 30, 30));
        lower.getStyleClass().add("chart-panel");

        PieChart threatChart = createThreatChart();
        PieChart incidentChart = createIncidentChart();

        threatChart.setTitle("Threat Severity");
        incidentChart.setTitle("Incident Status");
        threatChart.getStyleClass().add("chart-panel");
        incidentChart.getStyleClass().add("chart-panel");

        threatChart.setLegendVisible(true);
        incidentChart.setLegendVisible(true);

        threatChart.setPrefHeight(300);
        incidentChart.setPrefHeight(300);

        HBox charts = new HBox(16, threatChart, incidentChart);
        charts.setPadding(new Insets(24, 0, 24, 0));

        HBox.setHgrow(threatChart, Priority.ALWAYS);
        HBox.setHgrow(incidentChart, Priority.ALWAYS);

        VBox content = new VBox(header, cards, charts, lower);
        content.setPadding(new Insets(0, 30, 30, 30));
        VBox.setVgrow(lower, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #081321; -fx-background-color: #081321;");

        root.setLeft(sidebar);
        root.setCenter(scroll);

        loadStatistics(threatValue, eventValue, incidentValue, indicatorValue, statusCards);

        stage.setTitle("CyberThreatDB | Security Operations");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        Scene scene = new Scene(root, 1200, 760);
        scene.getStylesheets().add(
                getClass().getResource("/cybertheme.css").toExternalForm()
        );
        stage.setScene(scene);
        stage.show();
    }

    private VBox statCard(String title, Label value, String accent, String detail) {
        VBox card = new VBox(13);
        card.setPadding(new Insets(22));
        card.setMinHeight(145);
        card.getStyleClass().add("metric-card");

        Label label = new Label(title);
        label.getStyleClass().add("metric-title");

        value.setFont(Font.font("Arial", 31));
        value.setStyle("-fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        value.getStyleClass().add("metric-value");

        Label description = new Label(detail);
        description.getStyleClass().add("metric-description");

        card.getChildren().addAll(label, value, description);
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox miniStatus(String name, String color) {
        Label count = new Label("—");
        count.setFont(Font.font("Arial", 25));
        count.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");

        Label title = new Label(name);
        title.setStyle("-fx-text-fill: #a9bfd7; -fx-font-size: 11px;");

        VBox box = new VBox(8, title, count);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: #102238; -fx-background-radius: 10; -fx-border-color: #29415e; -fx-border-radius: 10;");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);

        box.setUserData(name);
        return box;
    }
    private PieChart createThreatChart() {
        PieChart chart = new PieChart();
        chart.setTitle("Threat Severity Distribution");

        String sql = """
            SELECT severity, COUNT(*) AS total
            FROM THREAT
            GROUP BY severity
            ORDER BY severity
            """;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                chart.getData().add(new PieChart.Data(
                        rs.getString("severity"),
                        rs.getInt("total")
                ));
            }

        } catch (Exception e) {
            showError("Could not load threat chart:\n" + e.getMessage());
        }

        return chart;
    }

    private PieChart createIncidentChart() {
        PieChart chart = new PieChart();
        chart.setTitle("Incident Status Distribution");

        String sql = """
            SELECT status, COUNT(*) AS total
            FROM INCIDENT
            GROUP BY status
            ORDER BY status
            """;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                chart.getData().add(new PieChart.Data(
                        rs.getString("status"),
                        rs.getInt("total")
                ));
            }

        } catch (Exception e) {
            showError("Could not load incident chart:\n" + e.getMessage());
        }

        return chart;
    }

    private void loadStatistics(
            Label threats, Label events, Label incidents, Label indicators,
            HBox statusCards) {

        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM THREAT) AS threats,
                    (SELECT COUNT(*) FROM SECURITY_EVENT) AS events,
                    (SELECT COUNT(*) FROM INCIDENT) AS incidents,
                    (SELECT COUNT(*) FROM THREAT_INDICATOR) AS indicators
                """;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                threats.setText(rs.getString("threats"));
                events.setText(rs.getString("events"));
                incidents.setText(rs.getString("incidents"));
                indicators.setText(rs.getString("indicators"));
            }

            for (javafx.scene.Node node : statusCards.getChildren()) {
                if (node instanceof VBox box) {
                    String status = (String) box.getUserData();
                    Label count = (Label) box.getChildren().get(1);

                    try (var ps = con.prepareStatement(
                            "SELECT COUNT(*) FROM INCIDENT WHERE status = ?")) {
                        ps.setString(1, status);
                        try (ResultSet r = ps.executeQuery()) {
                            if (r.next()) count.setText(r.getString(1));
                        }
                    }
                }
            }

        } catch (Exception e) {
            showError("Could not load dashboard data:\n" + e.getMessage());
        }
    }

    private String navStyle() {
        return "-fx-background-color: transparent; -fx-text-fill: #CBD5E1;"
                + "-fx-font-size: 13px; -fx-padding: 11 10 11 10;"
                + "-fx-background-radius: 8; -fx-cursor: hand;";
    }

    private String activeNavStyle() {
        return "-fx-background-color: #263449; -fx-text-fill: white;"
                + "-fx-font-size: 13px; -fx-font-weight: bold;"
                + "-fx-padding: 11 10 11 10; -fx-background-radius: 8;"
                + "-fx-cursor: hand;";
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
