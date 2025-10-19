import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.util.regex.*;

public class StudentRegistrationForm extends JFrame {

    private JTextField firstNameField, lastNameField, emailField, confirmEmailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> yearCombo, monthCombo, dayCombo;
    private JRadioButton maleButton, femaleButton;
    private ButtonGroup genderGroup, departmentGroup;
    private JTextArea displayArea;
    private JRadioButton[] deptButtons;
    private JButton submitButton, cancelButton;

    private static final String[] departments = {
        "Civil",
        "Computer Science and Engineering",
        "Electrical",
        "Electronics and Communication",
        "Mechanical"
    };

    public StudentRegistrationForm() {
        setTitle("New Student Registration Form");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("New Student Registration Form", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.BLACK);
        title.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Main panel for inputs
        JPanel mainPanel = new JPanel(new GridLayout(10, 2, 5, 5));
        mainPanel.setBackground(new Color(200, 220, 255)); // Light blue
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Fields
        firstNameField = createTextField(mainPanel, "Student First Name");
        lastNameField = createTextField(mainPanel, "Student Last Name");
        emailField = createTextField(mainPanel, "Email Address");
        confirmEmailField = createTextField(mainPanel, "Confirm Email Address");

        passwordField = createPasswordField(mainPanel, "Password");
        confirmPasswordField = createPasswordField(mainPanel, "Confirm Password");

        // DOB
        mainPanel.add(createLabel("Date of Birth"));

        JPanel dobPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dobPanel.setBackground(new Color(200, 220, 255));
        yearCombo = new JComboBox<>();
        monthCombo = new JComboBox<>();
        dayCombo = new JComboBox<>();
        dobPanel.add(yearCombo);
        dobPanel.add(monthCombo);
        dobPanel.add(dayCombo);
        mainPanel.add(dobPanel);

        for (int i = LocalDate.now().getYear(); i >= 1965; i--) {
            yearCombo.addItem(String.valueOf(i));
        }

        String[] months = new String[]{"January","February","March","April","May","June","July","August","September","October","November","December"};
        for (String m : months) monthCombo.addItem(m);

        updateDays();
        yearCombo.addActionListener(e -> updateDays());
        monthCombo.addActionListener(e -> updateDays());

        // Gender
        mainPanel.add(createLabel("Gender"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.setBackground(new Color(200, 220, 255));
        maleButton = new JRadioButton("Male");
        femaleButton = new JRadioButton("Female");
        setRadioButtonStyle(maleButton);
        setRadioButtonStyle(femaleButton);
        genderGroup = new ButtonGroup();
        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);
        genderPanel.add(maleButton);
        genderPanel.add(femaleButton);
        mainPanel.add(genderPanel);

        // Department (with spacing)
        mainPanel.add(createLabel("Department"));
        JPanel deptPanel = new JPanel();
        deptPanel.setLayout(new BoxLayout(deptPanel, BoxLayout.Y_AXIS));
        deptPanel.setBackground(new Color(200, 220, 255));
        departmentGroup = new ButtonGroup();
        deptButtons = new JRadioButton[departments.length];

        for (int i = 0; i < departments.length; i++) {
            deptButtons[i] = new JRadioButton(departments[i]);
            setRadioButtonStyle(deptButtons[i]);
            departmentGroup.add(deptButtons[i]);
            deptPanel.add(deptButtons[i]);
            deptPanel.add(Box.createVerticalStrut(5)); // Space between buttons
        }

        mainPanel.add(deptPanel);

        // Buttons
        submitButton = new JButton("Submit");
        submitButton.setBackground(Color.BLUE);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);

        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        // Output Panel
        displayArea = new JTextArea(20, 40);
        displayArea.setEditable(false);
        displayArea.setBackground(Color.WHITE);
        displayArea.setForeground(Color.BLACK);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); // Larger font for clarity

        JScrollPane scrollPane = new JScrollPane(displayArea);
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        JLabel outputLabel = new JLabel("Your Data is Below:");
        outputLabel.setForeground(Color.BLACK);
        rightPanel.add(outputLabel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        // Use JSplitPane to split form and output
        JPanel formWithButtons = new JPanel(new BorderLayout());
        formWithButtons.add(mainPanel, BorderLayout.CENTER);
        formWithButtons.add(buttonPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formWithButtons, rightPanel);
        splitPane.setDividerLocation(380); // ~40% width for form
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);

