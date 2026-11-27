package observer;

// Main.java
public class Main {
	public static void main(String[] args) {
		TrafficLight trafficLight = new TrafficLight();

		Car car1 = new Car("1");
		Car car2 = new Car("2");
		Car car3 = new Car("3");

		trafficLight.attach(car1);
		trafficLight.attach(car2);
		trafficLight.attach(car3);

		trafficLight.changeState(TrafficLightState.GREEN);
		trafficLight.changeState(TrafficLightState.YELLOW);
		trafficLight.changeState(TrafficLightState.RED);
	}
}

