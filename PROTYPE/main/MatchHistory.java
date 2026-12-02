package main;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

public final class MatchHistory {
    private MatchHistory() {}
    // locate folder containing match records
    private static Path folder() { return Paths.get(System.getProperty("user.home"), "CardGameUsers", "match-history"); }
    // Build a seperate match history path for each username
    private static Path file(String user) {
        if (user == null || !user.matches("[A-Za-z0-9_-]+")) throw new IllegalArgumentException("Invalid username");
        return folder().resolve(user.toLowerCase(Locale.ROOT) + "-matches.txt");

    }
    // Append the match result and current timestamp to the history file
    public static synchronized void append(String user, String result) throws IOException {
        if (!Set.of("WIN", "LOSS", "DRAW").contains(result)) throw new IllegalArgumentException("Invalid result");
        Files.createDirectories(folder());
        Files.writeString(file(user), Instant.now() + "\t" + result + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    // Read saved matches or return and empty list for a new player
    public static synchronized List<String> read(String user) throws IOException {
        Path p = file(user);
        return Files.exists(p) ? Files.readAllLines(p)  : List.of();
    }
    // Count how many matches have the requested result
    public static int count(List<String> lines, String result) {
        int total = 0;
        for (String line : lines) {
            if (line.equals(result) || line.endsWith("\t" + result)) {
                total++;
            }
        }
        return total;
    }
    public static int wins(List<String> lines) { return count(lines, "WIN"); }
    public static int losses(List<String> lines) { return count(lines, "LOSS"); }
    // Find usernames that saved match history files
    public static List<String> players() throws IOException {
        if(!Files.isDirectory(folder())) return List.of();
        List<String> names = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(folder())) {
            for (Path path : files) {
                String name = path.getFileName().toString();
                if(Files.isRegularFile(path) && name.endsWith("-matches.txt")) {
                    String user = name.substring(0, name.length() - 12);
                    if (user.matches("[A-Za-z0-9_-]+")) names.add(user);
                }
            }
        }
        Collections.sort(names);
        return names;
    }
}