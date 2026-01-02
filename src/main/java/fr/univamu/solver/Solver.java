package fr.univamu.solver;

public class Solver implements ISolver {

    private long nodesCounter = 0;
    private long maxNodes = 1000_000_000L;
    private boolean verbose = true;


    Problem problem;
    ProblemBuilder problembuilder;
    Solutions solutions;
    Checker checker;
    private IStrategy strategy;
    final private Reducer reducer;


    public Solver(){
        problembuilder = new ProblemBuilder();
        problem = problembuilder.builder();
        solutions = new Solutions();
        checker = new Checker(problem);

        reducer = new Reducer(problem);
        this.strategy = new DefaultStrategy(reducer,checker);
    }



    public void setStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    public void reduceAndCheckIntervalsStrategy() {
        setStrategy(new ReduceAndCheckIntervalsStrategy(reducer,checker));
    }

    public void Alwaysreduce() {
        setStrategy(new AlwaysReduceStrategy(reducer,checker));
    }

    private void findSolutions() {
        if (++nodesCounter > maxNodes) {
            throw new IllegalStateException("too many nodes");
        }


        if (!strategy.check()) return;
        var v = strategy.chooseVariable();
        if (v == null) {
            solutions.affectsolution(problem.variables());

            return;
        }

        int min = v.getMin();
        int max = v.getMax();

        // Comment découper le domaine ?
        int step =strategy.step(v);
        strategy.backup();
        // explorer le domaine
        for (int value = min; value <= max; value += step) {



            v.init(value, Math.min(value + step - 1, max));


            if (checker.checkConstraintsForVariable(v)){
                findSolutions();
            }


            strategy.restore();


        }

        v.init(min, max);
    }

    public Variable newVar(String name, int min, int max) {

        return problembuilder.newVar(name,min,max);
    }

    public Variable newConstant(int value) {
        return problembuilder.newConstant(value);
    }


    public void addAllDiffRelation(Variable... variables) {

        problembuilder.addAllDiffRelation(variables);
    }

    public void addRelation(Variable a, String relation, int constant) {
        problembuilder.addRelation(a,relation,constant);
    }

    public void addRelation(Variable a, String relation, Variable b) {
        problembuilder.addRelation(a,relation,b);
    }

    public Variable expression(Object... terms) {

        return   problembuilder.expression(terms);
    }

    public long solve() {
        solutions.clear();
        this.nodesCounter = 0;

        if (!strategy.before()) return 0;
        findSolutions();

        if (verbose){
            solutions.affiche();
        }
        return solutions.count();
    }

    public Solutions getSolutions() {
        return solutions;
    }

    public long getNodesCounter() {
        return nodesCounter;
    }

    public void setMaxNodes(long maxNodes) {
        this.maxNodes = maxNodes;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

}

