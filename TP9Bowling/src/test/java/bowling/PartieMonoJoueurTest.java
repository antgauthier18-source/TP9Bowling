package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PartieMonoJoueurTest {

	private PartieMonoJoueur partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMonoJoueur();
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = {
			"20x0                                      | 0   | true",
			"20x1                                      | 20  | true",
			"7 3 3                                     | 16  | false",
			"10                                        | 10  | false",
			"10 3 4                                    | 24  | false",
			"10 10 4 3                                 | 48  | false",
			"21x5                                      | 150 | true",
			"12x10                                     | 300 | true",
			"10 7 3 9 0 10 0 8 8 2 0 6 10 10 10 8 1    | 167 | true",
			"8x3 10 7 3 6x0 3x10                       | 84  | true",
			"18x0 5 5 7                                | 17  | true",
			"18x0 10 10 3                              | 23  | true",
			"18x0 10 3 4                               | 17  | true",
			"18x0 3 4                                  | 7   | true",
			"9x10                                      | 240 | false"
	})
	void scoreEtFinDePartie(String lancers, int scoreAttendu, boolean termineeAttendue) {
		jouer(lancers);
		assertEquals(scoreAttendu, partie.score());
		assertEquals(termineeAttendue, partie.estTerminee());
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = {
			"''            | 1  | 1",
			"3              | 1  | 2",
			"3 4            | 2  | 1",
			"10             | 2  | 1",
			"7 3            | 2  | 1",
			"9x10           | 10 | 1",
			"18x0 5 5       | 10 | 3",
			"18x0 10        | 10 | 2",
			"18x0 10 10     | 10 | 3",
			"18x0 3 4       | 0  | 0",
			"12x10          | 0  | 0"
	})
	void positionDansLaPartie(String lancers, int tourAttendu, int lancerAttendu) {
		jouer(lancers);
		assertEquals(tourAttendu, partie.numeroTourCourant());
		assertEquals(lancerAttendu, partie.numeroProchainLancer());
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = {
			"''            | 3  | true",
			"3             | 4  | false",
			"''            | 10 | false",
			"7             | 3  | false",
			"18x0          | 10 | true",
			"18x0 10       | 10 | true",
			"18x0 10 10   | 10 | false",
			"18x0 5        | 5  | true",
			"18x0 5 5      | 3  | false",
			"18x0 3        | 4  | false"
	})
	void lancerRetourneVraiSiLeJoueurDoitRelancer(String lancers, int quilles, boolean relanceAttendue) {
		jouer(lancers);
		assertEquals(relanceAttendue, partie.enregistreLancer(quilles));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = {
			"''            | -1",
			"''            | 11",
			"6             | 5",
			"7             | 4",
			"18x0 6        | 5",
			"18x0 10 3     | 8"
	})
	void lancerInvalideRefuseEtSansEffet(String lancers, int quillesInvalides) {
		jouer(lancers);
		int scoreAvant = partie.score();
		int lancerAvant = partie.numeroProchainLancer();

		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(quillesInvalides));

		assertEquals(scoreAvant, partie.score());
		assertEquals(lancerAvant, partie.numeroProchainLancer());
	}

	@ParameterizedTest
	@CsvSource({ "20x0", "12x10", "18x0 3 4", "18x0 5 5 7" })
	void aucunLancerApresLaFinDeLaPartie(String lancers) {
		jouer(lancers);
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(0));
	}

	@Test
	void unTourTermineRefuseUnNouveauLancer() {
		Tour tour = new Tour(1, new Tour(2, null));
		tour.enregistreLancer(10);
		assertThrows(IllegalStateException.class, () -> tour.enregistreLancer(1));
	}

	@Test
	void unTourTermineNAPlusDeProchainLancer() {
		Tour tour = new Tour(1, new Tour(2, null));
		tour.enregistreLancer(10);
		assertEquals(0, tour.numeroProchainLancer());
	}

	private void jouer(String lancers) {
		for (String element : lancers.trim().split("\\s+")) {
			if (element.isEmpty()) {
				continue;
			}
			String[] morceaux = element.split("x");
			int fois = morceaux.length == 2 ? Integer.parseInt(morceaux[0]) : 1;
			int quilles = Integer.parseInt(morceaux[morceaux.length - 1]);
			for (int i = 0; i < fois; i++) {
				partie.enregistreLancer(quilles);
			}
		}
	}
}
