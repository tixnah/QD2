/* Compiler avec : 
    javac observer/Car.java
*/

package observer;

// Car.java
public class Car implements Observer {
	private String id;

	public Car(String id) {
		this.id = id;
	}
	@Override
	public void update(TrafficLightState state) {
		switch (state) {
			case RED:
				System.out.println("Car " + id + " stops.");
				break;
			case GREEN:
				System.out.println("Car " + id + " goes.");
				break;
			case YELLOW:
				System.out.println("Car " + id + " prepares to stop.");
				break;
		}
	}
}
