import java.util.ArrayList;

public class Team {
    private ArrayList<Player> players;
    private String color;
    private final int MAX_PLAYERS_PER_TEAM = 20;
    
    public Team(String color) {
        this.players = new ArrayList<Player>(MAX_PLAYERS_PER_TEAM);
        this.color = color;
    }
    
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    private boolean hasDuplicateJerseyNumber(int jerseyNumber) {
        return players.stream().anyMatch(player -> player.getJerseyNumber() == jerseyNumber);
    }

    public Player addPlayer(String name, int jerseyNumber) {
        if (hasDuplicateJerseyNumber(jerseyNumber)) throw new IllegalArgumentException("Duplicate jersey number not allowed. Provided: " + jerseyNumber);

        Player player = new Player(name, jerseyNumber);
        players.add(player);
        return player;
    }

    public void editPlayer(Player player, int jerseyNumber) {
        if (hasDuplicateJerseyNumber(jerseyNumber)) throw new IllegalArgumentException("Duplicate jersey number not allowed. Provided: " + jerseyNumber);

        player.setJerseyNumber(jerseyNumber);
    }
    
    public void editPlayer(Player player, String name) {
        player.setName(name);
    }

    public void editPlayer(Player player, String name, int jerseyNumber) {
        editPlayer(player, name);
        editPlayer(player, jerseyNumber);
    }

    public boolean removePlayer(Player player) {
        return players.remove(player);
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }
}