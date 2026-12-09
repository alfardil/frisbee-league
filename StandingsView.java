import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class StandingsView implements GameObserver {

  @Override
  public void update(Game game) {
    render();
  }

  public void render() {
    List<Team> standings = League.getLeague().getStandings();

    System.out.println();
    System.out.println("---- Standings ----");
    if (standings.isEmpty()) {
      System.out.println("  (no teams yet)");
      return;
    }

    System.out.printf("     %-24s %5s  %5s%n", "Team", "W-L", "Diff");
    for (int i = 0; i < standings.size(); i++) {
      Team team = standings.get(i);
      System.out.printf("  %2d. %-24s %5s  %+5d%n",
          i + 1, team.getName(), record(team), team.getPointDiff());
    }
  }

  public void showTeam(Team team) {
    League league = League.getLeague();

    System.out.println();
    System.out.printf("---- %s (%s, %+d) ----%n", team.getName(), record(team), team.getPointDiff());

    List<Player> players = team.getPlayers();
    if (players.isEmpty()) {
      System.out.println("  (no players)");
      return;
    }

    System.out.printf("  %-38s %3s %3s %3s %3s%n", "Player / game", "G", "A", "B", "T");
    for (Player player : players) {
      StatLine season = league.getSeasonStats(team, player);
      System.out.printf("  %-38s %s%n", ScoreboardView.playerLabel(player), ScoreboardView.statColumns(season));

      Map<Game, StatLine> byGame = league.getGameByGameStats(team, player);
      byGame.keySet().stream()
          .sorted(Comparator.comparing(Game::getDate))
          .forEach(game -> System.out.printf("    %-36s %s%n",
              gameLabel(team, game), ScoreboardView.statColumns(byGame.get(game))));
    }
    System.out.println("  (season totals count finished games only)");
  }

  private static String record(Team team) {
    return team.getWinCount() + "-" + team.getLosses().size();
  }

  private static String gameLabel(Team team, Game game) {
    boolean isHome = game.getHome().equals(team);
    Team opponent = isHome ? game.getAway() : game.getHome();
    int ours = game.getScore(team), theirs = game.getScore(opponent);

    return String.format("%s %s %s %s %d-%d",
        game.getDate().toLocalDate(), isHome ? "vs" : "at", opponent.getName(),
        ours > theirs ? "W" : "L", ours, theirs);
  }
}
