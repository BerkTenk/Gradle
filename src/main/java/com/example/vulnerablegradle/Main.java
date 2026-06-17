package com.example.vulnerablegradle;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        VulnerableService service = new VulnerableService(Path.of("data"));

        String username = args.length > 0 ? args[0] : "admin' OR '1'='1";
        String fileName = args.length > 1 ? args[1] : "../settings.gradle";
        String command = args.length > 2 ? args[2] : "whoami";

        System.out.println("SQL query: " + service.buildLoginQuery(username, "password"));
        System.out.println("File contents preview: " + service.readUserFile(fileName));
        System.out.println("Command exit code: " + service.runDiagnostics(command));
        System.out.println("Legacy hash: " + service.legacyPasswordHash("secret"));
    }
}
