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
    
    public Player getAssister() {
        return assister;
    }

    public Player getScorer() {
        return scorer;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    void applyTo(StatLine statLine) {
        statLine.addGoal();
        statLine.addAssist();
    }
}