package com.company.ui;

import com.company.dao.CourseDAO;
import com.company.dao.StudentDAO;
import com.company.model.Student;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class StudentForm extends JFrame {

    private JTextField prnField, nameField, emailField, ageField;
    private JComboBox<String> courseBox;
    private JRadioButton maleBtn, femaleBtn, otherBtn;

    private JLabel prnErr, nameErr, emailErr, ageErr;

    private Map<String, Integer> courseMap = new HashMap<>();
    private StudentDAO dao = new StudentDAO();

    public StudentForm() {

        setTitle("Student Registration System");
        setSize(650, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createNavBar(), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);

        setVisible(true);
    }

    // ================= NAV BAR =================
    private JPanel createNavBar() {

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(0, 102, 204));
        nav.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("Student Registration System",
                SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton viewBtn = new JButton("View Students");
        viewBtn.addActionListener(e -> new StudentTableView());

        nav.add(title, BorderLayout.CENTER);
        nav.add(viewBtn, BorderLayout.EAST);

        return nav;
    }

    // ================= FORM =================
    private JPanel createForm() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,10,5,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        prnField = field(panel, "PRN", gbc, 0);
        prnErr = errorLabel(panel, gbc, 1);

        nameField = field(panel, "Name", gbc, 2);
        nameErr = errorLabel(panel, gbc, 3);

        emailField = field(panel, "Email", gbc, 4);
        emailErr = errorLabel(panel, gbc, 5);

        ageField = field(panel, "Age", gbc, 6);
        ageErr = errorLabel(panel, gbc, 7);

        // Gender
        gbc.gridx = 0; gbc.gridy = 8;
        panel.add(new JLabel("Gender"), gbc);

        gbc.gridx = 1;
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        maleBtn = new JRadioButton("Male", true);
        femaleBtn = new JRadioButton("Female");
        otherBtn = new JRadioButton("Other");

        ButtonGroup bg = new ButtonGroup();
        bg.add(maleBtn); bg.add(femaleBtn); bg.add(otherBtn);

        genderPanel.add(maleBtn);
        genderPanel.add(femaleBtn);
        genderPanel.add(otherBtn);

        panel.add(genderPanel, gbc);

        // Course
        gbc.gridx = 0; gbc.gridy = 9;
        panel.add(new JLabel("Course"), gbc);

        gbc.gridx = 1;
        courseBox = new JComboBox<>();
        loadCourses();
        panel.add(courseBox, gbc);

        JButton saveBtn = new JButton("Register Student");
        gbc.gridx = 1; gbc.gridy = 10;
        panel.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> saveStudent());

        return panel;
    }

    private JTextField field(JPanel p, String label,
                             GridBagConstraints gbc, int y) {

        gbc.gridx = 0; gbc.gridy = y;
        p.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        JTextField tf = new JTextField(15);
        p.add(tf, gbc);
        return tf;
    }

    private JLabel errorLabel(JPanel p, GridBagConstraints gbc, int y) {
        gbc.gridx = 1; gbc.gridy = y;
        JLabel lbl = new JLabel(" ");
        lbl.setForeground(Color.RED);
        p.add(lbl, gbc);
        return lbl;
    }

    private void loadCourses() {
        CourseDAO courseDAO = new CourseDAO();
        courseMap = courseDAO.getAllCourses();
        for (String course : courseMap.keySet()) {
            courseBox.addItem(course);
        }
    }

    // ================= VALIDATION + SAVE =================
    private void saveStudent() {

        clearErrors();
        boolean valid = true;

        // PRN
        if (prnField.getText().isBlank()) {
            prnErr.setText("* Required");
            error(prnField);
            valid = false;
        } else if (!prnField.getText().matches("\\d+")) {
            prnErr.setText("PRN must be number");
            error(prnField);
            valid = false;
        } else if (dao.isPrnExists(Integer.parseInt(prnField.getText()))) {
            prnErr.setText("PRN already exists");
            error(prnField);
            valid = false;
        }

        // Name
        if (nameField.getText().isBlank()) {
            nameErr.setText("* Required");
            error(nameField);
            valid = false;
        }

        // Email
        if (emailField.getText().isBlank()) {
            emailErr.setText("* Required");
            error(emailField);
            valid = false;
        } else if (!Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$",
                emailField.getText())) {
            emailErr.setText("Invalid email");
            error(emailField);
            valid = false;
        }

        // Age
        if (ageField.getText().isBlank()) {
            ageErr.setText("* Required");
            error(ageField);
            valid = false;
        } else if (!ageField.getText().matches("\\d+")) {
            ageErr.setText("Age must be number");
            error(ageField);
            valid = false;
        }

        if (!valid) return;

        String gender = maleBtn.isSelected() ? "Male" :
                femaleBtn.isSelected() ? "Female" : "Other";

        int courseId = courseMap.get(courseBox.getSelectedItem().toString());

        Student s = new Student(
                Integer.parseInt(prnField.getText()),
                nameField.getText(),
                emailField.getText(),
                Integer.parseInt(ageField.getText()),
                gender,
                courseId
        );

        dao.saveStudent(s);
        JOptionPane.showMessageDialog(this, "Student Registered Successfully!");
        clear();
    }

    private void error(JTextField f) {
        f.setBorder(BorderFactory.createLineBorder(Color.RED,2));
    }

    private void clearErrors() {
        prnErr.setText(" ");
        nameErr.setText(" ");
        emailErr.setText(" ");
        ageErr.setText(" ");
    }

    private void clear() {
        prnField.setText("");
        nameField.setText("");
        emailField.setText("");
        ageField.setText("");
        maleBtn.setSelected(true);
        courseBox.setSelectedIndex(0);
    }
}
