import java.util.List;

public class Block extends GameEvent {
    private Team team;
    private Player defender;

    public Block(Team team, Player defender) {
        this.team = team;
        this.defender = defender;
    }

    @Override
    public Team getTeam() {
        return this.team;
    }

    @Override
    public List<Player> getInvolvedPlayers() {
        return List.of(defender);
    }

    @Override
    public void applyTo(StatLine statLine) {
        if (statLine.isFor(defender)) {
            statLine.addBlock();
        }
    }
}