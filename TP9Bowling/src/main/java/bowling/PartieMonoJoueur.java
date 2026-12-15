package bowling;

import java.util.ArrayList;
import java.util.List;

public class PartieMonoJoueur {

	private static final int NOMBRE_DE_TOURS = 10;

	private final List<Tour> tours = new ArrayList<>();

	public PartieMonoJoueur() {
		Tour tour = new Tour(NOMBRE_DE_TOURS, null);
		tours.add(0, tour);
		for (int numero = NOMBRE_DE_TOURS - 1; numero >= 1; numero--) {
			tour = new Tour(numero, tour);
			tours.add(0, tour);
		}
	}

	public boolean enregistreLancer(int nombreDeQuillesAbattues) {
		return tourCourant().enregistreLancer(nombreDeQuillesAbattues);
	}

	public int score() {
		int total = 0;
		for (Tour tour : tours) {
			total += tour.score();
		}
		return total;
	}

	public boolean estTerminee() {
		return tours.get(NOMBRE_DE_TOURS - 1).estTermine();
	}

	public int numeroTourCourant() {
		return estTerminee() ? 0 : tourCourant().getNumero();
	}

	public int numeroProchainLancer() {
		return estTerminee() ? 0 : tourCourant().numeroProchainLancer();
	}

	private Tour tourCourant() {
		return tours.stream()
				.filter(tour -> !tour.estTermine())
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("La partie est terminée"));
	}
}
