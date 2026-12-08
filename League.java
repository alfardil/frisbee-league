import java.util.ArrayList;
// import java.time.LocalDateTime;

public class League {
    private League league;
    private ArrayList<Team> teams;
    private ArrayList<Game> games;

    private League() {
        league = new League();
        this.teams = new ArrayList<Team>();
        this.games = new ArrayList<Game>();
    }

    public League getLeague() {
        if (league == null) {
            this.league = new League();
        }

        return league;
    }

    public Team createTeam(String name, String color) {
        Team team = new Team(color);
        teams.add(team);

        return team;
    }

    // prefer factory, maybe.
    // public Game createGame(LocalDateTime date, String location, Team home, Team away, int targetScore) {
        
    // }

    // TODO: add sort by date
    public ArrayList<Game> getGames() {
        return games;
    }

    public ArrayList<Team> getTeams() {
        return teams;
    }
}