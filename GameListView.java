import java.time.format.DateTimeFormatter;
import java.util.List;

public class GameListView implements GameObserver {
  public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  @Override
  public void update(Game game) {
    render(game);
  }

  public void render() {
    render(null);
  }

  private void render(Game changed) {
    List<Game> games = League.getLeague().getGames();

    System.out.println();
    System.out.println("---- Games ----");
    if (games.isEmpty()) {
      System.out.println("  (no games yet)");
      return;
    }

    for (int i = 0; i < games.size(); i++) {
      Game game = games.get(i);
      String marker = game == changed ? "*" : " ";
      System.out.printf("%s%2d. %s%n", marker, i + 1, summary(game));
    }
  }

  public static String summary(Game game) {
    return String.format("%s  %-36s  to %-2d  %-11s  @ %s",
        game.getDate().format(DATE_FORMAT),
        scoreline(game),
        game.getTargetScore(),
        statusLabel(game.getGameStatus()),
        game.getLocation());
  }

  public static String scoreline(Game game) {
    return String.format("%s %d - %d %s",
        game.getHome().getName(), game.getScore(game.getHome()),
        game.getScore(game.getAway()), game.getAway().getName());
  }

  public static String statusLabel(GameStatus status) {
    return switch (status) {
      case SCHEDULED -> "Scheduled";
      case IN_PROGRESS -> "In progress";
      case FINAL -> "Final";
    };
  }
}
