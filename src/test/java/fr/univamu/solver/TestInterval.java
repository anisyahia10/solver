package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class TestInterval {

	private List<Interval> buildAllNotEmptyIntervals(int min, int max) {
		List<Interval> intervalList = new ArrayList<>();
		for (int i=min;i<=max;i++){
			for (int j=i;j<=max;j++){
				intervalList.add(new Interval(i,j));
			}
		}
		return intervalList;

	}



	private Interval exploreOperation(//
									  BiFunction<Integer, Integer, Integer> operation, //
									  Interval a, Interval b) {
		int min = Integer.MAX_VALUE;
		int max = Integer.MIN_VALUE;



		for (int i=a.getMin();i<=a.getMax();i++){
			for (int j=b.getMin();j<=b.getMax();j++){
				try {
					int m = operation.apply(i,j);
					if (m<min)  min = m;
					if (m>max) max =m;
				}catch (ArithmeticException exception){


				}



			}
		}

		return new Interval(min,max);
	}


	private void testBiOperation(
			BiFunction<Integer, Integer, Integer> intOp,
			BiFunction<Interval, Interval, Interval> intervalOp,
			String name) {

		List<Interval> intervalList = buildAllNotEmptyIntervals(-8,8);
		intervalList.add(new Interval(1,0));

		for (Interval a:intervalList){
			for (Interval b:intervalList){
				Interval actuel = exploreOperation(intOp,a,b);
				Interval expected = intervalOp.apply(a,b);
				assertEquals(expected.toString(),actuel.toString(),name);
			}
		}


	}

	@Test
	void testAllOperations() {

		testBiOperation((x, y) -> x + y, (a, b) -> a.add(b), "add");
		testBiOperation((x, y) -> x - y, (a, b) -> a.sub(b), "sub");
		testBiOperation((x, y) -> x * y, (a, b) -> a.mul(b), "mul");
		testBiOperation((x, y) -> x / y, (a, b) -> a.div(b), "div");
	}



	@Test
	void testBuildAllNotEmptyIntervals(){
		var i = new Interval(0, 9);
		assertEquals(55,buildAllNotEmptyIntervals(i.getMin(),i.getMax()).size());
	}


	@Test
	void testEmpty() {
		var i = new Interval(20, 10);
		assertTrue(i.isEmpty());
	}

	@Test
	void testFixed() {
		var i = new Interval(20, 20);
		assertTrue(i.isOneValue());
	}

	@Test
	void testAdd() {
		var a = new Interval(20, 30);
		var b = new Interval(-33, -5);
		assertEquals("[-13,25]", a.add(b).toString());

		var v1= new Interval(3,10);
		var v2 = new Interval(-5,0);
		assertEquals("[-2,10]",exploreOperation(
				(integer1, integer2) -> integer2+integer1,v1,v2).toString()
		);
	}

	@Test
	void testSub(){
		var a = new Interval(1,10);
		var b = new Interval(3,5);

		assertEquals("[-4,7]", a.sub(b).toString());
	}

	@Test
	void testMul(){
		var a = new Interval(1,10);
		var b = new Interval(3,5);

		assertEquals("[3,50]", a.mul(b).toString());
	}

	@Test
	void testDiv(){
		var a = new Interval(1,10);
		var b = new Interval(2,5);

		assertEquals("[0,5]", a.div(b).toString());

		var v1= new Interval(-10,10);
		var v2 = new Interval(-2,2);
		assertEquals("[-10,10]",exploreOperation(
				(integer1, integer2) -> integer1/integer2,v1,v2).toString()
		);
	}

	@Test
	void testBuildAllNotEmptyIntervalsAdd(){
		List<Interval> intervalList = buildAllNotEmptyIntervals(-8,8);
		intervalList.add(new Interval(1,0));

		for (Interval a:intervalList){
			for (Interval b:intervalList){
				Interval actuel = exploreOperation((integer1, integer2)-> integer2+integer1,a,b);
				Interval expected = a.add(b);
				assertEquals(expected.toString(),actuel.toString());
			}
		}

	}



}
