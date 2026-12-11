package com.chuka.registration;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Handles the registration form: validate, save in the background, refresh the table. */
public class RegistrationController {

    private static final List<String> PROGRAMMES = List.of(
            "BSc. Applied Computer Science",
            "BSc. Computer Science",
            "BSc. Information Technology",
            "BSc. Software Engineering",
            "Bachelor of Business Management",
            "Bachelor of Education (Science)",
            "BSc. Agribusiness Management");

    @FXML private TextField regField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField residenceField;
    @FXML private DatePicker dobPicker;
    @FXML private HBox genderBox;
    @FXML private ToggleGroup genderGroup;
    @FXML private ComboBox<String> programmeBox;
    @FXML private ComboBox<Integer> yearBox;
    @FXML private CheckBox termsCheck;
    @FXML private Button registerButton;
    @FXML private ProgressIndicator progress;
    @FXML private Label errorsLabel;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> regCol;
    @FXML private TableColumn<Student, String> nameCol;
    @FXML private TableColumn<Student, String> programmeCol;
    @FXML private TableColumn<Student, String> yearCol;
    @FXML private TableColumn<Student, String> phoneCol;

    /** Runs once after the screen loads. */
    @FXML
    private void initialize() {
        programmeBox.setItems(FXCollections.observableArrayList(PROGRAMMES));
        yearBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6));

        // The calendar greys out future dates.
        dobPicker.setEditable(false);
        dobPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });

        regCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().regNo()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().fullName()));
        programmeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().programme()));
        yearCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().yearOfStudy())));
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().phone()));

        refreshTable();
    }

    /** Register button. */
    @FXML
    private void handleRegister() {
        clearMarks();
        statusLabel.setText("");

        Toggle selected = genderGroup.getSelectedToggle();
        String gender = selected == null ? null : ((RadioButton) selected).getText().toUpperCase();

        Map<String, String> errors = StudentValidator.validate(
                regField.getText(), nameField.getText(), emailField.getText(), phoneField.getText(),
                dobPicker.getValue(), gender, programmeBox.getValue(), yearBox.getValue(),
                termsCheck.isSelected(), LocalDate.now());

        if (!errors.isEmpty()) {
            showErrors(errors);
            return;
        }

        Student student = new Student(0,
                regField.getText().trim().toUpperCase(),
                nameField.getText().trim().replaceAll("\\s+", " "),
                emailField.getText().trim().toLowerCase(),
                phoneField.getText().replace(" ", ""),
                dobPicker.getValue(), gender, programmeBox.getValue(), yearBox.getValue(),
                residenceField.getText().trim());

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                StudentDao.insert(student);
                return null;
            }
        };
        setBusy(true);
        task.setOnSucceeded(e -> {
            setBusy(false);
            setStatus("Registered " + student.fullName() + " (" + student.regNo() + ").", false);
            clearForm();
            refreshTable();
        });
        task.setOnFailed(e -> {
            setBusy(false);
            Throwable ex = task.getException();
            if (ex instanceof SQLException sql && sql.getErrorCode() == StudentDao.DUPLICATE_KEY) {
                setStatus("That registration number or email is already registered.", true);
                regField.getStyleClass().add("invalid");
                emailField.getStyleClass().add("invalid");
            } else {
                setStatus("Could not save: " + ex.getMessage(), true);
            }
        });
        startDaemon(task, "register-student");
    }

    /** Clear button. */
    @FXML
    private void handleClear() {
        clearForm();
        clearMarks();
        statusLabel.setText("");
    }

    private void refreshTable() {
        Task<List<Student>> task = new Task<>() {
            @Override
            protected List<Student> call() throws Exception {
                return StudentDao.findAll();
            }
        };
        task.setOnSucceeded(e -> {
            studentTable.setItems(FXCollections.observableArrayList(task.getValue()));
            countLabel.setText(task.getValue().size() + " students registered");
        });
        task.setOnFailed(e -> {
            setStatus("Could not load students: " + task.getException().getMessage(), true);
        });
        startDaemon(task, "load-students");
    }

    private static void startDaemon(Task<?> task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        thread.start();
    }

    /** Shows a message in the status label at the bottom: red for an error, green for success. */
    private void setStatus(String text, boolean error) {
        statusLabel.getStyleClass().removeAll("success-text", "error-text");
        statusLabel.getStyleClass().add(error ? "error-text" : "success-text");
        statusLabel.setText(text);
    }

    private void setBusy(boolean busy) {
        progress.setVisible(busy);
        registerButton.setDisable(busy);
    }

    private void showErrors(Map<String, String> errors) {
        Map<String, Node> nodes = Map.of(
                "regNo", regField, "fullName", nameField, "email", emailField, "phone", phoneField,
                "dob", dobPicker, "gender", genderBox, "programme", programmeBox,
                "year", yearBox, "terms", termsCheck);
        StringBuilder text = new StringBuilder("Please fix:");
        errors.forEach((key, message) -> {
            nodes.get(key).getStyleClass().add("invalid");
            text.append("\n  - ").append(message);
        });
        errorsLabel.setText(text.toString());
    }

    private void clearMarks() {
        for (Node node : List.of(regField, nameField, emailField, phoneField, dobPicker,
                genderBox, programmeBox, yearBox, termsCheck)) {
            node.getStyleClass().remove("invalid");
        }
        errorsLabel.setText("");
    }

    private void clearForm() {
        regField.clear();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        residenceField.clear();
        dobPicker.setValue(null);
        genderGroup.selectToggle(null);
        programmeBox.setValue(null);
        yearBox.setValue(null);
        termsCheck.setSelected(false);
    }
}
