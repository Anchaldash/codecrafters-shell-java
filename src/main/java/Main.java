import java.io.File;
import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;


public class Main {

    static class Job {
    int jobNumber;
    Process process;
    String command;

    Job(int jobNumber, Process process, String command) {
        this.jobNumber = jobNumber;
        this.process = process;
        this.command = command;
    }
}

    private static List<String> parseCommand(String input) {

    List<String> args = new ArrayList<>();
    StringBuilder current = new StringBuilder();

    boolean inSingleQuote = false;
    boolean inDoubleQuote = false;
    boolean escaping = false;

    for (int i = 0; i < input.length(); i++) {

        char c = input.charAt(i);

        if (escaping) {
            current.append(c);
            escaping = false;
            continue;
  }
        if (c == '\\') {

            if (!inSingleQuote && !inDoubleQuote) {
            escaping = true;
            continue;
            }

    if (inDoubleQuote && i + 1 < input.length()) {

        char next = input.charAt(i + 1);

        if (next == '"' || next == '\\') {
            current.append(next);
            i++;
            continue;
        }
    }
}

        if (c == '\'' && !inDoubleQuote) {
            inSingleQuote = !inSingleQuote;
        }
        else if (c == '"' && !inSingleQuote) {
            inDoubleQuote = !inDoubleQuote;
        }
        else if (Character.isWhitespace(c)
                && !inSingleQuote
                && !inDoubleQuote) {

            if (current.length() > 0) {
                args.add(current.toString());
                current.setLength(0);
            }
        }
        else {
            current.append(c);
        }
    }

    if (current.length() > 0) {
        args.add(current.toString());
    }

    return args;
}
private static void reapJobs(List<Job> jobs) {

    List<Job> completedJobs = new ArrayList<>();

    for (int i = 0; i < jobs.size(); i++) {

        Job job = jobs.get(i);

        if (!job.process.isAlive()) {

            String marker = " ";

            if (i == jobs.size() - 1) {
                marker = "+";
            } else if (i == jobs.size() - 2) {
                marker = "-";
            }

            String cmd = job.command;

            if (cmd.endsWith("&")) {
                cmd = cmd.substring(0, cmd.length() - 1).trim();
            }

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Done",
                cmd
            );

            completedJobs.add(job);
        }
    }

