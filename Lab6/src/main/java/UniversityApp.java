import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class UniversityApp extends Application {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=university;encrypt=true;trustServerCertificate=true;integratedSecurity=true;";

    private Connection conn;
    private StudentDAO studentDAO;
    private CourseDAO courseDAO;
    private EnrollmentDAO enrollmentDAO;

    private final ObservableList<Student> studentsData = FXCollections.observableArrayList();
    private final ObservableList<Course> coursesData = FXCollections.observableArrayList();
    private final ObservableList<EnrollmentReportRow> reportData = FXCollections.observableArrayList();

    private TableView<Student> studentTable;
    private TableView<Course> courseTable;
    private TableView<EnrollmentReportRow> reportTable;

    private TextField nameField;
    private TextField ageField;
    private TextField groupField;
    private Label statusLabel;

    public static class EnrollmentReportRow {
        private final String studentName;
        private final String courseTitle;

        public EnrollmentReportRow(String studentName, String courseTitle) {
            this.studentName = studentName;
            this.courseTitle = courseTitle;
        }

        public String getStudentName() {
            return studentName;
        }

        public String getCourseTitle() {
            return courseTitle;
        }
    }

    @Override
    public void start(Stage stage) {
        try {
            conn = DriverManager.getConnection(URL);
            studentDAO = new StudentDAO(conn);
            courseDAO = new CourseDAO(conn);
            enrollmentDAO = new EnrollmentDAO(conn);
        } catch (SQLException e) {
            showAlert("Ошибка подключения к БД", e.getMessage());
            return;
        }

        stage.setTitle("Университет — БД (JDBC + JavaFX)");

        studentTable = buildStudentTable();
        courseTable = buildCourseTable();
        reportTable = buildReportTable();

        // Подстановка выбранного студента в поля ввода для редактирования
        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                ageField.setText(String.valueOf(selected.getAge()));
                groupField.setText(selected.getGroupName());
            }
        });

        nameField = new TextField();
        nameField.setPromptText("Имя студента");

        ageField = new TextField();
        ageField.setPromptText("Возраст");
        ageField.setPrefWidth(80);

        groupField = new TextField();
        groupField.setPromptText("Группа");
        groupField.setPrefWidth(100);

        Button addBtn = new Button("Добавить студента");
        addBtn.setOnAction(e -> handleAddStudent());

        Button updateBtn = new Button("Сохранить изменения");
        updateBtn.setOnAction(e -> handleUpdateStudent());

        Button enrollBtn = new Button("Записать на курс");
        enrollBtn.setOnAction(e -> handleEnroll());

        Button unenrollBtn = new Button("Удалить с курса");
        unenrollBtn.setOnAction(e -> handleUnenroll());

        Button refreshBtn = new Button("Обновить");
        refreshBtn.setOnAction(e -> refreshAll());

        HBox studentForm = new HBox(8, nameField, ageField, groupField, addBtn, updateBtn);
        studentForm.setPadding(new Insets(8));

        HBox enrollmentActions = new HBox(8, enrollBtn, unenrollBtn, refreshBtn);
        enrollmentActions.setPadding(new Insets(8));

        VBox studentsBox = new VBox(5, new Label("Студенты"), studentTable);
        VBox coursesBox = new VBox(5, new Label("Курсы"), courseTable);
        HBox topTables = new HBox(12, studentsBox, coursesBox);
        HBox.setHgrow(studentsBox, Priority.ALWAYS);
        HBox.setHgrow(coursesBox, Priority.ALWAYS);

        VBox reportBox = new VBox(5, new Label("Отчёт: Имя студента — Курс"), reportTable);
        VBox.setVgrow(reportTable, Priority.ALWAYS);

        statusLabel = new Label("Подключено к базе university");
        statusLabel.setPadding(new Insets(4, 8, 4, 8));

        VBox root = new VBox(10, topTables, studentForm, enrollmentActions, reportBox, statusLabel);
        root.setPadding(new Insets(12));
        VBox.setVgrow(topTables, Priority.ALWAYS);

        refreshAll();

        Scene scene = new Scene(root, 900, 620);
        stage.setScene(scene);
        stage.show();
    }

    private TableView<Student> buildStudentTable() {
        TableView<Student> table = new TableView<>(studentsData);

        TableColumn<Student, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        idCol.setPrefWidth(50);

        TableColumn<Student, String> nameCol = new TableColumn<>("Имя");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<Student, Integer> ageCol = new TableColumn<>("Возраст");
        ageCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAge()).asObject());
        ageCol.setPrefWidth(70);

        TableColumn<Student, String> groupCol = new TableColumn<>("Группа");
        groupCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGroupName()));
        groupCol.setPrefWidth(90);

        table.getColumns().addAll(idCol, nameCol, ageCol, groupCol);
        return table;
    }

    private TableView<Course> buildCourseTable() {
        TableView<Course> table = new TableView<>(coursesData);

        TableColumn<Course, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        idCol.setPrefWidth(50);

        TableColumn<Course, String> titleCol = new TableColumn<>("Курс");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(230);

        TableColumn<Course, Integer> creditsCol = new TableColumn<>("Кредиты");
        creditsCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCredits()).asObject());
        creditsCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, titleCol, creditsCol);
        return table;
    }

    private TableView<EnrollmentReportRow> buildReportTable() {
        TableView<EnrollmentReportRow> table = new TableView<>(reportData);

        TableColumn<EnrollmentReportRow, String> studentCol = new TableColumn<>("Имя студента");
        studentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        studentCol.setPrefWidth(260);

        TableColumn<EnrollmentReportRow, String> courseCol = new TableColumn<>("Курс");
        courseCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseTitle()));
        courseCol.setPrefWidth(320);

        table.getColumns().addAll(studentCol, courseCol);
        return table;
    }

    private void handleAddStudent() {
        String name = nameField.getText().trim();
        String group = groupField.getText().trim();
        if (name.isEmpty() || group.isEmpty()) {
            showAlert("Проверка ввода", "Заполните имя и группу студента.");
            return;
        }
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            Student s = new Student(name, age, group);
            studentDAO.insert(s);
            nameField.clear();
            ageField.clear();
            groupField.clear();
            refreshAll();
            statusLabel.setText("Добавлен студент: " + name);
        } catch (NumberFormatException ex) {
            showAlert("Ошибка ввода", "Возраст должен быть целым числом.");
        } catch (SQLException ex) {
            showAlert("Ошибка БД", ex.getMessage());
        }
    }

    private void handleUpdateStudent() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выбор записи", "Выберите студента в таблице сверху.");
            return;
        }
        String name = nameField.getText().trim();
        String group = groupField.getText().trim();
        if (name.isEmpty() || group.isEmpty()) {
            showAlert("Проверка ввода", "Имя и группа не должны быть пустыми.");
            return;
        }
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            selected.setName(name);
            selected.setAge(age);
            selected.setGroupName(group);
            studentDAO.update(selected);
            refreshAll();
            statusLabel.setText("Обновлён студент ID=" + selected.getId());
        } catch (NumberFormatException ex) {
            showAlert("Ошибка ввода", "Возраст должен быть целым числом.");
        } catch (SQLException ex) {
            showAlert("Ошибка БД", ex.getMessage());
        }
    }

    private void handleEnroll() {
        Student student = studentTable.getSelectionModel().getSelectedItem();
        Course course = courseTable.getSelectionModel().getSelectedItem();
        if (student == null || course == null) {
            showAlert("Выбор записи", "Выберите студента и курс для записи.");
            return;
        }
        try {
            enrollmentDAO.enrollStudent(student.getId(), course.getId());
            refreshAll();
            statusLabel.setText("Студент «" + student.getName() + "» записан на курс «" + course.getTitle() + "»");
        } catch (SQLException ex) {
            showAlert("Ошибка БД", ex.getMessage());
        }
    }

    private void handleUnenroll() {
        Student student = studentTable.getSelectionModel().getSelectedItem();
        Course course = courseTable.getSelectionModel().getSelectedItem();
        if (student == null || course == null) {
            showAlert("Выбор записи", "Выберите студента и курс для удаления записи.");
            return;
        }
        try {
            enrollmentDAO.removeEnrollment(student.getId(), course.getId());
            refreshAll();
            statusLabel.setText("Запись студента «" + student.getName() + "» с курса «" + course.getTitle() + "» удалена");
        } catch (SQLException ex) {
            showAlert("Ошибка БД", ex.getMessage());
        }
    }

    private void refreshAll() {
        try {
            studentsData.setAll(studentDAO.getAll());
            coursesData.setAll(courseDAO.getAll());

            reportData.clear();
            for (String line : enrollmentDAO.getStudentCourseReport()) {
                String[] parts = line.split(" — ", 2);
                if (parts.length == 2) {
                    reportData.add(new EnrollmentReportRow(parts[0], parts[1]));
                }
            }
            statusLabel.setText("Данные обновлены из БД");
        } catch (SQLException e) {
            showAlert("Ошибка чтения из БД", e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}