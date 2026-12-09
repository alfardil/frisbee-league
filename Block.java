import java.util.List;

public class Block extends GameEvent {
    private Team team;
    private Player defender;

    public Block(Team team, Player defender) {
        this.team = team;
        this.defender = defender;
    }

    @Override
    List<Player> getInvolvedPlayers() {
        return List.of(defender);
    }

    @Override
    void applyTo(StatLine statLine) {
        statLine.addBlock();
    }
}