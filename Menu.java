// Cette classe gère l'interface utilisateur 
// Elle gère également les deux modes de fonctionnement (Construction manuelle et construction automatique)
// Enfin, elle gère la lecture des fichiers passés en argument

package reseauelec;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private Reseau reseau; // Stocke l'instance de la classe Reseau.
    private Scanner scanner; // Lit les entrées clavier de l'utilisateur dans les menus.
    
    // Constructeur
    public Menu(Reseau reseau) {
        this.reseau = reseau;
        this.scanner = new Scanner(System.in); 
    }
    
    // Méthode lançant le mode automatique en chargeant le fichier
    public void modeFichier(String cheminFichier, int lambda) {
        System.out.println("Fichier trouvé : Construction automatique à partir du fichier texte");
        System.out.println("Lecture du fichier : " + cheminFichier);
        System.out.println("Paramètre lambda : " + lambda);
        
        boolean lectureReussie = chargerReseauDepuisFichier(cheminFichier);
        
        if (lectureReussie) {
            if (!reseau.estValide()) {
                System.out.println("Erreur : Le réseau doit contenir au moins 1 maison et 1 générateur.");
                return;
            }
            ArrayList<Maisons> seules = reseau.getMaisonsNonConnectees();
            if (!seules.isEmpty()) {
                System.out.println("Certaines maisons ne sont pas connectées dans le fichier (" + seules.size() + ")");
                System.out.println("Fichier invalide");
                return;
            }
            
            System.out.println("Fichier valide");
            reseau.afficherReseau();
            menuAutomatique(lambda);
        } else {
            System.out.println("Echec du chargement du fichier.");
        }
    }
    
    // Méthode lisant le fichier texte ligne par ligne pour extraire les objets 
    private boolean chargerReseauDepuisFichier(String chemin) {
        int etatLecture = 0; 
        int numeroLigne = 0;
        
        try (Scanner fileScanner = new Scanner(new File(chemin))) {
            while (fileScanner.hasNextLine()) {
                String ligne = fileScanner.nextLine().trim();
                numeroLigne++;
                
                if (ligne.isEmpty()) continue;
                
                if (!ligne.endsWith(").") || !ligne.contains("(")) {
                    System.out.println("Erreur ligne " + numeroLigne + " : Syntaxe incorrecte. Attendu : type(arg1,arg2).");
                    return false;
                }
                
                int decoupage = ligne.indexOf('(');
                String type = ligne.substring(0, decoupage).trim();
                
                String contenu = ligne.substring(decoupage + 1, ligne.length() - 2);
                
                String[] args = contenu.split(",");
                
                if (args.length != 2) {
                     System.out.println("Erreur ligne " + numeroLigne);
                     return false;
                }
                
                String arg1 = args[0].trim();
                String arg2 = args[1].trim();
                
                switch (type) {
                    case "generateur":
                        if (etatLecture > 0) {
                            System.out.println("Erreur ligne " + numeroLigne + " : Les générateurs doivent être définis au début.");
                            return false;
                        }
                        try {
                            int cap = Integer.parseInt(arg2);
                            reseau.ajoutGenerateur(arg1, cap);
                        } catch (NumberFormatException e) {
                            System.out.println("Erreur ligne " + numeroLigne + " : La capacité doit être un entier.");
                            return false;
                        }
                        break;
                        
                    case "maison":
                        if (etatLecture == 0) etatLecture = 1;
                        if (etatLecture > 1) {
                            System.out.println("Erreur ligne " + numeroLigne + " : Les maisons doivent être définies avant les connexions.");
                            return false;
                        }
                        try {
                            Consommation conso = Consommation.valueOf(arg2.toUpperCase());
                            reseau.gestionMaison(arg1, conso);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Erreur ligne " + numeroLigne + " : Type de consommation inconnu (BASSE, NORMAL, FORTE).");
                            return false;
                        }
                        break;
                        
                    case "connexion":
                        if (etatLecture < 2) etatLecture = 2;
                        
                        Generateurs g = reseau.trouverGenerateur(arg1);
                        Maisons m = reseau.trouverMaison(arg2);
                        
                        if (g == null || m == null) {
                            g = reseau.trouverGenerateur(arg2);
                            m = reseau.trouverMaison(arg1);
                        }
                        
                        if (g != null && m != null) {
                            if (reseau.getConnexions().containsKey(m)) {
                                System.out.println("Erreur ligne " + numeroLigne + " : La maison " + m.getNom() + " est déjà connectée.");
                                return false;
                            }
                            reseau.ajouterConnexion(m, g);
                        } else {
                            System.out.println("Erreur ligne " + numeroLigne + " : Maison ou Générateur inconnu dans la connexion.");
                            return false;
                        }
                        break;
                        
                    default:
                        System.out.println("Erreur ligne " + numeroLigne + " : Type inconnu '" + type + "'. Attendu : generateur, maison, connexion.");
                        return false;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Erreur : Fichier introuvable (" + chemin + ")");
            return false;
        }
        return true;
    }
    
    // Méthode gérant la boucle d'interaction du menu lorsqu'un fichier est chargé.
    private void menuAutomatique(int lambda) {
        boolean continuer = true;
        while(continuer) {
            System.out.println("_______________________________________________________________________________________");
            System.out.println("|Construction automatique (fichier détecté)                                           |");
            System.out.println("|                                                                                     |");
            System.out.println("| 1) Résolution automatique                                                           |");
            System.out.println("|                                                                                     |");
            System.out.println("| 2) Sauvegarder la solution actuelle                                                 |");
            System.out.println("|                                                                                     |");
            System.out.println("| 3) Fin                                                                              |");
            System.out.println("|_____________________________________________________________________________________|");
            System.out.print("Votre choix : ");
            
            String choix = scanner.nextLine();
            switch(choix) {
                case "1":
                    reseau.optimiser(1000, lambda);
                    reseau.calcul(lambda);
                    break;
                case "2":
                    sauvegarderSolution();
                    break;
                case "3":
                    continuer = false;
                    System.out.println("Fin du programme.");
                    break;
                default:
                    System.out.println("Choix incorrect.");
            }
        }
    }
    
    // Méthode créant un fichier texte décrivant l'état du réseau.
    private void sauvegarderSolution() {
        System.out.print("Entrez le nom du fichier de sauvegarde (ex: solution.txt) : ");
        String nomFichier = scanner.nextLine();
        
        try (FileWriter writer = new FileWriter(nomFichier)) {
            for (Generateurs g : reseau.getGenerateurs()) {
                writer.write("generateur(" + g.getNom() + "," + g.getCapaciteMax() + ").\n");
            }
            for (Maisons m : reseau.getMaisons()) {
                writer.write("maison(" + m.getNom() + "," + m.getNomConsommation() + ").\n");
            }
            for (Map.Entry<Maisons, Generateurs> entry : reseau.getConnexions().entrySet()) {
                writer.write("connexion(" + entry.getValue().getNom() + "," + entry.getKey().getNom() + ").\n");
            }
            System.out.println("Sauvegarde effectuée dans " + nomFichier);
            
        } catch (IOException e) {
            System.out.println("Erreur lors de l'écriture du fichier : " + e.getMessage());
        }
    }

    // Méthode gérant la boucle d'interaction du menu lorsqu'aucun fichier n'est chargé.
    public void menuConstruction() {
        boolean continuer = true;
        while(continuer) {
            affichageConstruction();
            String choix = scanner.nextLine();
            switch(choix) {
            case "1":
                System.out.print("Entrez votre générateur (Nom Capacité) : ");
                String[] partsG = scanner.nextLine().split(" ");
                if (partsG.length == 2) {
                    try {
                        int cap = Integer.parseInt(partsG[1]);
                        if (cap > 0) {
                            reseau.ajoutGenerateur(partsG[0], cap);
                        } else {
                            System.out.println("Erreur : La capacité doit être une valeur positive.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Erreur : La capacité doit être un nombre entier.");
                    }
                } else System.out.println("Format incorrect.");
                break;
                
            case "2":
                System.out.print("Entrez votre maison (Nom Capacité(BASSE, NORMAL ou FORTE) : ");
                String[] partsM = scanner.nextLine().split(" ");
                if (partsM.length == 2) {
                    try {
                        Consommation type = Consommation.valueOf(partsM[1].toUpperCase());
                        reseau.gestionMaison(partsM[0], type);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Type inconnu. Utilisez BASSE, NORMAL ou FORTE.");
                    }
                } else System.out.println("Format incorrect.");
                break;
                
            case "3":
                 System.out.print("Entrez la connexion (Maison Generateur) : ");
                 String[] partsC = scanner.nextLine().split(" ");
                 if (partsC.length == 2) {
                     Maisons m = reseau.trouverMaison(partsC[0]);
                     Generateurs g = reseau.trouverGenerateur(partsC[1]);
                     if (m == null || g == null) {
                         m = reseau.trouverMaison(partsC[1]);
                         g = reseau.trouverGenerateur(partsC[0]);
                     }
                     if (m != null && g != null) {
                         reseau.ajouterConnexion(m, g);
                     } else {
                         System.out.println("Erreur : Maison ou générateur introuvable.");
                     }
                 } else {
                     System.out.println("Format incorrect.");
                 }
                 break;
                 
            case "4": 
                System.out.print("Entrez la connexion à supprimer (Maison Generateur) : ");
                String[] partsDel = scanner.nextLine().split(" ");
                if (partsDel.length == 2) {
                    Maisons m = reseau.trouverMaison(partsDel[0]);
                    Generateurs g = reseau.trouverGenerateur(partsDel[1]);
                    if (m == null || g == null) {
                        m = reseau.trouverMaison(partsDel[1]);
                        g = reseau.trouverGenerateur(partsDel[0]);
                    }
                    if (m != null && g != null) {
                        reseau.supprimerConnexion(m, g);
                    } else {
                        System.out.println("Erreur : Maison ou générateur introuvable.");
                    }
                } else {
                    System.out.println("Format incorrect.");
                }
                break;
                
            case "5":
               ArrayList<Maisons> nonConnectees = reseau.getMaisonsNonConnectees();
                
                if (!reseau.estValide()) {
                    System.out.println("Il faut au moins 1 maison et 1 générateur.");
                } else if (!nonConnectees.isEmpty()) {
                    System.out.print("Impossible de finir : Ces maisons ne sont pas connectées : ");
                    for(Maisons m : nonConnectees) System.out.print(m.getNom() + " ");
                    System.out.println();
                } else {
                    int totalCapacite = 0;
                    for(Generateurs g : reseau.getGenerateurs()) totalCapacite += g.getCapaciteMax();
                    
                    int totalDemande = 0;
                    for(Maisons m : reseau.getMaisons()) totalDemande += m.getConso();
                    
                    if (totalDemande > totalCapacite) {
                        System.out.println("ATTENTION : La demande totale (" + totalDemande + "kW) est supérieure à la capacité totale (" + totalCapacite + "kW).");
                        System.out.println("Le réseau risque d'être surchargé.");
                    }

                    continuer = false; 
                    menuModification(10);
                }
                break;
            }
        }
        
    }
    
    // Méthode gérant le menu permettant le calcul de coûts et la modification de connexions lorsqu'aucun fichier n'est chargé.
    public void menuModification(int lambda) {
        boolean enCours = true;
        while(enCours) {
            affichageModification();
            String choix = scanner.nextLine();
            switch (choix) {
                case "1":
                    reseau.calcul(lambda);
                    break;
                case "2":
                    modifierConnexion();
                    break;
                case "3":
                    reseau.afficherReseau();
                    break;
                case "4":
                    enCours = false;
                    System.out.println("Au revoir !");
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    // Méthode gérant les modifications de connexion maison/générateur.
    private void modifierConnexion() {
        System.out.println("Veuillez saisir la connexion que vous souhaitez modifier (ex: M1 G1) :");
        
        String[] partsAncienne = scanner.nextLine().split(" ");
        
        Maisons mAncienne = null;
        Generateurs gAncien = null;

        if (partsAncienne.length == 2) {
            mAncienne = reseau.trouverMaison(partsAncienne[0]);
            gAncien = reseau.trouverGenerateur(partsAncienne[1]);
            
            if (mAncienne == null || gAncien == null) {
                mAncienne = reseau.trouverMaison(partsAncienne[1]);
                gAncien = reseau.trouverGenerateur(partsAncienne[0]);
            }
            
            if (mAncienne != null && gAncien != null) {
                Generateurs gActuel = reseau.getConnexions().get(mAncienne);
                if (gActuel != gAncien) {
                    System.out.println("Erreur : La connexion " + mAncienne.getNom() + " - " + gAncien.getNom() + " n'existe pas.");
                    return; 
                }
            } else {
                System.out.println("Erreur : Maison ou générateur introuvable.");
                return;
            }
        } else {
            System.out.println("Format incorrect.");
            return;
        }

        System.out.println("Veuillez saisir la nouvelle connexion Maison/Générateur (ex: M1 G2) :");
        String[] parts = scanner.nextLine().split(" ");
        
        if(parts.length == 2) {
            Maisons m = reseau.trouverMaison(parts[0]);
            Generateurs g = reseau.trouverGenerateur(parts[1]);
            
            if (m == null || g == null) {
                m = reseau.trouverMaison(parts[1]);
                g = reseau.trouverGenerateur(parts[0]);
            }

            if (m != null && m != mAncienne) {
                 System.out.println("Erreur : Vous devez modifier la connexion pour la même maison (" + mAncienne.getNom() + ").");
                 return;
            }

            if(m != null && g != null) {
                reseau.ajouterConnexion(m, g);
                System.out.println("Connexion modifiée avec succès.");
            } else {
                System.out.println("Erreur : Élément introuvable.");
            }
        } else {
            System.out.println("Format incorrect.");
        }
    }
    
    // Méthode affichant les options disponibles en construction manuelle.
    public void affichageConstruction() {
        System.out.println(" _____________________________________________________________________________________");
        System.out.println("|Construction manuelle - Construction du réseau                                       |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 1: Ajouter un générateur                                                      |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 2: Ajouter une maison                                                         |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 3: Ajouter une connexion maison/générateur                                    |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 4: Supprimer une connexion maison/générateur                                  |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 5: Valider et passer à l'analyse du réseau                                    |");
        System.out.println("|_____________________________________________________________________________________|");
        System.out.print("Votre choix : ");
    }
    
 // Méthode affichant les options disponibles pour la partie d'analyse du réseau et de modification.
    public void affichageModification() {
        System.out.println("_______________________________________________________________________________________");
        System.out.println("|Construction manuelle - Analyse du réseau                                             |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 1: Calculer le coût du réseau                                                 |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 2: Modifier une connexion                                                     |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 3: Afficher le réseau                                                         |");
        System.out.println("|                                                                                     |");
        System.out.println("|Option 4: Fin                                                                        |");
        System.out.println("|_____________________________________________________________________________________|");
    }
}