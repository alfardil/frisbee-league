import java.util.ArrayList;

public class Team {
    private ArrayList<Player> players;
    private String name;
    private final int MAX_PLAYERS_PER_TEAM = 20;

    private ArrayList<Game> wins = new ArrayList<Game>();
    private ArrayList<Game> losses = new ArrayList<Game>();
    
    public Team(String name) {
        this.players = new ArrayList<Player>(MAX_PLAYERS_PER_TEAM);

        if (name.length() == 0) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name;
    }

    public ArrayList<Game> getWins() {
        return wins;
    }

    // for comparator key
    public int getWinCount() {
        return wins.size();
    }

    public ArrayList<Game> getLosses() {
        return losses;
    }

    public void addWin(Game game) {
        wins.add(game);
    }

    public void addLoss(Game game) {
        losses.add(game);
    }

    public ArrayList<Game> getAllGames() {
        ArrayList<Game> allGames = new ArrayList<Game>(wins);
        allGames.addAll(losses);
        return allGames;
    }

    public int getPointDiff() {
        return this.getAllGames().stream().mapToInt(game -> {
            Team myTeam = game.getHome(), other = game.getAway();

            if (other.equals(this)) {
                myTeam = other;
                other = game.getHome();
            }

            return game.getScore(myTeam) - game.getScore(other);
        }).sum();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name.length() == 0) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name;
    }

    private boolean hasJersey(Player player, int jerseyNumber) {
        return players.stream().anyMatch(candidate -> !candidate.equals(player) && candidate.getJerseyNumber() == jerseyNumber);
    }

    public Player addPlayer(String name, int jerseyNumber) {
        if (players.stream().anyMatch(player -> player.getJerseyNumber() == jerseyNumber)) 
            throw new IllegalArgumentException("Duplicate jersey number not allowed. Provided: " + jerseyNumber);
        if (players.size() == MAX_PLAYERS_PER_TEAM) 
            throw new IllegalStateException("Max number of players in a team reached: " + MAX_PLAYERS_PER_TEAM);

        Player player = new Player(name, jerseyNumber);
        players.add(player);
        return player;
    }

    public void editPlayer(Player player, int jerseyNumber) {
        if (hasJersey(player, jerseyNumber)) throw new IllegalArgumentException("Duplicate jersey number not allowed. Provided: " + jerseyNumber);

        player.setJerseyNumber(jerseyNumber);
    }
    
    public void editPlayer(Player player, String name) {
        player.setName(name);
    }

    public void editPlayer(Player player, String name, int jerseyNumber) {
        String oldName = player.getName();

        // if editing Jersey throws an error, don't go thru with the name change
        try {
            editPlayer(player, name);
            editPlayer(player, jerseyNumber);
        } catch(Exception e) {
            player.setName(oldName);
            throw e;
        }
    }

    public boolean removePlayer(Player player) {
        return players.remove(player);
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public boolean equals(Object obj) {
        if (obj == null) return false;

        if (obj.getClass() != this.getClass()) return false;
        
        final Team other = (Team) obj;

        return other.name.equalsIgnoreCase(this.name);
    }
}