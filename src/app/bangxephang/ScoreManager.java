package app.bangxephang;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/csdlflappy";
    private static final String USER = "root";
    private static final String PASS = "";

    public ScoreManager() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS high_scores (" +
                                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                                    "name VARCHAR(255)," +
                                    "score INT)";
            Statement stmt = conn.createStatement();
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addScore(int score) {
        String insertScoreSQL = "INSERT INTO high_scores ( score) VALUES ( ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(insertScoreSQL)) {
            pstmt.setInt(1, score);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ScoreEntry> getHighScores() {
        String selectScoresSQL = "SELECT name, score FROM high_scores ORDER BY score DESC LIMIT 10";
        List<ScoreEntry> scores = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectScoresSQL)) {
            while (rs.next()) {
                int score = rs.getInt("score");
                scores.add(new ScoreEntry( score));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return scores;
    }

    public static class ScoreEntry {
        int score;

        ScoreEntry( int score) {
            
            this.score = score;
        }
    }
}