    jobs.removeAll(completedJobs);
}
   
    public static void main(String[] args) throws Exception {
         Scanner scanner = new Scanner(System.in);
         File currentDirectory = new File(System.getProperty("user.dir"));
         List<Job> jobs = new ArrayList<>();

    while (true) {

    reapJobs(jobs);

    System.out.print("$ ");
        String input = scanner.nextLine();
        if (input.equals("exit")) {
    break;
} 

else if (input.startsWith("echo ")) {

    List<String> parsed = parseCommand(input);
    
    
String outputFile = null;
String errorFile = null;
boolean appendOutput = false;
boolean appendError = false;


for (int i = 1; i < parsed.size(); i++) {

    if (parsed.get(i).equals(">") ||
    parsed.get(i).equals("1>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals(">>") ||
         parsed.get(i).equals("1>>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
    else if (parsed.get(i).equals("2>")) {

    errorFile = parsed.get(i + 1);
    appendError = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>>")) {

    errorFile = parsed.get(i + 1);
    appendError = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
}
if (errorFile != null) {
    new java.io.PrintWriter(errorFile).close();
}

    StringBuilder result = new StringBuilder();

for (int i = 1; i < parsed.size(); i++) {

    if (i > 1) {
        result.append(" ");
    }

    result.append(parsed.get(i));
}

    if (outputFile != null) {

    java.io.FileWriter fw =
        new java.io.FileWriter(outputFile, appendOutput);

java.io.PrintWriter writer =
        new java.io.PrintWriter(fw);

    writer.println(result.toString());
    writer.close();

} else {

    System.out.println(result.toString());
}
}
else if (input.equals("pwd")) {
    System.out.println(currentDirectory.getAbsolutePath());
}else if (input.equals("jobs")) {

    List<Job> completedJobs = new ArrayList<>();

    for (int i = 0; i < jobs.size(); i++) {

        Job job = jobs.get(i);

        String marker = " ";

        if (i == jobs.size() - 1) {
            marker = "+";
        } else if (i == jobs.size() - 2) {
            marker = "-";
        }

        if (job.process.isAlive()) {

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Running",
                job.command
            );

        } else {

            String cmd = job.command;

            if (cmd.endsWith("&")) {
                cmd = cmd.substring(0, cmd.length() - 1).trim();
            }

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Done",
                cmd
            );

            completedJobs.add(job);
        }
    }

    jobs.removeAll(completedJobs);
} else if (input.startsWith("cd ")) {

    String directory = input.substring(3);

File newDirectory;

if (directory.equals("~")) {

    String home = System.getenv("HOME");
    newDirectory = new File(home);

}
else if (directory.startsWith("/")) {

    newDirectory = new File(directory);

}
else {

    newDirectory = new File(currentDirectory, directory);

}
    newDirectory = newDirectory.getCanonicalFile();

    if (newDirectory.exists() && newDirectory.isDirectory()) {
        currentDirectory = newDirectory;
    } else {
        System.out.println("cd: " + directory + ": No such file or directory");
    }
} else if (input.startsWith("type ")) {

    String command = input.substring(5);

    if (command.equals("echo") ||
        command.equals("exit") ||
        command.equals("type")||
    command.equals("pwd") ||
    command.equals("cd")||
    command.equals("jobs")) {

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

    List<String> parsed = parseCommand(input);

    import java.io.File;
import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;


public class Main {

    static class Job {
    int jobNumber;
    Process process;
    String command;

    Job(int jobNumber, Process process, String command) {
        this.jobNumber = jobNumber;
        this.process = process;
        this.command = command;
    }
}

    private static List<String> parseCommand(String input) {

    List<String> args = new ArrayList<>();
    StringBuilder current = new StringBuilder();

    boolean inSingleQuote = false;
    boolean inDoubleQuote = false;
    boolean escaping = false;

    for (int i = 0; i < input.length(); i++) {

        char c = input.charAt(i);

        if (escaping) {
            current.append(c);
            escaping = false;
            continue;
  }
        if (c == '\\') {

            if (!inSingleQuote && !inDoubleQuote) {
            escaping = true;
            continue;
            }

    if (inDoubleQuote && i + 1 < input.length()) {

        char next = input.charAt(i + 1);

        if (next == '"' || next == '\\') {
            current.append(next);
            i++;
            continue;
        }
    }
}

        if (c == '\'' && !inDoubleQuote) {
            inSingleQuote = !inSingleQuote;
        }
        else if (c == '"' && !inSingleQuote) {
            inDoubleQuote = !inDoubleQuote;
        }
        else if (Character.isWhitespace(c)
                && !inSingleQuote
                && !inDoubleQuote) {

            if (current.length() > 0) {
                args.add(current.toString());
                current.setLength(0);
            }
        }
        else {
            current.append(c);
        }
    }

    if (current.length() > 0) {
        args.add(current.toString());
    }

    return args;
}
private static void reapJobs(List<Job> jobs) {

    List<Job> completedJobs = new ArrayList<>();

    for (int i = 0; i < jobs.size(); i++) {

        Job job = jobs.get(i);

        if (!job.process.isAlive()) {

            String marker = " ";

            if (i == jobs.size() - 1) {
                marker = "+";
            } else if (i == jobs.size() - 2) {
                marker = "-";
            }

            String cmd = job.command;

            if (cmd.endsWith("&")) {
                cmd = cmd.substring(0, cmd.length() - 1).trim();
            }

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Done",
                cmd
            );

            completedJobs.add(job);
        }
    }

    jobs.removeAll(completedJobs);
}
   
    public static void main(String[] args) throws Exception {
         Scanner scanner = new Scanner(System.in);
         File currentDirectory = new File(System.getProperty("user.dir"));
         List<Job> jobs = new ArrayList<>();

    while (true) {

    reapJobs(jobs);

    System.out.print("$ ");
        String input = scanner.nextLine();
        if (input.equals("exit")) {
    break;
} 

else if (input.startsWith("echo ")) {

    List<String> parsed = parseCommand(input);
    
    if (parsed.contains("|")) {

    int pipeIndex = parsed.indexOf("|");

    List<String> left =
            new ArrayList<>(parsed.subList(0, pipeIndex));

    List<String> right =
            new ArrayList<>(parsed.subList(pipeIndex + 1, parsed.size()));

    Process p1 =
            new ProcessBuilder(left)
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

    Process p2 =
            new ProcessBuilder(right)
                    .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

    Thread pipeThread = new Thread(() -> {
        try (
            var in = p1.getInputStream();
            var out = p2.getOutputStream()
        ) {
            in.transferTo(out);
        } catch (Exception e) {
        }
    });

    pipeThread.start();

    p1.waitFor();

    pipeThread.join();

    p2.getOutputStream().close();

    p2.waitFor();

    continue;
}
    
String outputFile = null;
String errorFile = null;
boolean appendOutput = false;
boolean appendError = false;


for (int i = 1; i < parsed.size(); i++) {

    if (parsed.get(i).equals(">") ||
    parsed.get(i).equals("1>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals(">>") ||
         parsed.get(i).equals("1>>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
    else if (parsed.get(i).equals("2>")) {

    errorFile = parsed.get(i + 1);
    appendError = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>>")) {

    errorFile = parsed.get(i + 1);
    appendError = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
}
if (errorFile != null) {
    new java.io.PrintWriter(errorFile).close();
}

    StringBuilder result = new StringBuilder();

for (int i = 1; i < parsed.size(); i++) {

    if (i > 1) {
        result.append(" ");
    }

    result.append(parsed.get(i));
}

    if (outputFile != null) {

    java.io.FileWriter fw =
        new java.io.FileWriter(outputFile, appendOutput);

java.io.PrintWriter writer =
        new java.io.PrintWriter(fw);

    writer.println(result.toString());
    writer.close();

} else {

    System.out.println(result.toString());
}
}
else if (input.equals("pwd")) {
    System.out.println(currentDirectory.getAbsolutePath());
}else if (input.equals("jobs")) {

    List<Job> completedJobs = new ArrayList<>();

    for (int i = 0; i < jobs.size(); i++) {

        Job job = jobs.get(i);

        String marker = " ";

        if (i == jobs.size() - 1) {
            marker = "+";
        } else if (i == jobs.size() - 2) {
            marker = "-";
        }

        if (job.process.isAlive()) {

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Running",
                job.command
            );

        } else {

            String cmd = job.command;

            if (cmd.endsWith("&")) {
                cmd = cmd.substring(0, cmd.length() - 1).trim();
            }

            System.out.printf(
                "[%d]%s  %-24s%s%n",
                job.jobNumber,
                marker,
                "Done",
                cmd
            );

            completedJobs.add(job);
        }
    }

    jobs.removeAll(completedJobs);
} else if (input.startsWith("cd ")) {

    String directory = input.substring(3);

File newDirectory;

if (directory.equals("~")) {

    String home = System.getenv("HOME");
    newDirectory = new File(home);

}
else if (directory.startsWith("/")) {

    newDirectory = new File(directory);

}
else {

    newDirectory = new File(currentDirectory, directory);

}
    newDirectory = newDirectory.getCanonicalFile();

    if (newDirectory.exists() && newDirectory.isDirectory()) {
        currentDirectory = newDirectory;
    } else {
        System.out.println("cd: " + directory + ": No such file or directory");
    }
} else if (input.startsWith("type ")) {

    String command = input.substring(5);

    if (command.equals("echo") ||
        command.equals("exit") ||
        command.equals("type")||
    command.equals("pwd") ||
    command.equals("cd")||
    command.equals("jobs")) {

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

    List<String> parsed = parseCommand(input);
    boolean background = false;

if (!parsed.isEmpty() &&
    parsed.get(parsed.size() - 1).equals("&")) {

    background = true;
    parsed.remove(parsed.size() - 1);
}

String command = parsed.get(0);

String outputFile = null;
String errorFile = null;
boolean appendOutput = false;
boolean appendError = false;

for (int i = 0; i < parsed.size(); i++) {

   if (parsed.get(i).equals(">") ||
    parsed.get(i).equals("1>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals(">>") ||
         parsed.get(i).equals("1>>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>")) {

    errorFile = parsed.get(i + 1);
    appendError = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>>")) {

    errorFile = parsed.get(i + 1);
    appendError = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
}
if (errorFile != null) {

    if (appendError) {
        new java.io.FileWriter(errorFile, true).close();
    } else {
        new java.io.PrintWriter(errorFile).close();
    }
}

    String pathEnv = System.getenv("PATH");
    String[] directories = pathEnv.split(File.pathSeparator);

    boolean found = false;

    for (String dir : directories) {

        File file = new File(dir, command);

        if (file.exists() && file.canExecute()) {


            ProcessBuilder pb =
        new ProcessBuilder(parsed);

pb.environment().put("PATH", pathEnv);

if (outputFile != null) {

    if (appendOutput) {
        pb.redirectOutput(
            ProcessBuilder.Redirect.appendTo(
                new File(outputFile)
            )
        );
    } else {
        pb.redirectOutput(new File(outputFile));
    }
}

if (errorFile != null) {

    if (appendError) {
        pb.redirectError(
            ProcessBuilder.Redirect.appendTo(
                new File(errorFile)
            )
        );
    } else {
        pb.redirectError(new File(errorFile));
    }
}

if (outputFile == null && errorFile == null) {
    pb.inheritIO();
}
else if (outputFile != null && errorFile == null) {
    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
}
else if (outputFile == null && errorFile != null) {
    pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
}Process process = pb.start();

if (background) {
int jobNumber;

if (jobs.isEmpty()) {

    jobNumber = 1;

} else {

    jobNumber = jobs.get(jobs.size() - 1).jobNumber + 1;
}
    Job job = new Job(
    jobNumber,
    process,
    input
);

jobs.add(job);

System.out.println(
    "[" + jobNumber + "] " +
    process.pid()
);


} else {

    process.waitFor();
}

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
    boolean background = false;

if (!parsed.isEmpty() &&
    parsed.get(parsed.size() - 1).equals("&")) {

    background = true;
    parsed.remove(parsed.size() - 1);
}

String command = parsed.get(0);

String outputFile = null;
String errorFile = null;
boolean appendOutput = false;
boolean appendError = false;

for (int i = 0; i < parsed.size(); i++) {

   if (parsed.get(i).equals(">") ||
    parsed.get(i).equals("1>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals(">>") ||
         parsed.get(i).equals("1>>")) {

    outputFile = parsed.get(i + 1);
    appendOutput = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>")) {

    errorFile = parsed.get(i + 1);
    appendError = false;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
else if (parsed.get(i).equals("2>>")) {

    errorFile = parsed.get(i + 1);
    appendError = true;

    parsed.remove(i + 1);
    parsed.remove(i);

    i--;
}
}
if (errorFile != null) {

    if (appendError) {
        new java.io.FileWriter(errorFile, true).close();
    } else {
        new java.io.PrintWriter(errorFile).close();
    }
}

    String pathEnv = System.getenv("PATH");
    String[] directories = pathEnv.split(File.pathSeparator);

    boolean found = false;

    for (String dir : directories) {

        File file = new File(dir, command);

        if (file.exists() && file.canExecute()) {


            ProcessBuilder pb =
        new ProcessBuilder(parsed);

pb.environment().put("PATH", pathEnv);

if (outputFile != null) {

    if (appendOutput) {
        pb.redirectOutput(
            ProcessBuilder.Redirect.appendTo(
                new File(outputFile)
            )
        );
    } else {
        pb.redirectOutput(new File(outputFile));
    }
}

if (errorFile != null) {

    if (appendError) {
        pb.redirectError(
            ProcessBuilder.Redirect.appendTo(
                new File(errorFile)
            )
        );
    } else {
        pb.redirectError(new File(errorFile));
    }
}

if (outputFile == null && errorFile == null) {
    pb.inheritIO();
}
else if (outputFile != null && errorFile == null) {
    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
}
else if (outputFile == null && errorFile != null) {
    pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
}Process process = pb.start();

if (background) {
int jobNumber;

if (jobs.isEmpty()) {

    jobNumber = 1;

} else {

    jobNumber = jobs.get(jobs.size() - 1).jobNumber + 1;
}
    Job job = new Job(
    jobNumber,
    process,
    input
);

jobs.add(job);

System.out.println(
    "[" + jobNumber + "] " +
    process.pid()
);


} else {

    process.waitFor();
}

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