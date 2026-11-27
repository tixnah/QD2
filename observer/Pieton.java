/* Compiler avec : 
    javac observer/Pieton.java
*/

package observer;

// Pieton.java
public class Pieton implements Observer {
	private String id;

	public Pieton(String id) {
		this.id = id;
	}

	@Override
	public void update(TrafficLightState state) {
		switch (state) {
			case RED:
				System.out.println("Pedestrian " + id + " crosses.");
				break;
			case GREEN:
				System.out.println("Pedestrian " + id + " waits.");
				break;
			case YELLOW:
				System.out.println("Pedestrian " + id + " gets ready.");
				break;
		}
	}
}
