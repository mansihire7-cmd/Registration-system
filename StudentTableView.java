package com.company.ui;

import com.company.dao.CourseDAO;
import com.company.dao.StudentDAO;
import com.company.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentTableView extends JFrame {

    private JTable table;
    private JLabel countLabel;
    private JComboBox<String> courseFilter;
    private JTextField searchField;
    private Map<String, Integer> courseMap = new HashMap<>();
    private StudentDAO dao = new StudentDAO();

    public StudentTableView() {

        setTitle("View Students");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(topPanel(), BorderLayout.NORTH);
        add(tablePanel(), BorderLayout.CENTER);
        add(bottomPanel(), BorderLayout.SOUTH);

        loadTable(null);
        setVisible(true);
    }

    private JPanel topPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");

        courseFilter = new JComboBox<>();
        loadCourses();

        JButton filterBtn = new JButton("Filter");

        searchBtn.addActionListener(e -> search());
        filterBtn.addActionListener(e -> filter());

        panel.add(new JLabel("Search (Name/Email):"));
        panel.add(searchField);
        panel.add(searchBtn);

        panel.add(Box.createHorizontalStrut(20));

        panel.add(new JLabel("Course:"));
        panel.add(courseFilter);
        panel.add(filterBtn);

        return panel;
    }


    private void loadCourses() {

        courseFilter.addItem("All");

        CourseDAO courseDAO = new CourseDAO();
        courseMap = courseDAO.getAllCourses();

        for (String courseName : courseMap.keySet()) {
            courseFilter.addItem(courseName);
        }
    }

    private void search() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadTable(null);
            return;
        }

        List<Student> students = dao.searchStudents(keyword);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (Student s : students) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getPrn(),
                    s.getName(),
                    s.getEmail(),
                    s.getAge(),
                    s.getGender(),
                    s.getCourseName()
            });
        }

        countLabel.setText("Total Students: " + students.size());
    }


    private JScrollPane tablePanel() {

        table = new JTable(new DefaultTableModel(
                new String[]{"ID","PRN","Name","Email","Age","Gender","Course"},0));

        return new JScrollPane(table);
    }

    private JPanel bottomPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        countLabel = new JLabel("Total Students: 0");

        JPanel btnPanel = new JPanel();

        JButton updateBtn = new JButton("Update Selected");
        updateBtn.addActionListener(e -> update());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> delete());

        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        panel.add(countLabel, BorderLayout.WEST);
        panel.add(btnPanel, BorderLayout.EAST);
        return panel;
    }

    private void filter() {

        String selected = courseFilter.getSelectedItem().toString();

        if (selected.equals("All")) {
            loadTable(null);
        } else {
            loadTable(courseMap.get(selected));
        }
    }

    private void loadTable(Integer courseId) {

        List<Student> students = dao.getStudentsByCourseId(courseId);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (Student s : students) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getPrn(),
                    s.getName(),
                    s.getEmail(),
                    s.getAge(),
                    s.getGender(),
                    s.getCourseName()
            });
        }

        countLabel.setText("Total Students: " + students.size());
    }

    private void update() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student to update");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to update this student?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) return;

        int id = (int) table.getValueAt(row, 0);
        int prn = (int) table.getValueAt(row, 1);
        String name = table.getValueAt(row, 2).toString();
        String email = table.getValueAt(row, 3).toString();
        int age = Integer.parseInt(table.getValueAt(row, 4).toString());
        String gender = table.getValueAt(row, 5).toString();
        String courseName = table.getValueAt(row, 6).toString();

        int courseId = courseMap.get(courseName);

        Student s = new Student(
                prn,
                name,
                email,
                age,
                gender,
                courseId
        );

        s.setId(id); // IMPORTANT

        new UpdateStudentDialog(this, s, courseMap, dao);
        loadTable(null);
    }



    private void delete() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student to delete");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            int id = (int) table.getValueAt(row, 0);
            dao.deleteStudent(id);
            loadTable(null);

            JOptionPane.showMessageDialog(this,
                    "Student deleted successfully");
        }
    }



}