        submitButton.addActionListener(e -> handleSubmit());
        cancelButton.addActionListener(e -> resetForm());

        setVisible(true);
    }

    private JTextField createTextField(JPanel panel, String label) {
        panel.add(createLabel(label));
        JTextField field = new JTextField();
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        panel.add(field);
        return field;
    }

    private JPasswordField createPasswordField(JPanel panel, String label) {
        panel.add(createLabel(label));
        JPasswordField field = new JPasswordField();
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        panel.add(field);
        return field;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.BLACK);
        return label;
    }

    private void setRadioButtonStyle(JRadioButton button) {
        button.setBackground(new Color(200, 220, 255));
        button.setForeground(Color.BLACK);
    }

    private void updateDays() {
        int year = Integer.parseInt((String) yearCombo.getSelectedItem());
        int month = monthCombo.getSelectedIndex() + 1;
        int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
        dayCombo.removeAllItems();
        for (int i = 1; i <= daysInMonth; i++) {
            dayCombo.addItem(String.valueOf(i));
        }
    }

    private void resetForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        confirmEmailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        yearCombo.setSelectedIndex(0);
        monthCombo.setSelectedIndex(0);
        updateDays();
        dayCombo.setSelectedIndex(0);
        genderGroup.clearSelection();
        departmentGroup.clearSelection();
        displayArea.setText("");
    }

    private void handleSubmit() {
        String fname = firstNameField.getText().trim();
        String lname = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String confirmEmail = confirmEmailField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        String confirmPass = new String(confirmPasswordField.getPassword()).trim();
        String year = (String) yearCombo.getSelectedItem();
        String month = String.format("%02d", monthCombo.getSelectedIndex() + 1);
        String day = (String) dayCombo.getSelectedItem();

        String dob = year + "-" + month + "-" + String.format("%02d", Integer.parseInt(day));
        LocalDate birthDate = LocalDate.of(Integer.parseInt(year), monthCombo.getSelectedIndex() + 1, Integer.parseInt(day));
        int age = Period.between(birthDate, LocalDate.now()).getYears();

        String gender = maleButton.isSelected() ? "M" : femaleButton.isSelected() ? "F" : "";
        String dept = null;
        for (JRadioButton b : deptButtons) {
            if (b.isSelected()) {
                dept = b.getText();
                break;
            }
        }

        StringBuilder errors = new StringBuilder();

        if (fname.isEmpty() || lname.isEmpty() || email.isEmpty() || confirmEmail.isEmpty()
                || pass.isEmpty() || confirmPass.isEmpty() || gender.isEmpty() || dept == null) {
            errors.append("All fields are required.\n");
        }

        if (!email.equals(confirmEmail) || !isValidEmail(email)) {
            errors.append("Emails must match and be valid.\n");
        }

        if (!pass.equals(confirmPass) || !isValidPassword(pass)) {
            errors.append("Passwords must match, 8-20 chars, and contain letters and digits.\n");
        }

        if (age < 16 || age > 60) {
            errors.append("Age must be between 16 and 60.\n");
        }

        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this, errors.toString(), "Validation Errors", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = generateStudentID(Integer.parseInt(year));
        String formatted = String.format("ID: %s | %s %s | %s | %s | %s | %s", id, fname, lname, gender, dept, dob, email);
        displayArea.append(formatted + "\n");
        saveToCSV(id, fname, lname, gender, dept, dob, email);
        JOptionPane.showMessageDialog(this, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean isValidEmail(String email) {
        return Pattern.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", email);
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 8 && password.length() <= 20 &&
                password.matches(".*[A-Za-z].*") && password.matches(".*\\d.*");
    }

    private String generateStudentID(int year) {
        String file = "students.csv";
        int count = 1;

        try {
            File csv = new File(file);
            if (csv.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(csv));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith(String.valueOf(year))) {
                        count++;
                    }
                }
                reader.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return String.format("%d-%05d", year, count);
    }

    private void saveToCSV(String id, String fname, String lname, String gender, String dept, String dob, String email) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("students.csv", true))) {
            writer.write(String.join(",", id, fname, lname, gender, dept, dob, email));
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentRegistrationForm::new);
    }
}
