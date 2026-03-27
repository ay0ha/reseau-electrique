// Classe principale qui permet de lancer le projet

package reseauelec;

public class Main {

    // Méthode main
    public static void main(String[] args) {

        Reseau reseau = new Reseau(); // Instance de la classe Reseau.
        Menu menu = new Menu(reseau); // Instance de la classe Menu.

        // Cas où l'on donne un fichier texte (argument)
        if (args.length >= 1) {
            String fichierSource = args[0]; // Récupère le chemin du fichier passé en argument
            int lambda = 10; // Valeur du lambda par défaut (si elle n'est pas spécifiée en ligne de
                             // commande)
            if (args.length >= 2) {
                try {
                    lambda = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    System.out.println(
                            "Le paramètre lambda doit être un entier. La valeur sera donc réglée à 10 par défaut.");
                }
            }

            menu.modeFichier(fichierSource, lambda);
        } else {
            // Cas ou aucun fichier texte est spécifié.
            System.out.println("Aucun fichier spécifié. Construction manuelle activée.");
            menu.menuConstruction();
        }
    }
}