import java.time.LocalDateTime;
import java.util.ArrayList;

public class Game {
    private LocalDateTime date;
    private String location;
    private Team home;
    private Team away;
    private int targetScore;

    private GameStatus gameStatus;

    private ArrayList<GameEvent> gameEvents;
    private ArrayList<GameObserver> observers;

    public Game(LocalDateTime date, String location, Team home, Team away, int targetScore) {
        if (targetScore <= 0) throw new IllegalArgumentException("Target score must be greater than 0");

        this.date = date;
        this.location = location;
        this.home = home;
        this.away = away;
        this.targetScore = targetScore;

        this.gameStatus = GameStatus.SCHEDULED;

        gameEvents = new ArrayList<GameEvent>();
        observers = new ArrayList<GameObserver>();
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public Team getHome() {
        return home;
    }

    public Team getAway() {
        return away;
    }

    public ArrayList<GameEvent> getGameEvents() {
        return gameEvents;
    }

    public void updateGameState() {
        for (GameObserver o : observers) {
            o.update(this);
        }
    }

    public void addObserver(GameObserver o) {
        observers.add(o);
    }

    public boolean removeObserver(GameObserver o) {
        return observers.remove(o);
    }

    public int getScore(Team team) {
        return (int) this.gameEvents.stream()
                         .filter(event -> event instanceof PointScored && event.getTeam().equals(team))
                         .count();
    }

    public boolean isHalftime() {
        if (targetScore % 2 == 0) {
            return getScore(home) >= targetScore / 2 || getScore(away) >= targetScore / 2;
        } else {
            return getScore(home) > targetScore / 2 || getScore(away) > targetScore / 2;

        }
    }

    public void endGame() {
        this.gameStatus = GameStatus.FINAL;
        this.updateGameState();
    }

    private boolean hasWinner() {
        if (getScore(home) == targetScore) {
            home.addWin(this);
            away.addLoss(this);
            return true;
        } else if (getScore(away) == targetScore) {
            away.addWin(this);
            home.addLoss(this);
            return true;
        } 

        return false;
    }

    public void recordEvent(GameEvent event) {
        if (this.gameStatus == GameStatus.SCHEDULED) {
            this.gameStatus = GameStatus.IN_PROGRESS;
        } else if (this.gameStatus == GameStatus.FINAL) {
            return;
        }
        
        gameEvents.add(event);

        if (hasWinner()) {
            endGame();
        } else {
            this.updateGameState();
        }
    }

    public GameEvent undoLastEvent() {
        if (this.gameEvents.isEmpty()) return null;

        if (this.gameStatus == GameStatus.FINAL) {
            this.gameStatus = GameStatus.IN_PROGRESS;
            Team winner = getScore(home) == targetScore ? home : away;
            Team loser = winner.equals(home) ? away : home;

            winner.getWins().removeLast();
            loser.getLosses().removeLast();
        }

        GameEvent reversedEvent = this.gameEvents.removeLast();
        this.updateGameState();

        return reversedEvent;
    }

    public GameEvent replaceEvent(int index, GameEvent event) {
        if (this.gameEvents.isEmpty()) return null;
        if (index > this.gameEvents.size()) 
            throw new IndexOutOfBoundsException("Index " + index + " exceeds number of events: " + this.gameEvents.size());

        GameEvent prevEvent = this.gameEvents.set(index, event);
        
        if (hasWinner()) {
            endGame();
        } else {
            this.updateGameState();
        }

        return prevEvent;
    }
}