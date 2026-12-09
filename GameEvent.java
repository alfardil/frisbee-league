import java.util.List;

public abstract class GameEvent {
    abstract void applyTo(StatLine statLine);
    abstract List<Player> getInvolvedPlayers();
}