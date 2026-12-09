public class StatLine {
    private Player player;

    private int goals;
    private int assists;
    private int blocks;
    private int turnovers;

    public StatLine(Player player) {
        this.player = player;

        this.goals = 0;
        this.assists = 0;
        this.blocks = 0;
        this.turnovers = 0;
    }
    
    public int addGoal() {
        return ++this.goals;
    }

    public int addAssist() {
        return ++this.assists;
    }

    public int addBlock() {
        return ++this.blocks;
    }

    public int addTurnover() {
        return ++this.turnovers;
    }

    public boolean isFor(Player candidate) {
        return this.player.equals(candidate);
    }
}