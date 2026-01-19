package com.company.dao;

import com.company.model.Student;
import com.company.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ================= INSERT STUDENT =================
    public boolean saveStudent(Student s) {

        String sql = """
            INSERT INTO students (prn, name, email, age, gender, course_id, status)
            VALUES (?,?, ?, ?, ?, ?, 'ACTIVE')
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, s.getPrn());
            ps.setString(2, s.getName());
            ps.setString(3, s.getEmail());
            ps.setInt(4, s.getAge());
            ps.setString(5, s.getGender());
            ps.setInt(6, s.getCourseId());

            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            // duplicate email
            System.out.println("Duplicate PRN or Email");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= UPDATE STUDENT =================
    public boolean updateStudent(Student s) {

        String sql = """
        UPDATE students
        SET name = ?,
            email = ?,
            age = ?,
            gender = ?,
            course_id = ?
        WHERE id = ?
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setInt(3, s.getAge());
            ps.setString(4, s.getGender());
            ps.setInt(5, s.getCourseId());
            ps.setInt(6, s.getId());

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    // ================= FETCH ALL ACTIVE STUDENTS =================
    public List<Student> getStudents() {

        List<Student> list = new ArrayList<>();

        String sql = """
            SELECT s.id,
                   s.prn,
                   s.name,
                   s.email,
                   s.age,
                   s.gender,
                   c.course_name
            FROM students s
            JOIN courses c ON s.course_id = c.course_id
            WHERE s.status = 'ACTIVE'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getInt("prn"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("course_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ================= FETCH STUDENTS BY COURSE =================
    public List<Student> getStudentsByCourseId(Integer courseId) {

        List<Student> list = new ArrayList<>();

        String sql = (courseId == null)
                ? """
                  SELECT s.id,
                         s.prn,
                         s.name,
                         s.email,
                         s.age,
                         s.gender,
                         c.course_name
                  FROM students s
                  JOIN courses c ON s.course_id = c.course_id
                  WHERE s.status = 'ACTIVE'
                  """
                : """
                  SELECT s.id,
                         s.prn,
                         s.name,
                         s.email,
                         s.age,
                         s.gender,
                         c.course_name
                  FROM students s
                  JOIN courses c ON s.course_id = c.course_id
                  WHERE s.status = 'ACTIVE'
                    AND s.course_id = ?
                  """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (courseId != null) {
                ps.setInt(1, courseId);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getInt("prn"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("course_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ================= SOFT DELETE STUDENT =================
    public void deleteStudent(int id) {

        String sql = "UPDATE students SET status = 'INACTIVE' WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Student> searchStudents(String keyword) {

        List<Student> list = new ArrayList<>();

        String sql = """
        SELECT s.id,s.prn, s.name, s.email, s.age, s.gender, c.course_name
        FROM students s
        JOIN courses c ON s.course_id = c.course_id
        WHERE s.status='ACTIVE'
        AND (s.name LIKE ? OR s.email LIKE ?)
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getInt("prn"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("course_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ================= CHECK PRN EXISTS =================
    public boolean isPrnExists(int prn) {

        String sql = "SELECT 1 FROM students WHERE prn = ? AND status='ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, prn);
            ResultSet rs = ps.executeQuery();

            return rs.next(); // true if exists

        } catch (Exception e) {
            e.printStackTrace();
            return true; // safe side
        }
    }



}
