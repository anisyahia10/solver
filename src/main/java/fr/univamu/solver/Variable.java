package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Variable extends Interval {

	static private long anonymousCounter = 0;
	final private String name;
	final private boolean named;

	private List<Consumer<Variable>> observers = new ArrayList<>();

	public void addObserver(Consumer<Variable> obs) {
		observers.add(obs);
	}
	// dans Variable.java
	@Override
	public void init(int newMin, int newMax) {
		int oldMin = getMin();
		int oldMax = getMax();

		// appeler la logique d'Interval pour initialiser
		super.init(newMin, newMax);

		// n'appeler notifyObservers que si le domaine a réellement changé
		if (oldMin != getMin() || oldMax != getMax()) {
			notifyObservers();
		}
	}


	private void notifyObservers() {
		for (var obs : observers) {
			obs.accept(this);
		}
	}

	public boolean reduce(int newMin, int newMax) {
		boolean modified = super.reduce(newMin, newMax);
		if (modified) notifyObservers();
		return modified;
	}


	public Variable() {
		named = false;
		name = "_" + (++anonymousCounter);
	}

	public Variable(String _name) {
		named = true;
		name = _name;
	}

	public int getFixedValue() {
		if (isOneValue()) {
			return (getMin());
		}
		throw new IllegalStateException("variable not fixed: " + this);
	}

	public String toString() {
		return (String.format("%s%s", this.name, super.toString()));
	}

	@Override
	public boolean equals(Object obj) {
		return super.equals(obj);
	}

	public String getName() {
		return name;
	}

	public boolean isNamed() {
		return named;
	}


	private List<Constraint> constraints = new ArrayList<>();

	public void addConstraint(Constraint c) {
		constraints.add(c);
	}

	public List<Constraint> getConstraints() {
		return constraints;
	}


}
