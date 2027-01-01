import ir.aut.todo.Main;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;

public class FixedReplay {
    public static void main(String[] args) throws IOException {
        var clock = Clock.fixed(Instant.parse("2028-02-28T12:00:00Z"), ZoneOffset.UTC);
        var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        Main.create(clock).cli(in, out, null).run();
    }
}
