package reseauelec;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ReseauTest {

    @Test
    public void testCalculExampleInstance_S1() {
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
        // Expected ~ 1/6 = 0.166666...
        assertEquals(1.0 / 6.0, cout, 1e-6, "Le coût calculé pour l'instance S1 doit être environ 1/6");
    }

    @Test
    public void testCalculExampleInstance_S2() {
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

        // S2 configuration from guide: M1->G2, M2->G2, M3->G1, M4->G2
        r.ajouterConnexion(m1, g2);
        r.ajouterConnexion(m2, g2);
        r.ajouterConnexion(m3, g1);
        r.ajouterConnexion(m4, g2);

        double cout = r.calculerCoutGlobal(10);
        // Expected approx 6.166... (allow tolerance)
        assertEquals(6.166, cout, 1e-2, "Le coût calculé pour l'instance S2 doit être environ 6.166");
    }

    @Test
    public void testMaisonEqualsHashCode() {
        Maisons m1 = new Maisons("Ma1", Consommation.BASSE);
        Maisons m2 = new Maisons("ma1", Consommation.NORMAL);
        assertEquals(m1, m2, "Les maisons avec le même nom (diff case) doivent être égales");
        assertEquals(m1.hashCode(), m2.hashCode(), "Hash codes should be equal for same name regardless of case");
    }
}
