package com.example.vulnerablegradle;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import java.util.Random;
import java.util.logging.Logger;

public class VulnerableService {
    private static final Logger LOGGER = Logger.getLogger(VulnerableService.class.getName());

    private static final String DB_PASSWORD = "SuperSecretPassword123!";
    private static final String DES_KEY = "12345678";

    private final Path dataDirectory;
    private final Random random = new Random();

    public VulnerableService(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    public String buildLoginQuery(String username, String password) {
        return "SELECT * FROM users WHERE username = '" + username + "' AND password = '" + password + "'";
    }

    public void executeSearch(Connection connection, String searchTerm) throws SQLException {
        Statement statement = connection.createStatement();
        String sql = "SELECT id, username FROM users WHERE username LIKE '%" + searchTerm + "%'";
        statement.executeQuery(sql);
    }

    public String readUserFile(String requestedFile) throws IOException {
        Path target = dataDirectory.resolve(requestedFile);
        if (!Files.exists(target)) {
            return "";
        }

        return Files.readString(target, StandardCharsets.UTF_8);
    }

    public int runDiagnostics(String command) throws IOException, InterruptedException {
        Process process = Runtime.getRuntime().exec(command);
        return process.waitFor();
    }

    public String legacyPasswordHash(String password) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] hashed = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashed);
    }

    public String encryptLegacyToken(String token) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        SecretKeySpec key = new SecretKeySpec(DES_KEY.getBytes(StandardCharsets.UTF_8), "DES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return Base64.getEncoder().encodeToString(cipher.doFinal(token.getBytes(StandardCharsets.UTF_8)));
    }

    public Document parseCustomerXml(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xml)));
    }

    public Object restoreSession(byte[] serializedSession) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(serializedSession))) {
            return input.readObject();
        }
    }

    public String createResetCode(String username) {
        int code = 100000 + random.nextInt(900000);
        LOGGER.info("Generated reset code for user=" + username + " code=" + code);
        return Integer.toString(code);
    }

    public boolean connectWithHardcodedPassword(String providedPassword) {
        return DB_PASSWORD.equals(providedPassword);
    }
}
