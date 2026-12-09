import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class Main {
  private static final Scanner in = new Scanner(System.in);
  private static final League league = League.getLeague();

  private static final GameListView gameListView = new GameListView();
  private static final StandingsView standingsView = new StandingsView();
  private static final ScoreboardView scoreboardView = new ScoreboardView();

  private static class InputClosedException extends RuntimeException {
  }

  public static void main(String[] args) {
    System.out.println("Frisbee League Manager");

    try {
      while (true) {
        printMainMenu();
        String choice = readLine("> ");
        if (choice.equals("0"))
          break;

        try {
          switch (choice) {
            case "1" -> browseGames();
            case "2" -> createGame();
            case "3" -> trackGame();
            case "4" -> viewStandings();
            case "5" -> viewRoster();
            case "6" -> createTeam();
            case "7" -> addPlayer();
            case "8" -> editPlayer();
            case "9" -> deletePlayer();
            case "10" -> loadSampleData();
            default -> System.out.println("Unknown option: " + choice);
          }
        } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
          System.out.println("Error: " + e.getMessage());
        }
      }
    } catch (InputClosedException e) {
    }

    System.out.println("Goodbye.");
  }

  private static void printMainMenu() {
    System.out.println();
    System.out.println("==== Main menu ====");
    System.out.println(" 1. Browse games");
    System.out.println(" 2. Create game");
    System.out.println(" 3. Track game live");
    System.out.println(" 4. View standings");
    System.out.println(" 5. View team roster");
    System.out.println(" 6. Create team");
    System.out.println(" 7. Add player");
    System.out.println(" 8. Edit player");
    System.out.println(" 9. Delete player");
    System.out.println("10. Load sample data");
    System.out.println(" 0. Exit");
  }

  private static void browseGames() {
    Game game = pickGame("Open game # (blank to return): ");
    if (game == null)
      return;

    scoreboardView.render(game);
    printEventLog(game);
  }

  private static void createGame() {
    List<Team> teams = league.getTeams();
    if (teams.size() < 2) {
      System.out.println("You need at least two teams to create a game.");
      return;
    }

    System.out.println("Home team:");
    Team home = choose("team", teams, Team::getName);
    if (home == null)
      return;

    List<Team> others = new ArrayList<>(teams);
    others.remove(home);
    System.out.println("Away team:");
    Team away = choose("team", others, Team::getName);
    if (away == null)
      return;

    LocalDateTime date = readDate("Date and time (yyyy-MM-dd HH:mm, blank for now): ");
    String location = readRequired("Location: ");
    Integer target = readInt("Target score (blank for 15): ", true);

    Game game = target == null
        ? league.createGame(date, location, home, away)
        : league.createGame(date, location, home, away, target);
    registerViews(game);

    System.out.println("Created: " + GameListView.summary(game));
  }

  private static void registerViews(Game game) {
    game.addObserver(gameListView);
    game.addObserver(standingsView);
    game.addObserver(scoreboardView);
  }

  private static void trackGame() {
    Game game = pickGame("Track game # (blank to return): ");
    if (game == null)
      return;

    scoreboardView.render(game);

    while (true) {
      System.out.println();
      System.out.println("---- Live: " + GameListView.scoreline(game) + " ----");
      System.out.println("1. Point (scorer + assister)");
      System.out.println("2. Block");
      System.out.println("3. Turnover");
      System.out.println("4. Undo last event");
      System.out.println("5. Correct an event");
      System.out.println("6. End game early");
      System.out.println("7. Show event log");
      System.out.println("8. Show scoreboard");
      System.out.println("0. Back to main menu");

      String choice = readLine("live> ");
      if (choice.equals("0"))
        return;

      try {
        switch (choice) {
          case "1", "2", "3" -> {
            requireNotFinal(game);
            GameEvent event = buildEvent(game, choice);
            if (event != null)
              game.recordEvent(event);
          }
          case "4" -> undo(game);
          case "5" -> correctEvent(game);
          case "6" -> endEarly(game);
          case "7" -> printEventLog(game);
          case "8" -> scoreboardView.render(game);
          default -> System.out.println("Unknown option: " + choice);
        }
      } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  private static void requireNotFinal(Game game) {
    if (game.getGameStatus() == GameStatus.FINAL)
      throw new IllegalStateException("Game is final. Undo or correct an event to reopen it.");
  }

  private static GameEvent buildEvent(Game game, String type) {
    Team team = chooseTeamInGame(game);
    if (team == null)
      return null;

    switch (type) {
      case "1" -> {
        System.out.println("Scorer:");
        Player scorer = choose("player", team.getPlayers(), ScoreboardView::playerLabel);
        if (scorer == null)
          return null;

        List<Player> others = new ArrayList<>(team.getPlayers());
        others.remove(scorer);
        System.out.println("Assister:");
        Player assister = choose("player", others, ScoreboardView::playerLabel);
        if (assister == null)
          return null;

        return new PointScored(team, scorer, assister);
      }
      case "2" -> {
        System.out.println("Defender:");
        Player defender = choose("player", team.getPlayers(), ScoreboardView::playerLabel);
        return defender == null ? null : new Block(team, defender);
      }
      case "3" -> {
        System.out.println("Player who turned it over:");
        Player player = choose("player", team.getPlayers(), ScoreboardView::playerLabel);
        return player == null ? null : new Turnover(team, player);
      }
      default -> throw new IllegalArgumentException("Unknown event type: " + type);
    }
  }

  private static Team chooseTeamInGame(Game game) {
    System.out.println("Team:");
    return choose("team", List.of(game.getHome(), game.getAway()), Team::getName);
  }

  private static void undo(Game game) {
    GameEvent undone = game.undoLastEvent();
    if (undone == null) {
      System.out.println("No events to undo.");
    } else {
      System.out.println("Undid: " + ScoreboardView.describeEvent(undone));
    }
  }

  private static void correctEvent(Game game) {
    List<GameEvent> events = game.getGameEvents();
    System.out.println("Event to correct:");
    int index = chooseIndex("event", events, ScoreboardView::describeEvent);
    if (index < 0)
      return;

    System.out.println("Replace with:");
    System.out.println("  1. Point");
    System.out.println("  2. Block");
    System.out.println("  3. Turnover");
    String type = readLine("Type (blank to cancel): ");
    if (type.isEmpty())
      return;
    if (!List.of("1", "2", "3").contains(type)) {
      System.out.println("Unknown event type: " + type);
      return;
    }

    GameEvent replacement = buildEvent(game, type);
    if (replacement == null)
      return;

    GameEvent previous = game.replaceEvent(index, replacement);
    System.out.println("Replaced event " + (index + 1) + ": " + ScoreboardView.describeEvent(previous)
        + "  ->  " + ScoreboardView.describeEvent(replacement));
  }

  private static void endEarly(Game game) {
    if (game.getGameStatus() == GameStatus.FINAL) {
      System.out.println("Game is already final.");
      return;
    }
    if (!confirm("End " + GameListView.scoreline(game) + " now? (y/n): "))
      return;

    game.endGame();
  }

  private static void printEventLog(Game game) {
    List<GameEvent> events = game.getGameEvents();

    System.out.println();
    System.out.println("---- Event log ----");
    if (events.isEmpty()) {
      System.out.println("  (no events)");
      return;
    }
    for (int i = 0; i < events.size(); i++) {
      System.out.printf("  %2d. %s%n", i + 1, ScoreboardView.describeEvent(events.get(i)));
    }
  }

  private static void viewStandings() {
    standingsView.render();

    List<Team> standings = league.getStandings();
    if (standings.isEmpty())
      return;

    Integer n = readInt("Open team # (blank to return): ", true);
    if (n == null)
      return;
    if (n < 1 || n > standings.size()) {
      System.out.println("Enter a number between 1 and " + standings.size() + ".");
      return;
    }
    standingsView.showTeam(standings.get(n - 1));
  }

  private static void viewRoster() {
    Team team = choose("team", league.getTeams(), Team::getName);
    if (team != null)
      standingsView.showTeam(team);
  }

  private static void createTeam() {
    Team team = league.createTeam(readRequired("Team name: "));
    System.out.println("Created team " + team.getName() + ".");
  }

  private static void addPlayer() {
    Team team = choose("team", league.getTeams(), Team::getName);
    if (team == null)
      return;

    String name = readRequired("Player name: ");
    int jersey = readJersey("Jersey number: ", false);

    Player player = team.addPlayer(name, jersey);
    System.out.println("Added " + ScoreboardView.playerLabel(player) + " to " + team.getName() + ".");
  }

  private static void editPlayer() {
    Team team = choose("team", league.getTeams(), Team::getName);
    if (team == null)
      return;
    Player player = choose("player", team.getPlayers(), ScoreboardView::playerLabel);
    if (player == null)
      return;

    String name = readLine("New name (blank to keep \"" + player.getName() + "\"): ");
    Integer jersey = readJersey("New jersey number (blank to keep " + player.getJerseyNumber() + "): ", true);

    if (name.isEmpty() && jersey == null) {
      System.out.println("Nothing changed.");
      return;
    }

    if (jersey == null) {
      team.editPlayer(player, name);
    } else if (name.isEmpty()) {
      team.editPlayer(player, jersey.intValue());
    } else {
      team.editPlayer(player, name, jersey.intValue());
    }
    System.out.println("Updated: " + ScoreboardView.playerLabel(player));
  }

  private static void deletePlayer() {
    Team team = choose("team", league.getTeams(), Team::getName);
    if (team == null)
      return;
    Player player = choose("player", team.getPlayers(), ScoreboardView::playerLabel);
    if (player == null)
      return;

    if (!confirm("Delete " + ScoreboardView.playerLabel(player) + " from " + team.getName() + "? (y/n): "))
      return;

    team.removePlayer(player);
    System.out.println("Deleted " + player.getName() + ". Their recorded game events are kept.");
  }

  private static final String[] SAMPLE_TEAMS = { "Disc Dogs", "Sky Hawks", "Night Owls" };

  private static void loadSampleData() {
    for (String name : SAMPLE_TEAMS) {
      boolean taken = league.getTeams().stream().anyMatch(t -> t.getName().equalsIgnoreCase(name));
      if (taken) {
        System.out.println("Sample data is already loaded (team \"" + name + "\" exists).");
        return;
      }
    }

    Team dogs = league.createTeam("Disc Dogs");
    dogs.addPlayer("Alex Kim", 7);
    dogs.addPlayer("Jordan Reyes", 12);
    dogs.addPlayer("Sam Patel", 21);
    dogs.addPlayer("Riley Chen", 3);
    dogs.addPlayer("Morgan Lee", 88);

    Team hawks = league.createTeam("Sky Hawks");
    hawks.addPlayer("Taylor Brooks", 1);
    hawks.addPlayer("Casey Nguyen", 9);
    hawks.addPlayer("Jamie Ortiz", 14);
    hawks.addPlayer("Drew Walsh", 22);
    hawks.addPlayer("Quinn Foster", 45);

    Team owls = league.createTeam("Night Owls");
    owls.addPlayer("Avery Shah", 5);
    owls.addPlayer("Parker Diaz", 10);
    owls.addPlayer("Rowan Ellis", 17);
    owls.addPlayer("Skyler Moss", 30);

    Game game = league.createGame(LocalDateTime.of(2026, 11, 28, 14, 0), "Riverside Park", dogs, hawks);
    playSampleGame(game, dogs, hawks);

    registerViews(game);

    System.out.println("Loaded 3 teams, 14 players and 1 finished game: " + GameListView.scoreline(game) + ".");
  }

  private static void playSampleGame(Game game, Team home, Team away) {
    String points = "HAHHAHAAHHAHHAHAHAAHHAHAHH";
    int homePoints = 0, awayPoints = 0;

    for (int i = 0; i < points.length(); i++) {
      boolean homeScores = points.charAt(i) == 'H';
      Team scoring = homeScores ? home : away;
      Team defending = homeScores ? away : home;
      int k = homeScores ? homePoints++ : awayPoints++;

      List<Player> scorers = scoring.getPlayers();
      List<Player> defenders = defending.getPlayers();

      if (i % 3 == 0) {
        game.recordEvent(new Turnover(defending, defenders.get(i % defenders.size())));
        game.recordEvent(new Block(scoring, scorers.get((k + 2) % scorers.size())));
      }

      Player scorer = scorers.get(k % scorers.size());
      Player assister = scorers.get((k + 1) % scorers.size());
      game.recordEvent(new PointScored(scoring, scorer, assister));
    }
  }

  private static String readLine(String prompt) {
    System.out.print(prompt);
    if (!in.hasNextLine())
      throw new InputClosedException();
    return in.nextLine().trim();
  }

  private static String readRequired(String prompt) {
    while (true) {
      String value = readLine(prompt);
      if (!value.isEmpty())
        return value;
      System.out.println("This field is required.");
    }
  }

  private static Integer readInt(String prompt, boolean allowBlank) {
    while (true) {
      String value = readLine(prompt);
      if (value.isEmpty() && allowBlank)
        return null;
      try {
        return Integer.parseInt(value);
      } catch (NumberFormatException e) {
        System.out.println("Please enter a whole number.");
      }
    }
  }

  private static Integer readJersey(String prompt, boolean allowBlank) {
    while (true) {
      Integer jersey = readInt(prompt, allowBlank);
      if (jersey == null || jersey >= 0)
        return jersey;
      System.out.println("Jersey number cannot be negative.");
    }
  }

  private static LocalDateTime readDate(String prompt) {
    while (true) {
      String value = readLine(prompt);
      if (value.isEmpty())
        return LocalDateTime.now().withSecond(0).withNano(0);
      try {
        return LocalDateTime.parse(value, GameListView.DATE_FORMAT);
      } catch (DateTimeParseException e) {
        System.out.println("Use the format yyyy-MM-dd HH:mm, e.g. 2026-12-13 10:30.");
      }
    }
  }

  private static boolean confirm(String prompt) {
    String answer = readLine(prompt).toLowerCase();
    return answer.equals("y") || answer.equals("yes");
  }

  private static Game pickGame(String prompt) {
    gameListView.render();

    List<Game> games = league.getGames();
    if (games.isEmpty())
      return null;

    while (true) {
      Integer n = readInt(prompt, true);
      if (n == null)
        return null;
      if (n >= 1 && n <= games.size())
        return games.get(n - 1);
      System.out.println("Enter a number between 1 and " + games.size() + ".");
    }
  }

  private static <T> T choose(String noun, List<T> items, Function<T, String> label) {
    int index = chooseIndex(noun, items, label);
    return index < 0 ? null : items.get(index);
  }

  private static <T> int chooseIndex(String noun, List<T> items, Function<T, String> label) {
    if (items.isEmpty()) {
      System.out.println("No " + noun + "s yet.");
      return -1;
    }

    for (int i = 0; i < items.size(); i++) {
      System.out.printf("  %2d. %s%n", i + 1, label.apply(items.get(i)));
    }

    while (true) {
      Integer n = readInt("Choose " + noun + " # (blank to cancel): ", true);
      if (n == null)
        return -1;
      if (n >= 1 && n <= items.size())
        return n - 1;
      System.out.println("Enter a number between 1 and " + items.size() + ".");
    }
  }
}
