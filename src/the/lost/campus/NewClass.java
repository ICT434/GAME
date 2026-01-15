/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package the.lost.campus;

import java.sql.*;

public class NewClass {
    private static final String URL = "jdbc:mysql://localhost:3306/thelostcampus";
    private static final String USER = "root"; //  phpMyAdmin username
    private static final String PASS = "";     //  phpMyAdmin password

    public static void saveScore(String username, int score) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO leaderboard (username, score) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setInt(2, score);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String getLeaderboard() {
        StringBuilder sb = new StringBuilder("🏆 Leaderboard:\n");
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT username, score FROM leaderboard ORDER BY score DESC LIMIT 10";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                sb.append(rs.getString("username"))
                  .append(" - ")
                  .append(rs.getInt("score"))
                  .append("\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}
