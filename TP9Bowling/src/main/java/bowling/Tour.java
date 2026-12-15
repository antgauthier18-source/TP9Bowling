package bowling;

import java.util.ArrayList;
import java.util.List;

public class Tour {

	private static final int NOMBRE_DE_QUILLES = 10;
	private static final int LANCERS_MAX_DERNIER_TOUR = 3;
	private static final int LANCERS_MAX_TOUR_ORDINAIRE = 2;

	private final int numero;
	private final Tour tourSuivant;
	private final List<Integer> lancers = new ArrayList<>();

	public Tour(int numero, Tour tourSuivant) {
		this.numero = numero;
		this.tourSuivant = tourSuivant;
	}

	public boolean enregistreLancer(int quillesAbattues) {
		if (estTermine()) {
			throw new IllegalStateException("Le tour " + numero + " est terminé");
		}
		int debout = quillesDebout();
		if (quillesAbattues < 0 || quillesAbattues > debout) {
			throw new IllegalArgumentException(
					"Nombre de quilles invalide : " + quillesAbattues + " (il reste " + debout + " quilles)");
		}
		lancers.add(quillesAbattues);
		return !estTermine();
	}

	public boolean estTermine() {
		if (estDernierTour()) {
			return lancers.size() == LANCERS_MAX_DERNIER_TOUR
					|| (lancers.size() == LANCERS_MAX_TOUR_ORDINAIRE && sommeLancers() < NOMBRE_DE_QUILLES);
		}
		return estUnStrike() || lancers.size() == LANCERS_MAX_TOUR_ORDINAIRE;
	}

	public int score() {
		return sommeLancers() + bonus();
	}

	public int numeroProchainLancer() {
		return estTermine() ? 0 : lancers.size() + 1;
	}

	public int getNumero() {
		return numero;
	}

	private boolean estDernierTour() {
		return tourSuivant == null;
	}

	private boolean estUnStrike() {
		return !lancers.isEmpty() && lancers.get(0) == NOMBRE_DE_QUILLES;
	}

	private boolean estUnSpare() {
		return !estUnStrike() && lancers.size() >= 2 && lancers.get(0) + lancers.get(1) == NOMBRE_DE_QUILLES;
	}

	private int sommeLancers() {
		int somme = 0;
		for (int quilles : lancers) {
			somme += quilles;
		}
		return somme;
	}

	private int quillesDebout() {
		int debout = NOMBRE_DE_QUILLES;
		for (int quilles : lancers) {
			debout -= quilles;
			if (debout == 0) {
				debout = NOMBRE_DE_QUILLES;
			}
		}
		return debout;
	}

	private int bonus() {
		if (estUnStrike()) {
			return sommeLancersSuivants(2);
		}
		if (estUnSpare()) {
			return sommeLancersSuivants(1);
		}
		return 0;
	}

	private int sommeLancersSuivants(int n) {
		int somme = 0;
		int restants = n;
		Tour tour = tourSuivant;
		while (tour != null && restants > 0) {
			for (int quilles : tour.lancers) {
				if (restants == 0) {
					break;
				}
				somme += quilles;
				restants--;
			}
			tour = tour.tourSuivant;
		}
		return somme;
	}
}
