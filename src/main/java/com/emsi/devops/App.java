package com.emsi.devops;

/**
 * Application de démonstration pour le TP Jenkins Multibranch Pipeline (EMSI 5DDSIT).
 */
public class App {

    public String getEnvironment() {
        return "DEVELOPPEMENT (dev)";
    }

    public String getGreeting() {
        return "Hello DevOps & Multibranch Pipeline!";
    }

    public int add(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        App app = new App();
        System.out.println("==========================================");
        System.out.println("Environnement : " + app.getEnvironment());
        System.out.println(app.getGreeting());
        System.out.println("Test calcul (10 + 5) = " + app.add(10, 5));
        System.out.println("==========================================");
    }
}
