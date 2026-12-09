import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class Game {
    private LocalDateTime date;
    private String location;
    private Team home;
    private Team away;
    private int targetScore;

    private GameStatus gameStatus;
    private boolean isManualEnd = false;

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

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public int getTargetScore() {
        return targetScore;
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
        if (gameStatus == GameStatus.FINAL) return;
        if (getScore(home) == getScore(away)) throw new IllegalStateException("Game cannot end on a tie");

        Team winner = getScore(home) > getScore(away) ? home : away;
        Team loser = winner.equals(home) ? away : home;

        winner.addWin(this);
        loser.addLoss(this);

        this.gameStatus = GameStatus.FINAL;

        if (getScore(winner) != targetScore) {
            isManualEnd = true;
        }

        this.updateGameState();
    }

    private boolean hasWinner() {
        return getScore(home) == targetScore || getScore(away) == targetScore;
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

    private void undoWin() {
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.isManualEnd = false;
        clearResult();
    }

    public GameEvent undoLastEvent() {
        if (this.gameEvents.isEmpty()) return null;

        if (this.gameStatus == GameStatus.FINAL) {
            undoWin();
        }

        GameEvent reversedEvent = this.gameEvents.removeLast();

        if (hasWinner()) {
            endGame();
        } else {
            this.updateGameState();
        }

        return reversedEvent;
    }

    private void clearResult() {
        home.getWins().remove(this);
        home.getLosses().remove(this);
        away.getWins().remove(this);
        away.getLosses().remove(this);
    }

    public GameEvent replaceEvent(int index, GameEvent event) {
        if (this.gameEvents.isEmpty()) return null;
        if (index < 0 || index >= this.gameEvents.size()) 
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size: " + this.gameEvents.size());

        GameEvent prevEvent = this.gameEvents.set(index, event);

        int homeScore = getScore(home);
        int awayScore = getScore(away);

        if (homeScore > targetScore || awayScore > targetScore || (homeScore == targetScore && awayScore == targetScore)) {
            this.gameEvents.set(index, prevEvent);
            throw new IllegalStateException("Replacement would exceed target score of " + targetScore);
        }

        boolean wasManualEnd = this.isManualEnd;
        clearResult();

        this.gameStatus = GameStatus.IN_PROGRESS;
        this.isManualEnd = false;

        if (hasWinner() || (wasManualEnd && homeScore != awayScore)) {
            endGame();
        } else {
            updateGameState();
        }
        
        return prevEvent;
    }

    public boolean equals(Object obj) {
        if (obj == null) return false;

        if (obj.getClass() != this.getClass()) return false;
        
        final Game other = (Game) obj;

        return this.home.equals(other.home) && 
               this.away.equals(other.away) && 
               this.location.equalsIgnoreCase(other.location) &&
               this.date.equals(other.getDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(home.getName().toLowerCase(Locale.ROOT),
                            away.getName().toLowerCase(Locale.ROOT),
                            location.toLowerCase(Locale.ROOT),
                            date);
    }
}
