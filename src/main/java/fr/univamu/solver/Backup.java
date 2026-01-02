package fr.univamu.solver;

import java.util.HashMap;
import java.util.Map;

public class Backup {
    private final Problem problem;
    private final Map<Variable, Interval> savedDomains = new HashMap<>();

    public Backup(Problem problem) {
        this.problem = problem;
    }

    public void save() {
        savedDomains.clear();
        for (Variable v : problem.variables()) {
            savedDomains.put(v, new Interval(v.getMin(), v.getMax()));
        }
    }

    public void restore() {
        for (var entry : savedDomains.entrySet()) {
            Variable v = entry.getKey();
            Interval backup = entry.getValue();
            v.init(backup.getMin(), backup.getMax());
        }
    }
}
