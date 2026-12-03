package convexhull;

public class TriangleDataset extends Dataset {
	
	/**
	 * same as SquareDataset (dataset A), but with a triangle instead of a square
	 */
	public TriangleDataset(int size) {
		assert size>=4;
		size = size-4;
		
		//adding the corners
		this.add(new Point(0,0));
		this.add(new Point(0,1));
		this.add(new Point(1,0));
		
		//adding the rest of the points
		Point pt;
		for (int i=0; i<size; i++) {
			while (true) {
				pt = Point.random();
				if (pt.x+pt.y<1) {
					this.add(pt);
					break;
				}
			}
		}
		
		//rotating dataset
		double teta = Point.random().x*Math.PI*2;
		for (Point point:this.points) {
			double x=point.x, y=point.y;
			point.x = Math.cos(teta)*x+Math.sin(teta)*y;
			point.y = - Math.sin(teta)*x+Math.cos(teta)*y;
		}
		this.name = "E";
		
		//shuffling dataset
		this.shuffle();
	}
	
	public static void main(String args[]) throws InterruptedException {
		Dataset set = new TriangleDataset(100);
		set.sweep();
		set.show();
		Thread.sleep(2000);
		set.mbc();
		set.show();
	}
	
}
