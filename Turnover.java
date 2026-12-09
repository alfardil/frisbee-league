public class Turnover extends GameEvent {
    private Team team;
    private Player player;

    Turnover(Team team, Player player) {
        this.team = team;
        this.player = player;
    }

    public Team getTeam() {
        return team;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    void applyTo(StatLine statLine) {
        statLine.addTurnover();
    }
}