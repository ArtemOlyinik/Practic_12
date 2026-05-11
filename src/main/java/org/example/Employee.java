package org.example;

public class Employee {
  private int id;
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
  private String jobTitle;
  private double salary;
  private String avatarUrl; // Нове поле для картинки

  public Employee(
      int id,
      String firstName,
      String lastName,
      String email,
      String phone,
      String jobTitle,
      double salary,
      String avatarUrl) {
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.phone = phone;
    this.jobTitle = jobTitle;
    this.salary = salary;
    this.avatarUrl = avatarUrl;
  }

  public int getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getJobTitle() {
    return jobTitle;
  }

  public double getSalary() {
    return salary;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }
}
