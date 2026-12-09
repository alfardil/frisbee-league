import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class ScoreboardView implements GameObserver {
  private final Set<Game> halftimeAnnounced = Collections.newSetFromMap(new IdentityHashMap<>());

  @Override
  public void update(Game game) {
    render(game);
  }

  public void render(Game game) {
    System.out.println();
    System.out.println("==== " + GameListView.scoreline(game) + " ====");
    System.out.printf("%s @ %s | to %d | %s%n",
        game.getDate().format(GameListView.DATE_FORMAT), game.getLocation(),
        game.getTargetScore(), GameListView.statusLabel(game.getGameStatus()));

    printHalftimeNotice(game);
    printResult(game);

    printBoxScore(game, game.getHome());
    printBoxScore(game, game.getAway());
  }

  private void printHalftimeNotice(Game game) {
    if (!game.isHalftime()) {
      halftimeAnnounced.remove(game);
      return;
    }

    boolean firstTime = halftimeAnnounced.add(game);
    if (game.getGameStatus() != GameStatus.IN_PROGRESS)
      return;

    if (firstTime) {
      System.out.println("*** HALFTIME ***");
    } else {
      System.out.println("Second half");
    }
  }

  private void printResult(Game game) {
    if (game.getGameStatus() != GameStatus.FINAL)
      return;

    Team home = game.getHome(), away = game.getAway();
    Team winner = game.getScore(home) > game.getScore(away) ? home : away;
    System.out.println("FINAL: " + winner.getName() + " wins");
  }

  private void printBoxScore(Game game, Team team) {
    System.out.println();
    System.out.printf("  %-24s %3s %3s %3s %3s%n", team.getName(), "G", "A", "B", "T");

    List<Player> players = team.getPlayers();
    if (players.isEmpty()) {
      System.out.println("  (no players)");
      return;
    }

    for (Player player : players) {
      StatLine line = new StatLine(player);
      for (GameEvent event : game.getGameEvents()) {
        event.applyTo(line);
      }
      System.out.printf("  %-24s %s%n", playerLabel(player), statColumns(line));
    }
  }

  public static String statColumns(StatLine line) {
    return String.format("%3d %3d %3d %3d",
        line.getGoals(), line.getAssists(), line.getBlocks(), line.getTurnovers());
  }

  public static String playerLabel(Player player) {
    return String.format("#%-3d %s", player.getJerseyNumber(), player.getName());
  }

  public static String describeEvent(GameEvent event) {
    String team = event.getTeam().getName();
    List<Player> players = event.getInvolvedPlayers();

    if (event instanceof PointScored) {
      return String.format("Point     %s: %s from %s", team,
          playerLabel(players.get(0)), playerLabel(players.get(1)));
    }
    if (event instanceof Block) {
      return String.format("Block     %s: %s", team, playerLabel(players.get(0)));
    }
    if (event instanceof Turnover) {
      return String.format("Turnover  %s: %s", team, playerLabel(players.get(0)));
    }
    return event.getClass().getSimpleName() + " " + team;
  }
}
