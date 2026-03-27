// Cette classe permet de modéliser les maisons du réseau.

package reseauelec;

public class Maisons {
	private String nom; // Stocke le nom d'une maison.
	private Consommation demande; // Stocke la consommation en kW d'une maison.

	// Constructeur
	public Maisons(String nom, Consommation demande) {
		this.nom = nom;
		this.demande = demande;
	}

	// Getter retournant le nom d'une maison
	public String getNom() {
		return nom;
	}

	// Getter donnant la consommation d'une maison
	public int getConso() {
		return demande.getConso();
	}

	// Getter retournant le nom du type de consommation
	public String getNomConsommation() {
		return demande.name();
	}

	// Setter modifiant le type de consommation de la maison
	public void setDemande(Consommation demande) {
		this.demande = demande;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		Maisons autres = (Maisons) o;
		return nom != null && autres.nom != null && nom.equalsIgnoreCase(autres.nom);
	}

	@Override
	public int hashCode() {
		return nom == null ? 0 : nom.toLowerCase().hashCode();
	}

}