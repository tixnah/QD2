package chainofresponsability.approbation;

import java.util.List;

/**
 * BONUS (section 4.6) : construit la chaîne à partir d'une liste ordonnée de
 * maillons plutôt que d'appels setSuccesseur(...) écrits en dur dans le code
 * client. La liste pourrait provenir d'un fichier de configuration ou d'une
 * base de données, sans que ce code n'ait besoin d'être modifié.
 */
public final class ConstructeurChaine {

	private ConstructeurChaine() {
	}

	public static ApprobateurFacture construire(List<ApprobateurFacture> maillons) {
		if (maillons == null || maillons.isEmpty()) {
			throw new IllegalArgumentException("La liste de maillons ne peut pas être vide.");
		}
		for (int i = 0; i < maillons.size() - 1; i++) {
			maillons.get(i).setSuccesseur(maillons.get(i + 1));
		}
		return maillons.get(0);
	}
}
