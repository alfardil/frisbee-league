import java.util.List;

public class PointScored extends GameEvent {
    private Team team;
    private Player scorer;
    private Player assister;
    
    public PointScored(Team team, Player scorer, Player assister) {
        if (scorer.equals(assister)) throw new IllegalArgumentException("Scorer and Assister cannot be the same person. Provided: " + scorer.getName());
        this.team = team;
        this.scorer = scorer;
        this.assister = assister;
    }

    @Override
    public Team getTeam() {
        return this.team;
    }

    @Override
    public List<Player> getInvolvedPlayers() {
        return List.of(scorer, assister);
    }

    @Override
    public void applyTo(StatLine statLine) {
        if (statLine.isFor(assister)) {
            statLine.addAssist();
        } else if (statLine.isFor(scorer)) {
            statLine.addGoal();
        }
    }
}