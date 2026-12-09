import java.util.List;

public class Turnover extends GameEvent {
    private Team team;
    private Player player;

    Turnover(Team team, Player player) {
        this.team = team;
        this.player = player;
    }

    @Override
    List<Player> getInvolvedPlayers() {
        return List.of(this.player);
    }

    @Override
    void applyTo(StatLine statLine) {
        statLine.addTurnover();
    }
}