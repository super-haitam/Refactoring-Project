package coffeeshop.view;

import coffeeshop.controller.AppController;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

/**
 * View for dashboard.fxml (admin only): order count, revenue, number of employees,
 * date and time. The numbers come from AppController; the two charts keep the original's
 * sample data, since the database has no per-product sales to draw them from.
 */
public class DashboardView {

    private final AppController app;

    @FXML
    private Label showtodaysOrder;
    @FXML
    private Label showTodaysRevenue;
    @FXML
    private Label numberOfEmployee;
    @FXML
    private Label date;
    @FXML
    private Label time;
    @FXML
    private BarChart<String, Number> WeeklyRevenueStaticsGraph;
    @FXML
    private PieChart pieChart;

    public DashboardView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        Clock.start(date, time);
        showSampleCharts();
        app.loadDashboard(this);
    }

    public void showStatistics(int orders, int revenue, int employees) {
        showtodaysOrder.setText(String.valueOf(orders));
        showTodaysRevenue.setText("BDT " + revenue);
        numberOfEmployee.setText(String.valueOf(employees));
    }

    public void showError(String message) {
        showtodaysOrder.setText("-");
        showTodaysRevenue.setText(message);
        numberOfEmployee.setText("-");
    }

    private void showSampleCharts() {
        XYChart.Series<String, Number> coffee = new XYChart.Series<>();
        coffee.setName("Coffee");
        coffee.getData().add(new XYChart.Data<>("Cappuchino", 1000));
        coffee.getData().add(new XYChart.Data<>("Latte", 2000));
        coffee.getData().add(new XYChart.Data<>("Mocha", 400));
        coffee.getData().add(new XYChart.Data<>("Cocoa", 6000));
        coffee.getData().add(new XYChart.Data<>("Espresso", 2000));
        coffee.getData().add(new XYChart.Data<>("Glace", 300));
        WeeklyRevenueStaticsGraph.getData().add(coffee);

        pieChart.getData().setAll(
                new PieChart.Data("Coffee", 55),
                new PieChart.Data("Cold Drinks", 10),
                new PieChart.Data("Snacks", 20),
                new PieChart.Data("Tea", 15));
    }
}