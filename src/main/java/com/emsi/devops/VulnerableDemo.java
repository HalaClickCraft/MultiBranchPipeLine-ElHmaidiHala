package com.emsi.devops;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Random;

/**
 * Classe contenant volontairement des vulnérabilités et mauvaises pratiques
 * pour le TP d'analyse SAST avec SonarQube.
 * NE PAS UTILISER EN PRODUCTION.
 */
public class VulnerableDemo {

    // Vulnérabilité 1 : Identifiants codés en dur (Hardcoded credentials)
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "SuperSecretPassword123!";
    private static final String API_KEY = "sk-live-hardcoded-example-key-99999";

    // Mauvaise pratique : Variable inutilisée
    private int unusedCounter = 0;

    // Vulnérabilité 2 : Injection SQL (concaténation directe dans une requête)
    public ResultSet findUserByUsername(Connection conn, String username) throws SQLException {
        String query = "SELECT * FROM users WHERE username = '" + username + "' AND password = '" + DB_PASSWORD + "'";
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(query);
    }

    // Vulnérabilité 3 : XSS réfléchi (donnée utilisateur insérée sans échappement HTML)
    public String renderGreetingHtml(String userInput) {
        return "<html><body><h1>Bonjour " + userInput + "</h1></body></html>";
    }

    // Vulnérabilité 4 : Algorithme de hachage faible (MD5)
    public String hashPasswordWeak(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    // Vulnérabilité 5 : Générateur pseudo-aléatoire non sécurisé pour un token
    public String generateResetToken() {
        Random random = new Random();
        return "TOKEN-" + random.nextInt(999999) + "-" + DB_USER;
    }

    // Vulnérabilité 6 : Injection de commande OS
    public Process runPingCommand(String host) throws IOException {
        return Runtime.getRuntime().exec("ping -c 1 " + host);
    }

    // Mauvaise pratique : Bloc catch vide et division potentielle par zéro
    public int divideUnsafe(int a, int b) {
        try {
            return a / b;
        } catch (Exception e) {
            // Exception ignorée volontairement
        }
        return 0;
    }

    public String getApiKeyPreview() {
        return API_KEY.substring(0, 7);
    }
}
