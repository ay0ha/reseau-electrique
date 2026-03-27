// Classe servant d'outil de diagnostic rapide pour s'assurer que le programme fonctionne correctement.
// Elle exécute une série de tests unitaires sans avoir besoin de JUnit

package reseauelec;

public class TestRunner {
    
    // Exécute tous les tests unitaires séquentiellement.
    public static void main(String[] args) { 
        int failed = 0; 
        System.out.println("Running lightweight tests (no JUnit)...");
        try {
            testCalculS1();
            System.out.println("testCalculS1: PASS");
        } catch (AssertionError e) {
            failed++;
            System.out.println("testCalculS1: FAIL -> " + e.getMessage());
        }

        try {
            testCalculS2();
            System.out.println("testCalculS2: PASS");
        } catch (AssertionError e) {
            failed++;
            System.out.println("testCalculS2: FAIL -> " + e.getMessage());
        }

        try {
            testMaisonEquals();
            System.out.println("testMaisonEquals: PASS");
        } catch (AssertionError e) {
            failed++;
            System.out.println("testMaisonEquals: FAIL -> " + e.getMessage());
        }

        try {
            testGenerateurGetters();
            System.out.println("testGenerateurGetters: PASS");
        } catch (AssertionError e) {
            failed++;
            System.out.println("testGenerateurGetters: FAIL -> " + e.getMessage());
        }

        if (failed == 0)
            System.out.println("All lightweight tests passed.");
        else
            System.out.println(failed + " lightweight tests FAILED.");
        System.exit(failed == 0 ? 0 : 2);
    }

    // Vérifie que la méthode de calcul de coût retourne bien la valeur attendue.
    private static void testCalculS1() {
        Reseau r = new Reseau();
        r.ajoutGenerateur("G1", 60);
        r.ajoutGenerateur("G2", 60);

        r.gestionMaison("M1", Consommation.FORTE); // 40
        r.gestionMaison("M2", Consommation.FORTE); // 40
        r.gestionMaison("M3", Consommation.NORMAL); // 20
        r.gestionMaison("M4", Consommation.BASSE); // 10

        Generateurs g1 = r.trouverGenerateur("G1");
        Generateurs g2 = r.trouverGenerateur("G2");
        Maisons m1 = r.trouverMaison("M1");
        Maisons m2 = r.trouverMaison("M2");
        Maisons m3 = r.trouverMaison("M3");
        Maisons m4 = r.trouverMaison("M4");

        r.ajouterConnexion(m1, g1);
        r.ajouterConnexion(m3, g1);
        r.ajouterConnexion(m2, g2);
        r.ajouterConnexion(m4, g2);

        double cout = r.calculerCoutGlobal(10);
        double expected = 1.0 / 6.0;
        if (Math.abs(cout - expected) > 1e-6)
            throw new AssertionError("expected ~" + expected + " but got " + cout);
    }

    // Vérifie que le calcul de coût gère correctement les pénalités de surcharge
    private static void testCalculS2() {
        Reseau r = new Reseau();
        r.ajoutGenerateur("G1", 60);
        r.ajoutGenerateur("G2", 60);

        r.gestionMaison("M1", Consommation.FORTE); // 40
        r.gestionMaison("M2", Consommation.FORTE); // 40
        r.gestionMaison("M3", Consommation.NORMAL); // 20
        r.gestionMaison("M4", Consommation.BASSE); // 10

        Generateurs g1 = r.trouverGenerateur("G1");
        Generateurs g2 = r.trouverGenerateur("G2");
        Maisons m1 = r.trouverMaison("M1");
        Maisons m2 = r.trouverMaison("M2");
        Maisons m3 = r.trouverMaison("M3");
        Maisons m4 = r.trouverMaison("M4");

        r.ajouterConnexion(m1, g2);
        r.ajouterConnexion(m2, g2);
        r.ajouterConnexion(m3, g1);
        r.ajouterConnexion(m4, g2);

        double cout = r.calculerCoutGlobal(10);
        double expected = 6.166;
        if (Math.abs(cout - expected) > 1e-2)
            throw new AssertionError("expected ~" + expected + " but got " + cout);
    }

    // Teste la méthode equals pour s'assurer que deux objets Maison portant le même nom (peu importe la casse) sont bien considérés comme identiques.
    private static void testMaisonEquals() {
        Maisons m1 = new Maisons("Ma1", Consommation.BASSE);
        Maisons m2 = new Maisons("ma1", Consommation.NORMAL);
        if (!m1.equals(m2))
            throw new AssertionError("Maisons should be equal ignoring case");
        if (m1.hashCode() != m2.hashCode())
            throw new AssertionError("HashCodes should match");
    }

    // Valide le bon fonctionnement du constructeur, des getters et du setter de la classe Generateurs.
    private static void testGenerateurGetters() {
        Generateurs g = new Generateurs("Gx", 30);
        if (!"Gx".equals(g.getNom()))
            throw new AssertionError("getNom mismatch");
        if (g.getCapaciteMax() != 30)
            throw new AssertionError("getCapaciteMax mismatch");
        g.setCapacite(45);
        if (g.getCapaciteMax() != 45)
            throw new AssertionError("setCapacite failed");
    }
}
