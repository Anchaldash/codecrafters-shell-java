import java.io.File;
import java.util.Scanner;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws Exception {
         Scanner scanner = new Scanner(System.in);

    while (true) {
        System.out.print("$ ");
        String input = scanner.nextLine();
        if (input.equals("exit")) {
    break;
} else if (input.startsWith("echo ")) {
    System.out.println(input.substring(5));
}
else if (input.equals("pwd")) {
    System.out.println(System.getProperty("user.dir"));
} else if (input.startsWith("type ")) {

    String command = input.substring(5);

    if (command.equals("echo") ||
        command.equals("exit") ||
        command.equals("type")||
    command.equals("pwd")) {

        System.out.println(command + " is a shell builtin");

    } else {

        String pathEnv = System.getenv("PATH");
        String[] directories = pathEnv.split(File.pathSeparator);

        boolean found = false;

        for (String dir : directories) {

            File file = new File(dir, command);

            if (file.exists() && file.canExecute()) {
                System.out.println(command + " is " + file.getAbsolutePath());
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println(command + ": not found");
        }
    }
}
else {

    String[] parts = input.split(" ");
    String command = parts[0];

    String pathEnv = System.getenv("PATH");
    String[] directories = pathEnv.split(File.pathSeparator);

    boolean found = false;

    for (String dir : directories) {

        File file = new File(dir, command);

        if (file.exists() && file.canExecute()) {


            ProcessBuilder pb =
        new ProcessBuilder(Arrays.asList(parts));

pb.environment().put("PATH", pathEnv);

pb.inheritIO();

Process process = pb.start();
process.waitFor();

            found = true;
            break;
        }
    }

    if (!found) {
        System.out.println(input + ": command not found");
    }
}
    }
    }}