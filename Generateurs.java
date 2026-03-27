// Les générateurs du réseau sont représentés dans cette classe.
// On ajoute les getters et un setter qu'on utilisera dans les prochaines classes du projet.

package reseauelec;

public class Generateurs {
	private String nom; // Stocke le nom du générateur.
	private int capaciteMax; // Stocke la capacité maximale du générateur.

	// Constructeur
	public Generateurs(String nom, int capaciteMax) {
		this.nom = nom;
		this.capaciteMax = capaciteMax;
	}

	// Getter retournant le nom d'un générateur
	public String getNom() {
		return nom; //
	}

	// Getter retournant la capacité maximale de production d'un générateur
	public int getCapaciteMax() {
		return capaciteMax;
	}

	// Méthode modifiant la capacité maximale d'un générateur.
	public void setCapacite(int capaciteMax) {
		this.capaciteMax = capaciteMax;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Generateurs other = (Generateurs) o;
		return nom != null && other.nom != null && nom.equalsIgnoreCase(other.nom);
	}

	@Override
	public int hashCode() {
		return nom == null ? 0 : nom.toLowerCase().hashCode();
	}

}