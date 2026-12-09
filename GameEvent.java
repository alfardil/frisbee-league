import java.util.List;

public abstract class GameEvent {
    public abstract void applyTo(StatLine statLine);
    public abstract List<Player> getInvolvedPlayers();
    public abstract Team getTeam();
}