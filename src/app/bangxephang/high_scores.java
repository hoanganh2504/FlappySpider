import java.io.Serializable;

/**
 *
 * @author lehoa
 */
public class high_scores implements Serializable {
    int id;
    String user_name;
    int score;

    public high_scores(int id, String user_name, int score) {
        this.id = id;
        this.user_name = user_name;
        this.score = score;
    }

    public high_scores() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserName() {
        return user_name;
    }

    public void setUserName(String user_name) {
        this.user_name = user_name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}

