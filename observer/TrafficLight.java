package observer;

// TrafficLight.java
public class TrafficLight extends Subject {
	private TrafficLightState state;

	public TrafficLight() {
		this.state = TrafficLightState.RED;
	}

	public void changeState(TrafficLightState newState) {
		this.state = newState;
		notifyObservers(newState);
	}

	public TrafficLightState getState() {
		return state;
	}
}

