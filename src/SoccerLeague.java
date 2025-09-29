import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class SoccerLeague {

    public static void main(String[] args) {
        // default sample matches (used if no file argument provided)
        List<String> matches = Arrays.asList(
                "Liverpool 3, ManchesterUnited 3",
                "Tarantulas2 1, FC Awesome 0",
                "Lions 1, FCAwesome 1",
                "Tarantulas2 3, ManchesterUnited 1",
                "Lions 4, Grouches 0"
        );

        // Optional: read matches from a file path provided as program argument
        if (args.length > 0) {
            String path = args[0];
            try {
                matches = Files.readAllLines(Paths.get(path));
            } catch (IOException e) {
                System.err.println("Could not read file " + path + " — using built-in sample");
            }
        }

        Map<String, Integer> table = new HashMap<>();

        for (String match : matches) {
            processMatch(match, table);
        }

        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(table.entrySet());
        ranking.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            return (cmp != 0) ? cmp : a.getKey().compareToIgnoreCase(b.getKey());
        });

        printRankingWithTies(ranking);
    }

    private static void processMatch(String line, Map<String, Integer> table) {
        String[] parts = line.split(",");
        if (parts.length != 2) return;

        String[] team1Data = parseTeamScore(parts[0]);
        String[] team2Data = parseTeamScore(parts[1]);

        String team1 = team1Data[0];
        int score1 = Integer.parseInt(team1Data[1]);

        String team2 = team2Data[0];
        int score2 = Integer.parseInt(team2Data[1]);

        table.putIfAbsent(team1, 0);
        table.putIfAbsent(team2, 0);

        if (score1 > score2) {
            table.put(team1, table.get(team1) + 3);
        } else if (score1 < score2) {
            table.put(team2, table.get(team2) + 3);
        } else {
            table.put(team1, table.get(team1) + 1);
            table.put(team2, table.get(team2) + 1);
        }
    }

    private static String[] parseTeamScore(String input) {
        input = input.trim();
        int lastSpace = input.lastIndexOf(' ');
        String teamName = input.substring(0, lastSpace).trim();
        String score = input.substring(lastSpace + 1).trim();
        return new String[]{teamName, score};
    }

    // prints ranks; teams with equal points share the same displayed rank
    private static void printRankingWithTies(List<Map.Entry<String, Integer>> ranking) {
        int displayedRank = 0;
        Integer prevPoints = null;
        for (int i = 0; i < ranking.size(); i++) {
            Map.Entry<String, Integer> e = ranking.get(i);
            if (i == 0) {
                displayedRank = 1;
            } else {
                if (!e.getValue().equals(prevPoints)) {
                    displayedRank = i + 1;
                }
            }
            System.out.println(displayedRank + ". " + e.getKey() + " " + e.getValue());
            prevPoints = e.getValue();
        }
    }
}
