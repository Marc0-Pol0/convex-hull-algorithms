package convexhull;

import java.util.*;
import java.io.*;

/**
 * WRITE DATA TO TEXTFILE AND TEST COMPLEXITY --> not very interesting
 */

/**
 * translates points to a text file, which Python will use later.
 * allows testing and plotting the complexity of the different algorithms
 */
public class ComplexityPlot {
	
	private ArrayList<Point> plot = new ArrayList<Point>();
	private String filename;
	
	public ComplexityPlot(String filename) {
		this.filename = "results/" + filename; // text files are written to results/
	}
	
	public void add(Point point) {
		plot.add(point);
	}
	
	public String toString() {
		String out="";
		for (Point point: this.plot) {
			out = out+point+"\n";
		}
		return out;
	}
	
	public void print() throws IOException {
		BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
		writer.write(this.toString());
		writer.close();
	}
	
	/**
	 * makes the plot of the execution-time comparison between all four datasets
	 * it write to a text file, and then you can run scripts/quad_plot.py to show it using Python
	 */
	public static void main(String args[]) throws IOException {
		AlgoPlotter[] plotters = new AlgoPlotter[] {
				new AlgoPlotter("A",10_000),
				new AlgoPlotter("B",1_000),
				new AlgoPlotter("C",1_000),
				new AlgoPlotter("D",1_000),				
		};
		int AVG,PTS;
		
		AVG=100;
		PTS=100;
		
		for (AlgoPlotter plotter: plotters) {
			System.out.println("Plotting "+plotter.type+"...");
			plotter.run(AVG, PTS);
		}
		System.out.println("OK");
		
		
	}
}

class AlgoPlotter {
	public String type;
	public ComplexityPlot sweep,main_algo;
	public Timer timer = new Timer();
	public int MAX;
	
	public AlgoPlotter(String datatype,int MAX) {
		type = datatype;
		sweep = new ComplexityPlot("sweep_"+type+".txt");
		main_algo = new ComplexityPlot("main_algo_"+type+".txt");
		this.MAX=MAX;
	}
	
	public Dataset dataset(int size) {
		if (type.equals("A")) {
			return new SquareDataset(size);
		}
		if (type.equals("B")) {
			return new UniformSquareDataset(size);
		}
		if (type.equals("C")) {
			return new DiskDataset(size);
		}
		return new CircleDataset(size);		
	}
	
	public void run(int AVG, int PTS) throws IOException {
		Dataset[] datasets;
		for (int N=10; N<MAX; N=N+MAX/PTS) {
			datasets=new Dataset[AVG];
			for (int i=0; i<AVG; i++) {
				datasets[i] = this.dataset(N);
			}
			
			timer.start();
			for(Dataset dataset: datasets) {
				dataset.sweep();
			}
			timer.stop();
			sweep.add(new Point(N,timer.ms()/AVG));
			timer.reset();
			for(Dataset dataset: datasets) {
				dataset.shuffle();
			}
			
			timer.start();
			for(Dataset dataset: datasets) {
				dataset.mbc();
			}
			timer.stop();
			main_algo.add(new Point(N,timer.ms()/AVG));
			timer.reset();			
		}
		
		sweep.print();
		main_algo.print();
	}
}
