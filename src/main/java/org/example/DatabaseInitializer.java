package org.example;

import com.github.javafaker.Faker;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Locale;

public class DatabaseInitializer {
  public static void main(String[] args) {
    // База даних буде збережена у файлі database.db в корені проєкту
    String url = "jdbc:sqlite:database.db";

    try (Connection conn = DriverManager.getConnection(url);
        Statement stmt = conn.createStatement()) {

      // 1. Створення таблиці із 7 атрибутами
      String createTableSQL =
          "CREATE TABLE IF NOT EXISTS employees ("
              + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
              + "first_name TEXT NOT NULL,"
              + "last_name TEXT NOT NULL,"
              + "email TEXT NOT NULL,"
              + "phone TEXT,"
              + "job_title TEXT,"
              + "salary REAL)";
      stmt.execute(createTableSQL);

      // Очищаємо таблицю перед новим заповненням (щоб не дублювати)
      stmt.execute("DELETE FROM employees");

      // 2. Генерація 50 тестових записів
      Faker faker = new Faker(new Locale("uk")); // Генеруємо дані українською
      String insertSQL =
          "INSERT INTO employees (first_name, last_name, email, phone, job_title, salary) VALUES (?, ?, ?, ?, ?, ?)";

      try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
        for (int i = 0; i < 50; i++) {
          pstmt.setString(1, faker.name().firstName());
          pstmt.setString(2, faker.name().lastName());
          // Faker іноді генерує некоректні email для кирилиці, тому беремо англійську для email
          pstmt.setString(3, new Faker().internet().emailAddress());
          pstmt.setString(4, faker.phoneNumber().phoneNumber());
          pstmt.setString(5, faker.job().title());
          pstmt.setDouble(6, faker.number().randomDouble(2, 1000, 5000));

          pstmt.executeUpdate();
        }
      }
      System.out.println("Таблицю створено та успішно заповнено 50 записами!");

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
