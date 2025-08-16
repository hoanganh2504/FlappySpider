package app.bangxephang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HighScoreManager {

    public void addHighScore(int score) {
        String sql = "INSERT INTO high_scores (score) VALUES (?)";

        try (Connection conn = DatabaseConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, score);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Integer> getHighScores() {
        List<Integer> highScores = new ArrayList<>();
        String sql = "SELECT score FROM high_scores ORDER BY score DESC LIMIT 10";

        try (Connection conn = DatabaseConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                highScores.add(rs.getInt("score"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return highScores;
    }
}
