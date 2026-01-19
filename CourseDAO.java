package com.company.dao;

import com.company.util.DBConnection;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class CourseDAO {

    public Map<String, Integer> getAllCourses() {
        Map<String, Integer> map = new HashMap<>();

        String sql = "SELECT course_id, course_name FROM courses";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("course_name"), rs.getInt("course_id"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
}
