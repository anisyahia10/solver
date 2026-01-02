package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestBackup {

    @Test
    public void testSaveAndRestoreSingleVariable() {
        ProblemBuilder builder = new ProblemBuilder();
        Variable x = builder.newVar("x", 1, 10);
        Problem p = builder.builder();
        Backup backup = new Backup(p);

        // Sauvegarde initiale
        backup.save();

        // Modification du domaine
        x.init(3, 5);
        assertEquals(3, x.getMin());
        assertEquals(5, x.getMax());

        // Restauration
        backup.restore();
        assertEquals(1, x.getMin());
        assertEquals(10, x.getMax());
    }

    @Test
    public void testSaveAndRestoreMultipleVariables() {
        ProblemBuilder builder = new ProblemBuilder();
        Variable a = builder.newVar("A", 0, 5);
        Variable b = builder.newVar("B", 10, 20);
        Variable c = builder.newVar("C", -5, 5);
        Problem p = builder.builder();
        Backup backup = new Backup(p);

        // Sauvegarde initiale
        backup.save();

        // Modifications
        a.init(2, 3);
        b.init(12, 15);
        c.init(-3, 0);

        assertEquals(2, a.getMin());
        assertEquals(15, b.getMax());
        assertEquals(0, c.getMax());

        // Restauration
        backup.restore();

        assertEquals(0, a.getMin());
        assertEquals(5, a.getMax());
        assertEquals(10, b.getMin());
        assertEquals(20, b.getMax());
        assertEquals(-5, c.getMin());
        assertEquals(5, c.getMax());
    }

    @Test
    public void testRestoreWithoutSaveDoesNothing() {
        ProblemBuilder builder = new ProblemBuilder();
        Variable v = builder.newVar("V", 5, 9);
        Problem p = builder.builder();
        Backup backup = new Backup(p);

        // Pas de save() avant restore()
        v.init(7, 7);
        backup.restore();

        // Le domaine reste inchangé
        assertEquals(7, v.getMin());
        assertEquals(7, v.getMax());
    }

    @Test
    public void testSaveAfterChangesKeepsNewState() {
        ProblemBuilder builder = new ProblemBuilder();
        Variable v = builder.newVar("v", 1, 5);
        Problem p = builder.builder();
        Backup backup = new Backup(p);

        backup.save();
        v.init(2, 3);
        backup.save(); // Nouvelle sauvegarde de l’état modifié

        v.init(1, 1);
        backup.restore(); // Doit revenir à [2,3]
        assertEquals(2, v.getMin());
        assertEquals(3, v.getMax());
    }
}
