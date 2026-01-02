package fr.univamu.solver;

public class ReduceAndCheckIntervalsStrategy extends DefaultStrategy{
    public ReduceAndCheckIntervalsStrategy(Reducer reducer, Checker checker) {
        super(reducer,checker);

    }

    public boolean before() {
        reducer.reduce(false);
        return checker.checkConstraints();
    }
}
