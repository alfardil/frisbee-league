import java.util.List;

public class Turnover extends GameEvent {
    private Team team;
    private Player player;

    public Turnover(Team team, Player player) {
        this.team = team;
        this.player = player;
    }

    @Override
    public Team getTeam() {
        return this.team;
    }

    @Override
    public List<Player> getInvolvedPlayers() {
        return List.of(this.player);
    }

    @Override
    public void applyTo(StatLine statLine) {
        if (statLine.isFor(player)) {
            statLine.addTurnover();
        }
    }
}