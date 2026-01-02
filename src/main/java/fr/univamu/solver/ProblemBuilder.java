package fr.univamu.solver;

import java.util.LinkedList;
import java.util.List;

public class ProblemBuilder {
    private final List<Constraint> constraints = new LinkedList<>();
    private final List<Variable> variables = new LinkedList<>();


    //variable

    public Variable newVar(int min, int max) {
        var v = new Variable();
        variables.add(v);
        v.init(min, max);
        return v;
    }

    public Variable newVar() {
        return newVar(Variable.MIN_VALUE, Variable.MAX_VALUE);
    }

    public Variable newVar(String name, int min, int max) {
        var v = new Variable(name);
        v.init(min, max);
        variables.add(v);
        return v;
    }


    public Variable newConstant(int value) {
        return newVar(value, value);
    }

    private void eq(Variable a, Variable b) {
        sub(newConstant(0), a, b); // 0 = A - B
    }

    private void gt(Variable a, Variable b) {
        sub(newVar(1, Variable.MAX_VALUE), a, b); // Z=A-B,Z>0
    }

    private void get(Variable a, Variable b) {
        sub(newVar(0, Variable.MAX_VALUE), a, b); // Z=A-B, Z>=0
    }

    private void lt(Variable a, Variable b) {
        gt(b, a);
    }

    private void let(Variable a, Variable b) {
        get(b, a);
    }

    private void diff(Variable a, Variable b) {
        Constraint c = new Constraint(Type.DIFF, null, a, b);
        constraints.add(c);
        a.addConstraint(c);
        b.addConstraint(c);

    }

    public ProblemBuilder addAllDiffRelation(Variable... variables) {
        for (int i = 0; i < variables.length; i++)
            for (int j = i + 1; j < variables.length; j++) {
                diff(variables[i], variables[j]);
            }
        return this;
    }


    //constraint

    private void add(Variable result, Variable a, Variable b) {
        Constraint c = new Constraint(Type.ADD, result, a, b);
        constraints.add(c);
        result.addConstraint(c);
        a.addConstraint(c);
        b.addConstraint(c);


    }

    private void sub(Variable result, Variable a, Variable b) {

        add(a, result, b);
    }

    private void mul(Variable result, Variable a, Variable b) {
        Constraint c = new Constraint(Type.MUL, result, a, b);
        constraints.add(c);
        result.addConstraint(c);
        a.addConstraint(c);
        b.addConstraint(c);

    }

    private void div(Variable result, Variable a, Variable b) {
        Constraint c = new Constraint(Type.DIV, result, a, b);
        constraints.add(c);
        result.addConstraint(c);
        a.addConstraint(c);
        b.addConstraint(c);

    }


    private Variable parseSimpleTerm(List<Object> terms) {
        var first = terms.removeFirst();
        if (first instanceof Variable var) {
            return var;
        }
        if (first instanceof Integer cst) {
            return this.newConstant(cst);
        }
        throw new IllegalArgumentException("bad expression: " + first);
    }

    private boolean parseToken(String token, List<Object> terms) {
        if (!terms.isEmpty()) {
            if (token.equals(terms.getFirst())) {
                terms.removeFirst();
                return true;
            }
        }
        return false;
    }

    private Variable parseMultiplicationTerm(List<Object> terms,Variable resultIfKnown) {
        var first = parseSimpleTerm(terms);
        if (parseToken("*", terms)) {
            var second = parseMultiplicationTerm(terms,null);
            var result = (resultIfKnown != null) ? resultIfKnown : newVar();
            mul(result, first, second);
            return result;
        }
        if (parseToken("/", terms)) {
            var second = parseMultiplicationTerm(terms,null);
            var result = (resultIfKnown != null) ? resultIfKnown : newVar();
            div(result, first, second);
            return result;
        }
        return first;
    }

    private Variable parseAdditionTerm(List<Object> terms,Variable resultIfKnown) {
        var first = parseMultiplicationTerm(terms,null);
        if (parseToken("+", terms)) {
            var second = parseAdditionTerm(terms,null);
            var result = (resultIfKnown != null) ? resultIfKnown : newVar();

            add(result, first, second);
            return result;
        }
        if (parseToken("-", terms)) {
            var second = parseAdditionTerm(terms,null);
            var result = (resultIfKnown != null) ? resultIfKnown : newVar();
            add(first, result, second);
            return result;
        }
        return first;
    }


    public ProblemBuilder addRelation(Variable a, String relation, int constant) {
        addRelation(a, relation, newConstant(constant));
        return this;
    }

    public ProblemBuilder addRelation(Variable a, String relation, Variable b) {
        // Si b est une constante, réduire directement le domaine de a
        if (b.getMin() == b.getMax()) {
            int c = b.getMin();
            switch (relation) {
                case "=" -> a.init(c, c);
                case ">" -> a.init(c + 1, a.getMax());
                case ">=" -> a.init(c, a.getMax());
                case "<" -> a.init(a.getMin(), c - 1);
                case "<=" -> a.init(a.getMin(), c);
                case "<>" -> diff(a, b);




            }
            return this;
        }

        // sinon comportement normal
        switch (relation) {
            case "=" -> eq(a, b);
            case ">" -> gt(a, b);
            case ">=" -> get(a, b);
            case "<" -> lt(a, b);
            case "<=" -> let(a, b);
            case "<>" -> diff(a, b);
            default -> throw new IllegalArgumentException("bad relation: " + relation);
        }
        return this;
    }



    public Variable expression(Object... terms) {
        var termsList = new LinkedList<>(List.of(terms));

        // On vérifie s’il y a une relation à la fin, comme "="
        int relIndex = -1;
        for (int i = 0; i < termsList.size(); i++) {
            Object obj = termsList.get(i);
            if (obj instanceof String s && (s.equals("=") || s.equals(">") || s.equals("<") || s.equals(">=") || s.equals("<="))) {
                relIndex = i;
                break;
            }
        }

        // Cas de base
        if (relIndex == -1) {
            var result = parseAdditionTerm(termsList, null);
            if (!termsList.isEmpty()) {
                throw new IllegalArgumentException("bad expression: " + termsList);
            }
            return result;
        }

        // Cas 2  separation de lexpression lefterm et righterm

        var relation = (String) termsList.get(relIndex);
        var leftTerms = new LinkedList<>(termsList.subList(0, relIndex));
        var right = (Variable) termsList.get(relIndex + 1);


        var leftResult = parseAdditionTerm(leftTerms, right);



        return right;
    }



    public Problem builder(){
        return new Problem(variables,constraints);
    }


}
