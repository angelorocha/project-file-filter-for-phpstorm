package app.projectfilefilter;

/** Standalone tests for the SDK-independent filtering algorithm. */
public final class FilterSnapshotTest {
    private static int assertions;
    private static void check(boolean value, String message) {
        assertions++;
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var b = new FilterSnapshot.Builder("  ReCoVeRy  ");
        b.add("client_closeRecovery.js", "C:/ExampleProject/client/client_closeRecovery.js");
        b.add("client_closeRecovery.js", "C:/ExampleProject/client/client_closeRecovery.js");
        b.add("recovery.txt", "C:/ExampleProject/docs/recovery.txt");
        b.add("validate.js", "C:/ExampleProject/client/validate.js");
        b.add("other.js", "C:/ExampleProject/recovery/other.js");
        var s = b.build();
        check(s.active(), "Active query");
        check(s.query().equals("recovery"), "Case and whitespace normalization");
        check(s.files().size() == 2, "Deduplicated matching files");
        check(s.includes("C:/ExampleProject/client/client_closeRecovery.js", false), "Partial file match");
        check(s.includes("C:/ExampleProject/client", true), "Matching parent");
        check(s.includes("C:/ExampleProject/docs", true), "Second parent");
        check(s.includes("C:/ExampleProject", true), "Root retained");
        check(!s.includes("C:/ExampleProject/client/validate.js", false), "Unrelated sibling hidden");
        check(!s.includes("C:/ExampleProject/recovery", true), "Directory name alone does not match");
        check(FilterSnapshot.EMPTY.includes("anything", false), "Clearing restores visibility");
        check(new FilterSnapshot.Builder("missing").build().files().isEmpty(), "No results");
        var linux = new FilterSnapshot.Builder(".php");
        linux.add("index.PHP", "/var/www/index.PHP");
        check(linux.build().includes("/", true), "Unix ancestors");
        try { s.files().clear(); throw new AssertionError("Mutable result"); }
        catch (UnsupportedOperationException expected) { assertions++; }
        System.out.println("PASS: " + assertions + " assertions");
    }
}
