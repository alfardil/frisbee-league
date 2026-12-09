import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.stream.Collectors;

public class League {
    private static League league;
    private static ArrayList<Team> teams;
    private static ArrayList<Game> games;

    private League() {
        teams = new ArrayList<Team>();
        games = new ArrayList<Game>();
    }

    public ArrayList<Game> getWins(Team team) {
        return team.getWins().stream().sorted(Comparator.comparing(Game::getDate).reversed())
                                      .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Game> getLosses(Team team) {
        return team.getLosses().stream().sorted(Comparator.comparing(Game::getDate).reversed())
                                        .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Team> getStandings() {
        ArrayList<Team> teamsByWin = (ArrayList<Team>) teams.stream().sorted(Comparator.comparing(Team::getWinCount).reversed()).collect(Collectors.toCollection(ArrayList::new));

        int tieIdxStart = 0;

        ArrayList<Integer[]> tieRanges = new ArrayList<Integer[]>();

        // edge cases: [5, 3, 3], [5, 5, 4, 4], [5, 5, 4, 3, 3]
        for (int tieIdxEnd = 1; tieIdxEnd < teamsByWin.size(); ) {
            if (teamsByWin.get(tieIdxStart).getWinCount() == teamsByWin.get(tieIdxEnd).getWinCount()) {
                tieIdxEnd++;
                continue;
            }

            if (tieIdxEnd - tieIdxStart > 1) {
                tieRanges.add(new Integer[] { tieIdxStart, tieIdxEnd });
            }

            tieIdxStart = tieIdxEnd;
            tieIdxEnd = tieIdxStart + 1;
        }

        // if tie group reaches end of list:
        if (teamsByWin.size() - tieIdxStart > 1) {
            tieRanges.add(new Integer[] { tieIdxStart, teamsByWin.size() });
        }

        for (Integer[] range : tieRanges) {
            int start = range[0];
            int end = range[1];

            teamsByWin.subList(start, end).sort(Comparator.comparing(Team::getPointDiff).reversed());
        }

        return teamsByWin;
    }

    public static League getLeague() {
        if (league == null) {
            league = new League();
        }

        return league;
    }

    public Team createTeam(String name) {
        boolean hasDuplicateTeam = teams.stream().anyMatch(t -> t.getName().equalsIgnoreCase(name));
        if (hasDuplicateTeam) throw new IllegalArgumentException("Team already exists");

        Team team = new Team(name);
        teams.add(team);

        return team;
    }

    public Game createGame(LocalDateTime date, String location, Team home, Team away, int targetScore) {
        if (home.equals(away)) throw new IllegalArgumentException("Duplicate home and away teams not allowed. Provided: " + home.getName());

        Game game = new Game(date, location, home, away, targetScore);
        games.add(game);
        return game;
    }

    public Game createGame(LocalDateTime date, String location, Team home, Team away) {
        return createGame(date, location, home, away, 15);
    }

    public ArrayList<Game> getGames() {
        return games.stream().sorted(Comparator.comparing(Game::getDate).reversed())
                             .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Team> getTeams() {
        return teams;
    }

    public boolean playerIsInTeam(Team team, Player player) {
        return team.getPlayers().stream().anyMatch(member -> member.equals(player));
    }

    // aggregates a player's StatLine across all games
    public StatLine getSeasonStats(Team team, Player player) {
        // return null if player DNE in a given team, but might want to change the response to give user a clearer message
        if (!playerIsInTeam(team, player)) return null;

        StatLine statLine = new StatLine(player);

        for (Game game : team.getAllGames()) {
            for (GameEvent event : game.getGameEvents()) {
                event.applyTo(statLine);
            }
        }

        return statLine;
    }

    // maps each game the player appeared in to their StatLine.
    Map<Game, StatLine> getGameByGameStats(Team team, Player player) {
        if (!playerIsInTeam(team, player)) return null;

        HashMap<Game, StatLine> map = new HashMap<Game, StatLine>();

        for (Game game : team.getAllGames()) {
            StatLine statLine = new StatLine(player);

            for (GameEvent event : game.getGameEvents()) {
                event.applyTo(statLine);
            }

            map.put(game, statLine);
        }

        return map;
    }
}