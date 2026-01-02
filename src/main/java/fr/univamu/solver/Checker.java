package fr.univamu.solver;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Checker {
    private Problem problem;
    private  Map<Variable, List<Constraint>> associationsVariablesConstraints;

    public Checker(Problem problem){
        this.problem = problem;
        associationsVariablesConstraints=new HashMap<>();
        buildAssociationsVariablesConstraints();

    }
    public Problem getProblem(){
        return problem;
    }



    public boolean checkConstraintsForVariable(Variable var) {


        List<Constraint> relatedConstraints = associationsVariablesConstraints.get(var);
        if (relatedConstraints == null) return true;
        for (Constraint c : relatedConstraints) {
            if (!checkConstraintIntervalsStrategy(c)) return false;
        }
        return true;
    }

    private void buildAssociationsVariablesConstraints() {
        for (Constraint constraint : problem.constraints()) {
            if (constraint.var1() != null)
                associationsVariablesConstraints.computeIfAbsent(constraint.var1(), k -> new ArrayList<>()).add(constraint);
            if (constraint.var2() != null)
                associationsVariablesConstraints.computeIfAbsent(constraint.var2(), k -> new ArrayList<>()).add(constraint);
            if (constraint.result() != null)
                associationsVariablesConstraints.computeIfAbsent(constraint.result(), k -> new ArrayList<>()).add(constraint);
        }
    }
    private int strategy = CHECK_INTERVALS_STRATEGY;
    private static final int CHECK_INTERVALS_STRATEGY = 1;
    private static final int REDUCE_AND_CHECK_INTERVALS_STRATEGY = 2;
    private long checkCounter = 0; // compteur de vérifications élémentaires

    public long getCheckCounter() {
        return checkCounter;
    }



    private boolean checkAddConstraintIntervalsStrategy(Constraint c) {
        return c.var1().add(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkMulConstraintIntervalsStrategy(Constraint c) {
        return c.var1().mul(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDivConstraintIntervalsStrategy(Constraint c) {
        return c.var1().div(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDiffConstraintIntervalsStrategy(Constraint c) {

        Variable v1 = c.var1();
        Variable v2 = c.var2();

        if (v1 == null || v2 == null) return true;

        return !(v1.isOneValue() && v2.isOneValue() && v1.getMin() == v2.getMin());
    }

    private boolean checkConstraintIntervalsStrategy(Constraint c) {
        return switch (c.type()) {
            case ADD -> checkAddConstraintIntervalsStrategy(c);
            case DIFF -> checkDiffConstraintIntervalsStrategy(c);
            case MUL -> checkMulConstraintIntervalsStrategy(c);
            case DIV -> checkDivConstraintIntervalsStrategy(c);
            default -> throw new IllegalArgumentException("bad constraint: " + c);
        };
    }


    private boolean checkConstraint(Constraint c) {
        checkCounter++;
        return switch (strategy) {

            case CHECK_INTERVALS_STRATEGY, REDUCE_AND_CHECK_INTERVALS_STRATEGY -> checkConstraintIntervalsStrategy(c);
            default -> throw new IllegalStateException("bad strategy: " + strategy);
        };
    }

    public boolean checkConstraints() {

        for (Constraint c : problem.constraints()) {
            if (!checkConstraint(c)) {
                return false;
            }
        }
        return true;
    }


}
