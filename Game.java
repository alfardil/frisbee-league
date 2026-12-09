import java.time.LocalDateTime;

public class Game {
    private LocalDateTime date;
    private String location;
    private Team home;
    private Team away;
    private int targetScore;
    

    public Game(LocalDateTime date, String location, Team home, Team away, int targetScore) {
        if (targetScore <= 0) throw new IllegalArgumentException("Target score must be greater than 0");

        this.date = date;
        this.location = location;
        this.home = home;
        this.away = away;
        this.targetScore = targetScore;
    }
}