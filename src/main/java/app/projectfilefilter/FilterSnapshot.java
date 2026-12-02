package app.projectfilefilter;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Immutable filename search result shared between the scanner and the project tree. */
public record FilterSnapshot(String query, Set<String> files, Set<String> directories) {
    public static final FilterSnapshot EMPTY = new FilterSnapshot("", Set.of(), Set.of());

    public FilterSnapshot {
        files = Set.copyOf(files);
        directories = Set.copyOf(directories);
    }

    public boolean active() { return !query.isEmpty(); }
    public boolean includes(String path, boolean directory) {
        return !active() || (directory ? directories : files).contains(path);
    }
    public static String normalize(String text) { return text.strip().toLowerCase(Locale.ROOT); }
    public static boolean matches(String name, String query) {
        return normalize(name).contains(query);
    }

    /** Collect matching files and all ancestors using VFS-style slash-separated paths. */
    public static final class Builder {
        private final String query;
        private final Set<String> files = new HashSet<>();
        private final Set<String> directories = new HashSet<>();
        public Builder(String query) { this.query = normalize(query); }
        public void add(String name, String path) {
            if (!matches(name, query) || !files.add(path)) return;
            int slash = path.lastIndexOf('/');
            while (slash >= 0) {
                String parent = slash == 0 ? "/" : path.substring(0, slash);
                if (!directories.add(parent) || slash == 0) break;
                slash = parent.lastIndexOf('/');
            }
        }
        public FilterSnapshot build() { return new FilterSnapshot(query, files, directories); }
    }
}
