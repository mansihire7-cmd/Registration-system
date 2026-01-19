package com.company.ui;

import com.company.dao.StudentDAO;
import com.company.model.Student;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class UpdateStudentDialog extends JDialog {

    private JTextField nameField, emailField, ageField;
    private JComboBox<String> courseBox;
    private JRadioButton male, female, other;

    public UpdateStudentDialog(JFrame parent,
                               Student s,
                               Map<String, Integer> courseMap,
                               StudentDAO dao) {

        super(parent, "Update Student", true);
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = addField("Name", s.getName(), gbc, 0);
        emailField = addField("Email", s.getEmail(), gbc, 1);
        ageField = addField("Age", String.valueOf(s.getAge()), gbc, 2);

        // Gender
        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Gender"), gbc);

        gbc.gridx = 1;
        JPanel gPanel = new JPanel();
        male = new JRadioButton("Male");
        female = new JRadioButton("Female");
        other = new JRadioButton("Other");

        ButtonGroup bg = new ButtonGroup();
        bg.add(male); bg.add(female); bg.add(other);

        if (s.getGender().equals("Male")) male.setSelected(true);
        else if (s.getGender().equals("Female")) female.setSelected(true);
        else other.setSelected(true);

        gPanel.add(male); gPanel.add(female); gPanel.add(other);
        add(gPanel, gbc);

        // Course
        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Course"), gbc);

        gbc.gridx = 1;
        courseBox = new JComboBox<>();
        for (String c : courseMap.keySet()) {
            courseBox.addItem(c);
        }
        courseBox.setSelectedItem(s.getCourseName());
        add(courseBox, gbc);

        JButton saveBtn = new JButton("Update");
        gbc.gridx = 1; gbc.gridy = 5;
        add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {

            s.setName(nameField.getText());
            s.setEmail(emailField.getText());
            s.setAge(Integer.parseInt(ageField.getText()));
            s.setCourseId(courseMap.get(courseBox.getSelectedItem()));

            String gender =
                    male.isSelected() ? "Male" :
                            female.isSelected() ? "Female" : "Other";
            s.setGender(gender);

            dao.updateStudent(s);
            dispose();
        });

        setVisible(true);
    }

    private JTextField addField(String label, String value,
                                GridBagConstraints gbc, int y) {

        gbc.gridx = 0; gbc.gridy = y;
        add(new JLabel(label), gbc);

        gbc.gridx = 1;
        JTextField tf = new JTextField(value, 15);
        add(tf, gbc);
        return tf;
    }
}
