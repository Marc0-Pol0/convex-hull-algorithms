package convexhull;

import java.io.*;

//out tests


public class Experiments {
	
	public static void main(String args[]) throws IOException {
		//test_sort();
		//plot_sweep_sort(); //prints data to text-file
		//compare_sort_median(); //prints data to text-file
		compare_sweep_mbc();
		
	}
	
	public static void test_sort() {
		int N=100_000; //10_000_000 : Sweep for A : 7455.2012ms
		
		
		//proof that sorting inverted with sort method is ok
		Dataset set = new SquareDataset(N);
		Timer timer = new Timer();
		
		timer.start("Sorting");
		set.sortByX();
		timer.stop();
		timer.print();
		
		set=set.inverted();
		
		timer.start("Sorting inverted");
		set.sortByX();
		timer.stop();
		timer.print();
	}
	
	public static void plot_sweep_sort() throws IOException {
		int MAX=20_000;
		int AVG = 100;
		ComplexityPlot sort = new ComplexityPlot("sort.txt");
		ComplexityPlot sweep = new ComplexityPlot("sweep.txt");
		Timer timer = new Timer();
		
		for (int N=MAX/100; N<MAX; N=N+MAX/100) {
			Dataset[] sets = new Dataset[AVG];
			for (int i=0; i<AVG; i++) {
				sets[i]=new SquareDataset(N);
			}
			timer.start();
			for (int i=0; i<AVG; i++) {
				sets[i].sortByX();
			}
			timer.stop();
			sort.add(new Point(N,timer.ms()/AVG));
			
			for (int i=0; i<AVG; i++) {
				sets[i].shuffle();
			}
			
			timer.start();
			for (int i=0; i<AVG; i++) {
				sets[i].sweep();
			}
			timer.stop();
			sweep.add(new Point(N,timer.ms()/AVG));			
		}
		sort.print();
		sweep.print();
	}
	
	public static void compare_sort_median() throws IOException {
		int MAX=20_000;
		int AVG = 100;
		ComplexityPlot sort = new ComplexityPlot("sort-m.txt");
		ComplexityPlot median = new ComplexityPlot("s-median.txt");
		Timer timer = new Timer();
		
		for (int N=MAX/100; N<MAX; N=N+MAX/100) {
			Dataset[] sets = new Dataset[AVG];
			for (int i=0; i<AVG; i++) {
				sets[i]=new SquareDataset(N);
			}
			timer.start();
			for (int i=0; i<AVG; i++) {
				sets[i].sortByX();
			}
			timer.stop();
			sort.add(new Point(N,timer.ms()/AVG));
			
			for (int i=0; i<AVG; i++) {
				sets[i].shuffle();
			}
			
			timer.start();
			for (int i=0; i<AVG; i++) {
				Dataset.xMedian(sets[i].points);
			}
			timer.stop();
			median.add(new Point(N,timer.ms()/AVG));			
		}
		sort.print();
		median.print();
	}
	
	public static void size_hull() throws IOException {
		int MAX=10_000;
		int AVG = 100;
		ComplexityPlot hull = new ComplexityPlot("hull_size_C.txt");
		int count=0;
		
		for (int N=MAX/100; N<MAX; N=N+MAX/100) {
			Dataset[] sets = new Dataset[AVG];
			count=0;
			for (int i=0; i<AVG; i++) {
				sets[i]=new DiskDataset(N);
				sets[i].sweep();
				count = count + sets[i].sweep.size();
			}
			hull.add(new Point(N,count/AVG));			
		}
		hull.print();
	}
	
	public static void test_multiple_sort() {
		Dataset set = new SquareDataset(1_000_000);
		Timer timer = new Timer();
		
		timer.start();
		set.sortByX();
		timer.stop();
		timer.print();
		
		timer.start();
		set.sortByX();
		timer.stop();
		timer.print();
		
		set = set.inverted();
		timer.start();
		set.sortByX();
		timer.stop();
		timer.print();
	}
	
	public static void compare_sweep_mbc() {
		int N=100_000; //100_000_000 --> out of memory
		int AVG = 1000;
		Timer timer = new Timer();
		
		Dataset[] datasets=new Dataset[AVG];
		for (int i=0; i<AVG; i++) {
			datasets[i] = new TriangleDataset(N);
		}
		System.out.println("Dataset initialized !");
		
		timer.start();
		for(Dataset dataset: datasets) {
			dataset.sweep();
		}
		timer.stop();
		System.out.println("Sweep : "+String.format("%.4f", timer.ms()/AVG) + "ms");
		
		timer.reset();
		for(Dataset dataset: datasets) {
			dataset.shuffle();
		}
		
		timer.start();
		for(Dataset dataset: datasets) {
			dataset.mbc();
		}
		timer.stop();
		System.out.println("Main : "+String.format("%.4f", timer.ms()/AVG) + "ms");
		timer.reset();	
	}
	
	
}
