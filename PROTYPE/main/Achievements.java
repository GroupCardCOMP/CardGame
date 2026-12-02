package main;
import java.io.IOException;
import java.util.List;

// Store the name, description, and progress of an achievement

public final class Achievements {
    public static class Milestone {
        private final String name, description;
        private final int progress, target;

        public Milestone(String name, String description, int progress, int target) {
            this.name = name;
            this.description = description;
            this.progress = progress;
            this.target = target;
        }
        public String name() { return name; }
        public String description() { return description; }
        public int progress() { return progress; }
        public int target() { return target; }
        public boolean unlocked() { return progress >= target; }
    }
    public static List<Milestone> load(String user) throws IOException {
        PlayerStats s = PlayerStats.load(user);
        return List.of(new Milestone("First Victory", "Win one match", s.wins(), 1),
            new Milestone("Experienced Fighter", "Win ten matches", s.wins(), 10),
            new Milestone("Master Fighter", "Win fifty matches", s.wins(), 50),
            new Milestone("Veteran", "Complete twenty matches", s.games(), 20));
    }
}