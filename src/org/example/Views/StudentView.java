package org.example.Views;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.example.Models.Student;
import org.example.Repositories.StudentRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentView {

    private final StudentRepository repository =
            new StudentRepository();

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();
    private TextField studentIdField;
    private TextField studentNameField;
    private TextField courseNameField;
    private TextField courseCodeField;
    private TextField semesterField;
    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;
    private Button searchButton;
    private Button showAllButton;

    private TextField searchField;
    private TableView<Student> tableView;
    private Label statusLabel;

    public void show(Stage stage) {
        BorderPane root = new BorderPane();

        root.setTop(createHeader());
        root.setCenter(createContent());
        root.setBottom(createFooter());

        Scene scene = new Scene(root, 1200, 600);

        stage.setTitle("Student Management System");
        stage.setScene(scene);

        stage.setOnCloseRequest(e -> executor.shutdown());

        stage.show();

        loadStudents();
    }

    private VBox createHeader() {
        Label title = new Label("Student Management System");
        Label subtitle = new Label(
                "Student Registration and Records Management"
        );

        title.setStyle("-fx-font-weight: bold; -fx-font-size: 24px;");
        subtitle.setStyle("-fx-font-size: 14px;");

        VBox header = new VBox(10, title, subtitle);
        header.setPadding(new Insets(25));
        header.setAlignment(Pos.TOP_LEFT);

        return header;
    }

    private HBox createContent() {
        VBox studentForm = createStudentForm();
        VBox studentRecords = createStudentRecords();

        HBox content = new HBox(20, studentForm, studentRecords);
        content.setPadding(new Insets(15));

        HBox.setHgrow(studentRecords, Priority.ALWAYS);

        return content;
    }

    private VBox createStudentForm() {
        VBox formSection = new VBox(15);

        Label sectionTitle = new Label("Student Details");
        sectionTitle.setStyle("-fx-font-weight: bold;");

        GridPane fieldsGrid = new GridPane();

        studentNameField = new TextField();
        fieldsGrid.add(new Label("Student Name:"), 0, 1);
        fieldsGrid.add(studentNameField, 1, 1);

        studentIdField = new TextField();
        fieldsGrid.add(new Label("Student ID:"), 0, 2);
        fieldsGrid.add(studentIdField, 1, 2);

        courseNameField = new TextField();
        fieldsGrid.add(new Label("Course Name:"), 0, 3);
        fieldsGrid.add(courseNameField, 1, 3);

        courseCodeField = new TextField();
        fieldsGrid.add(new Label("Course Code:"), 0, 4);
        fieldsGrid.add(courseCodeField, 1, 4);

        semesterField = new TextField();

        semesterField.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getControlNewText().matches("[0-9]*")) {
                return change;
            }
            return null;
        }));

        fieldsGrid.add(new Label("Semester:"), 0, 5);
        fieldsGrid.add(semesterField, 1, 5);

        fieldsGrid.setHgap(10);
        fieldsGrid.setVgap(12);

        addButton = new Button("Add Student");
        addButton.setOnAction(e -> handleAddStudent());

        updateButton = new Button("Update");
        updateButton.setOnAction(e -> handleUpdateStudent());

        deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> handleDeleteStudent());

        clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        HBox firstRow = new HBox(10, addButton, updateButton);
        HBox secondRow = new HBox(10, deleteButton, clearButton);

        addButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(addButton, Priority.ALWAYS);
        HBox.setHgrow(updateButton, Priority.ALWAYS);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);
        HBox.setHgrow(clearButton, Priority.ALWAYS);

        formSection.getChildren().addAll(
                sectionTitle,
                fieldsGrid,
                firstRow,
                secondRow
        );

        return formSection;
    }

    private VBox createStudentRecords() {
        Label sectionTitle = new Label("Student Records");
        sectionTitle.setStyle("-fx-font-weight: bold;");

        searchField = new TextField();
        searchField.setPromptText("Search by name or ID");

        searchButton = new Button("Search");
        searchButton.setOnAction(e -> handleSearchStudents());

        showAllButton = new Button("Show All");
        showAllButton.setOnAction(e -> loadStudents());

        HBox searchBar = new HBox(
                10, searchField, searchButton, showAllButton
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);

        tableView = createTable();

        VBox records = new VBox(
                15, sectionTitle, searchBar, tableView
        );

        VBox.setVgrow(tableView, Priority.ALWAYS);

        return records;
    }

    private TableView<Student> createTable() {
        TableView<Student> table = new TableView<>();
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        TableColumn<Student, Integer> registrationIdColumn =
                new TableColumn<>("Reg. ID");
        registrationIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationId")
        );

        TableColumn<Student, String> studentIdColumn =
                new TableColumn<>("Student ID");
        studentIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("studentId")
        );

        TableColumn<Student, String> studentNameColumn =
                new TableColumn<>("Student Name");
        studentNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("studentName")
        );

        TableColumn<Student, String> courseCodeColumn =
                new TableColumn<>("Course Code");
        courseCodeColumn.setCellValueFactory(
                new PropertyValueFactory<>("courseCode")
        );

        TableColumn<Student, String> courseNameColumn =
                new TableColumn<>("Course Name");
        courseNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("courseName")
        );

        TableColumn<Student, String> semesterColumn =
                new TableColumn<>("Semester");
        semesterColumn.setCellValueFactory(
                new PropertyValueFactory<>("semester")
        );

        TableColumn<Student, LocalDateTime> registrationDateColumn =
                new TableColumn<>("Registration Date");
        registrationDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("registrationDate")
        );
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        registrationDateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);

                setText(empty || item == null
                        ? null
                        : item.format(formatter));
            }
        });

        table.getColumns().addAll(
                registrationIdColumn,
                studentIdColumn,
                studentNameColumn,
                courseCodeColumn,
                courseNameColumn,
                semesterColumn,
                registrationDateColumn
        );

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        fillForm(newValue);
                    }
                });

        return table;
    }

    private HBox createFooter() {
        statusLabel = new Label("Ready");

        HBox footer = new HBox(statusLabel);
        footer.setPadding(new Insets(15));

        return footer;
    }

    private boolean validateForm() {
        if (studentIdField.getText().isBlank()
                || studentNameField.getText().isBlank()
                || courseCodeField.getText().isBlank()
                || courseNameField.getText().isBlank()
                || semesterField.getText().isBlank()) {

            statusLabel.setText("All fields are required");
            return false;
        }

        return true;
    }

    private void fillForm(Student student) {
        studentIdField.setText(student.getStudentId());
        studentNameField.setText(student.getStudentName());
        courseCodeField.setText(student.getCourseCode());
        courseNameField.setText(student.getCourseName());
        semesterField.setText(student.getSemester());
    }

    private void clearForm() {
        studentIdField.clear();
        studentNameField.clear();
        courseCodeField.clear();
        courseNameField.clear();
        semesterField.clear();

        tableView.getSelectionModel().clearSelection();
    }

    private void loadStudents() {
        if (executor.isShutdown()) {
            return;
        }

        Task<List<Student>> task = new Task<>() {
            @Override
            protected List<Student> call() throws Exception {
                return repository.getAllStudents();
            }
        };

        task.setOnSucceeded(e -> {
            tableView.getItems().setAll(task.getValue());
            setBusy(false);
        });

        task.setOnFailed(e -> {
            statusLabel.setText(
                    task.getException().getMessage()
            );
        });

        executor.execute(task);
    }

    private void handleAddStudent() {
        if (!validateForm()) {
            return;
        }

        Student student = new Student(
                studentIdField.getText().trim(),
                studentNameField.getText().trim(),
                courseCodeField.getText().trim(),
                courseNameField.getText().trim(),
                semesterField.getText().trim()
        );

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                repository.addStudent(student);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            statusLabel.setText("Student added successfully");
            clearForm();
            loadStudents();
        });

        task.setOnFailed(e -> {
            statusLabel.setText(
                    task.getException().getMessage()
            );
            setBusy(false);
        });
        setBusy(true);
        executor.execute(task);
    }

    private void handleUpdateStudent() {
        Student selected =
                tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Select a student first");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Student student = new Student(
                selected.getRegistrationId(),
                studentIdField.getText().trim(),
                studentNameField.getText().trim(),
                courseCodeField.getText().trim(),
                courseNameField.getText().trim(),
                semesterField.getText().trim(),
                selected.getRegistrationDate()
        );

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return repository.updateStudent(student);
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue() > 0) {
                statusLabel.setText("Student updated successfully");
                clearForm();
                loadStudents();
            } else {
                statusLabel.setText("No rows updated");
            }
        });

        task.setOnFailed(e -> {
            statusLabel.setText(
                    task.getException().getMessage()
            );
            setBusy(false);
        });

        setBusy(true);
        executor.execute(task);
    }

    private void handleDeleteStudent() {
        Student selected =
                tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Select a student first");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Student");
        confirmation.setHeaderText("Delete selected registration?");
        confirmation.setContentText(selected.getStudentName());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return repository.deleteStudent(
                        selected.getRegistrationId()
                );
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue() > 0) {
                statusLabel.setText("Student deleted successfully");
                clearForm();
                loadStudents();
            } else {
                statusLabel.setText("Student not found");
            }
        });

        task.setOnFailed(e -> {
            statusLabel.setText(
                    task.getException().getMessage()
            );
            setBusy(false);
        });

        setBusy(true);
        executor.execute(task);
    }

    private void handleSearchStudents() {
        String keyword = searchField.getText().trim();

        if (keyword.isBlank()) {
            loadStudents();
            return;
        }

        Task<List<Student>> task = new Task<>() {
            @Override
            protected List<Student> call() throws Exception {
                return repository.searchStudents(keyword);
            }
        };

        task.setOnSucceeded(e -> {
            clearForm();
            tableView.getItems().setAll(task.getValue());

            statusLabel.setText(
                    "Records found: " + task.getValue().size()
            );
        });

        task.setOnFailed(e -> {
            statusLabel.setText(
                    task.getException().getMessage()
            );
            setBusy(false);
        });

        setBusy(true);
        executor.execute(task);
    }

    private void setBusy(boolean busy) {
        addButton.setDisable(busy);
        updateButton.setDisable(busy);
        deleteButton.setDisable(busy);
        clearButton.setDisable(busy);
        searchButton.setDisable(busy);
        showAllButton.setDisable(busy);
    }
}