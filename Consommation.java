// A l'aide d'une énumération on représente les différents niveaux de consommation tel que demandé dans la présentation du projet. 
// Chaque consommation est exprimée en kilowatt (kw).
// On ajoute aussi un constructeur et les getters.

package reseauelec;

public enum Consommation {
	BASSE(10), // Niveau de consommation de 10 kW
	NORMAL(20), // Niveau de consommation de 20 kW
	FORTE(40); // Niveau de consommation de 40 kW
	private final int consommation; // Stocke la valeur associée à chaque type de consommation
	
	// Constructeur
	private Consommation(int consommation){
		this.consommation=consommation;
	}
	
	// Getter retournant la valeur de la consommation
	public int getConso() {
		return consommation;
	}
	
	// Getter renvoyant le nom de la constante 
	public String getName() {
		return name();
	}
}