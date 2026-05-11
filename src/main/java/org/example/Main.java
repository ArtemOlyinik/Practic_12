package org.example;

import atlantafx.base.theme.PrimerDark;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

  private TableView<Employee> table;
  private ProgressBar progressBar;

  @Override
  public void start(Stage stage) {
    Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

    Label titleLabel = new Label("Працівники (Асинхронне завантаження + Картинки)");
    titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

    table = new TableView<>();
    setupTableColumns();

    // Збільшуємо висоту рядка, щоб влізли картинки
    table.setFixedCellSize(80);

    progressBar = new ProgressBar(0);
    progressBar.setPrefWidth(400);

    VBox root = new VBox(15, titleLabel, progressBar, table);
    root.setPadding(new Insets(20));
    root.setAlignment(Pos.CENTER);

    Scene scene = new Scene(root, 900, 600);
    stage.setScene(scene);
    stage.setTitle("Practice 12 - Async Images (Grade 5)");
    stage.show();

    loadDataAsync();
  }

  private void setupTableColumns() {
    // Колонка для картинки
    TableColumn<Employee, String> avatarCol = new TableColumn<>("Фото");
    avatarCol.setCellValueFactory(new PropertyValueFactory<>("avatarUrl"));
    avatarCol.setCellFactory(
        col ->
            new TableCell<>() {
              private final ImageView imageView = new ImageView();

              @Override
              protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);
                if (empty || url == null) {
                  setGraphic(null);
                } else {
                  // ОСТАННІЙ ПАРАМЕТР true РОБИТЬ ЗАВАНТАЖЕННЯ АСИНХРОННИМ (у фоні)
                  Image image = new Image(url, 70, 70, true, true, true);
                  imageView.setImage(image);

                  imageView.setFitWidth(70);
                  imageView.setFitHeight(70);
                  setGraphic(imageView);
                  setAlignment(Pos.CENTER);
                }
              }
            });

    TableColumn<Employee, Integer> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

    TableColumn<Employee, String> fNameCol = new TableColumn<>("Ім'я");
    fNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

    TableColumn<Employee, String> lNameCol = new TableColumn<>("Прізвище");
    lNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

    TableColumn<Employee, String> jobCol = new TableColumn<>("Посада");
    jobCol.setCellValueFactory(new PropertyValueFactory<>("jobTitle"));

    table.getColumns().addAll(avatarCol, idCol, fNameCol, lNameCol, jobCol);
  }

  private void loadDataAsync() {
    Task<ObservableList<Employee>> loadTask =
        new Task<>() {
          @Override
          protected ObservableList<Employee> call() throws Exception {
            ObservableList<Employee> data = FXCollections.observableArrayList();
            String dbUrl = "jdbc:sqlite:database.db";

            try (Connection conn = DriverManager.getConnection(dbUrl);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM employees")) {

              int current = 0;
              int total = 50;

              while (rs.next()) {
                int id = rs.getInt("id");
                // Генеруємо унікальне посилання на картинку для кожного ID
                String imageUrl = "https://picsum.photos/seed/" + id + "/400/400";

                data.add(
                    new Employee(
                        id,
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("job_title"),
                        rs.getDouble("salary"),
                        imageUrl // Передаємо URL картинки
                        ));

                current++;
                updateProgress(current, total);
                Thread.sleep(10); // Легка затримка для демонстрації прогрес-бару
              }
            }
            return data;
          }
        };

    loadTask.setOnSucceeded(
        e -> {
          table.setItems(loadTask.getValue());
          progressBar.setVisible(false);
        });
    loadTask.setOnFailed(e -> loadTask.getException().printStackTrace());
    progressBar.progressProperty().bind(loadTask.progressProperty());

    Thread backgroundThread = new Thread(loadTask);
    backgroundThread.setDaemon(true);
    backgroundThread.start();
  }

  public static void main(String[] args) {
    launch();
  }
}
