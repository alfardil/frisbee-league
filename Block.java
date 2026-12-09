public class Block extends GameEvent {
    private Team team;
    private Player defender;

    public Block(Team team, Player defender) {
        this.team = team;
        this.defender = defender;
    }

    public Player getDefender() {
        return defender;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    void applyTo(StatLine statLine) {
        statLine.addBlock();
    }
}