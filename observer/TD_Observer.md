# TD Pattern

## Le patron de conception Observer

Le patron de conception *Observer* définit une dépendance un-vers-plusieurs entre objets : quand un objet (le *sujet*, ou *Subject*) change d'état, tous les objets qui dépendent de lui (les *observateurs*, ou *Observer*) sont automatiquement notifiés et mis à jour.

Le sujet ne connaît ses observateurs qu'à travers une interface commune (`Observer`), jamais à travers leurs classes concrètes. Il maintient une liste d'observateurs, qu'il peut faire grandir ou rétrécir dynamiquement grâce à `attach()` et `detach()`, et les notifie tous en une seule fois via `notifyObservers()`. Chaque observateur décide lui-même, dans sa propre méthode `update()`, comment réagir au changement — le sujet n'a aucune connaissance de cette logique.

Ce patron est très utile dès qu'un changement d'état doit se propager à un nombre variable d'objets sans les coupler entre eux : interfaces graphiques (un modèle notifie plusieurs vues), systèmes d'événements, ou ici, un feu de circulation qui doit informer plusieurs véhicules de son changement d'état.

![Diagramme UML du patron Observer](diag_observer.png)

Exemple du Observer dans un contexte de gestion de feu de circulation :

`TrafficLight` hérite de `Subject` et représente le sujet observé : son état (`TrafficLightState`, une énumération `RED`/`GREEN`/`YELLOW`) change au fil du temps via `changeState()`, ce qui déclenche automatiquement une notification à tous les observateurs attachés. `Car` implémente `Observer` : chaque voiture réagit à sa manière au changement d'état, sans que `TrafficLight` ait besoin de connaître l'existence de la classe `Car`.

### Observer.java

```java
package observer;

// Observer.java
public interface Observer {
	void update(TrafficLightState state);
}
```

### Subject.java

```java
package observer;

// Subject.java
import java.util.ArrayList;
import java.util.List;

public class Subject {
	private List<Observer> observers = new ArrayList<>();

	public void attach(Observer observer) {
		observers.add(observer);
	}

	public void detach(Observer observer) {
		observers.remove(observer);
	}

	public void notifyObservers(TrafficLightState state) {
		for (Observer observer : observers) {
			observer.update(state);
		}
	}
}
```

### TrafficLightState.java

```java
package observer;

// TrafficLightState.java
public enum TrafficLightState {
	RED, GREEN, YELLOW
}
```

### TrafficLight.java

```java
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
```

### Car.java

```java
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
```

### Main.java (version de départ)

```java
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
```

## Travail demandé

### 1. Identifier les rôles du patron

En vous appuyant sur le code fourni, associez chaque classe à son rôle dans le patron Observer :

- quelle classe/interface joue le rôle du sujet abstrait (*Subject*) ?
- quelle interface joue le rôle de l'observateur abstrait (*Observer*) ?
- quelle classe joue le rôle du sujet concret (*ConcreteSubject*) ?
- quelle classe joue le rôle de l'observateur concret (*ConcreteObserver*) ?
- quelle méthode déclenche la notification de tous les observateurs ?

**Réponse :**

- `Subject` joue le rôle du sujet abstrait : il conserve la liste des observateurs et fournit les méthodes pour les attacher, les détacher et les notifier.
- L'interface `Observer` joue le rôle de l'observateur abstrait. Elle définit la méthode `update()`.
- `TrafficLight` est le sujet concret (*ConcreteSubject*). Sa méthode `changeState()` met à jour l'état du feu et déclenche la notification.
- `Car` est l'observateur concret (*ConcreteObserver*) : elle implémente `Observer` et définit sa réaction dans `update()`.
- `changeState()` déclenche donc la notification à la suite d'un changement d'état ; `notifyObservers()` parcourt ensuite les observateurs et appelle `update()` sur chacun.

### 2. Ajouter un piéton

Sans modifier `Subject.java`, `TrafficLight.java`, `TrafficLightState.java` ni `Observer.java`, créez une nouvelle classe `Pieton` qui implémente `Observer`. Un piéton doit réagir différemment d'une voiture face au même changement d'état :

- quand le feu passe au rouge (les voitures s'arrêtent), le piéton traverse ;
- quand le feu passe au vert (les voitures avancent), le piéton attend ;
- quand le feu passe à l'orange, le piéton se tient prêt.

### 3. Modifier `Main.java`

Créez un ou plusieurs `Pieton` dans `Main.java` et attachez-les au `TrafficLight` aux côtés des voitures existantes, afin qu'ils soient notifiés en même temps que les `Car` à chaque changement d'état.

### 4. Question de réflexion

`TrafficLight` n'a eu besoin d'aucune modification pour prendre en compte les piétons. Pourquoi ? Quel principe de conception cela illustre-t-il, déjà rencontré dans le TD sur le patron Template Method ?

**Réponse :** `TrafficLight` notifie les objets via `Subject`, qui ne connaît que l'interface `Observer`. Comme `Pieton`, tout comme `Car`, implémente cette interface et fournit sa propre méthode `update()`, il peut être ajouté à la liste des observateurs sans modifier `TrafficLight`. C'est le **polymorphisme** : chaque objet réagit selon sa classe concrète lorsqu'on appelle `update()`. Cela illustre aussi le principe *ouvert/fermé* : on peut ajouter un nouveau type d'observateur sans modifier le code existant du sujet.

## Résultat attendu

```
Car 1 goes.
Car 2 goes.
Car 3 goes.
Pedestrian A waits.
Pedestrian B waits.
Car 1 prepares to stop.
Car 2 prepares to stop.
Car 3 prepares to stop.
Pedestrian A gets ready.
Pedestrian B gets ready.
Car 1 stops.
Car 2 stops.
Car 3 stops.
Pedestrian A crosses.
Pedestrian B crosses.
```
