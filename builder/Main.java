package builder;

public class Main {
	public static void main() {
		Facture f = new Builder()
				.numero("F-2026-001")
				.client("Laboratoire Robotique SAS")
				.adresseLivraison("12 rue de Rivoli, 75001 Paris")
				.ajouterLigne("Jetson Orin Nano", 2, "249.00")
				.ajouterLigne("Capteur LiDAR", 1, "399.90")
				.build();

		System.out.println(f);
	}
}
