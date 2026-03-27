package reseauelec;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GenerateursMaisonsTest {

    @Test
    public void testGenerateurEqualsHashCode() {
        Generateurs g1 = new Generateurs("G1", 50);
        Generateurs g2 = new Generateurs("g1", 60);
        assertEquals(g1, g2);
        assertEquals(g1.hashCode(), g2.hashCode());
    }

    @Test
    public void testSetCapaciteAndGetters() {
        Generateurs g = new Generateurs("Gx", 30);
        assertEquals("Gx", g.getNom());
        assertEquals(30, g.getCapaciteMax());
        g.setCapacite(45);
        assertEquals(45, g.getCapaciteMax());
    }
}
