// Dans cette classe on modélise le réseau électrique.
// La classe gère aussi l'optimisation automatique et du calcul de coût numérique avec l'algorithme implémenté.

package reseauelec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Reseau {
    
	private ArrayList<Generateurs> generateurs; // Liste des générateurs
    private ArrayList<Maisons> maisons; // Liste des maisons
    private HashMap<Maisons, Generateurs> connexions; // HashMap liant les maisons et les générateurs.
    
    // Constructeur
    public Reseau() {
        this.generateurs = new ArrayList<>();
        this.maisons = new ArrayList<>();
        this.connexions = new HashMap<>();
    }
    
    // Méthode gérant l'ajout de générateur ou la modification de sa capacité.
    public void ajoutGenerateur(String nom, int capaciteMax) {
        Generateurs gen = trouverGenerateur(nom);
        if (gen != null) {
            gen.setCapacite(capaciteMax); 
            System.out.println("Mise à jour du générateur :" + nom + ", nouvelle capacité :" + capaciteMax + "kW.");
        } else {
            Generateurs newGen = new Generateurs(nom, capaciteMax);
            this.generateurs.add(newGen);
        }
    }
    
    // Méthode renvoyant le générateur correspondant à un nom donné.
    public Generateurs trouverGenerateur(String nom) {
        for (Generateurs gen : this.generateurs) {
            if (gen.getNom().equalsIgnoreCase(nom)) {
                return gen;
            }
        }
        return null;
    }

 // Méthode gérant l'ajout de maison ou la modification de sa consommation.
    public void gestionMaison(String nom, Consommation demande) {
        Maisons maison = trouverMaison(nom);
        if (maison != null) {
            maison.setDemande(demande); 
            System.out.println("Mise à jour de la maison " + nom + ", nouvelle consommation : " + demande.name() + ".");
        } else {
            Maisons newMaison = new Maisons(nom, demande);
            this.maisons.add(newMaison);
        }
    }
   
    // Méthode renvoyant la maison correspondant à un nom donné.
    public Maisons trouverMaison(String nom) {
        for (Maisons maison : this.maisons) {
            if (maison.getNom().equalsIgnoreCase(nom)) {
                return maison;
            }
        }
        return null;
    }
    
    // Méthode enregistrant les liens maison/générateur.
    public void ajouterConnexion(Maisons maison, Generateurs generateur) {
        this.connexions.put(maison, generateur);
        System.out.println("Connexion établie entre " + maison.getNom() + " et " + generateur.getNom() + ".");
    }
    
    // Méthode supprimant les liens maison/générateur.
    public void supprimerConnexion(Maisons maison, Generateurs generateur) {
        if (this.connexions.containsKey(maison) && this.connexions.get(maison) == generateur) {
            this.connexions.remove(maison);
            System.out.println("La connexion entre " + maison.getNom() + " et " + generateur.getNom() + " a été supprimée.");
        } else {
            System.out.println("Erreur : Cette connexion n'existe pas.");
        }
    }
    
    // Getter donnant la liste des maisons reliées à aucun générateur.
    public ArrayList<Maisons> getMaisonsNonConnectees() {
        ArrayList<Maisons> problemes = new ArrayList<>();
        for (Maisons m : this.maisons) {
            if (!this.connexions.containsKey(m)) {
                problemes.add(m);
            }
        }
        return problemes;
    }
    
    // Méthode affichant l'état du réseau
    public void afficherReseau() {
        System.out.println("État du réseau");
        for (Generateurs g : generateurs) {
            System.out.println("Générateur " + g.getNom() + " (" + g.getCapaciteMax() + "kW) alimente :");
            boolean aDesMaisons = false;
            for (Map.Entry<Maisons, Generateurs> entry : connexions.entrySet()) {
                if (entry.getValue() == g) {
                    System.out.println("   - " + entry.getKey().getNom() + " (" + entry.getKey().getConso() + "kW)");
                    aDesMaisons = true;
                }
            }
            if (!aDesMaisons) {
                System.out.println("   (Aucune maison)");
           }
        }
        ArrayList<Maisons> maisonsNC = getMaisonsNonConnectees();
        if(!maisonsNC.isEmpty()) {
            System.out.println("Maisons non connectées : ");
            for(Maisons m : maisonsNC) System.out.println("   - " + m.getNom());
        }
    }
    
    // Méthode calculant et donnant le coût global
    public double calculerCoutGlobal(int lambda) {
        if (generateurs.isEmpty()) return Double.MAX_VALUE;

        double sommeUg = 0;
        double surchargeTotale = 0;
        HashMap<Generateurs, Integer> chargesActuelles = new HashMap<>();
        
        for(Generateurs g : generateurs) {
            chargesActuelles.put(g, 0);
        }
        for (Map.Entry<Maisons, Generateurs> entry : connexions.entrySet()) {
            Generateurs g = entry.getValue();
            if (g != null) {
                chargesActuelles.put(g, chargesActuelles.get(g) + entry.getKey().getConso());
            }
        }
        
        HashMap<Generateurs, Double> tauxUtilisation = new HashMap<>();
        for (Generateurs g : generateurs) {
            double Lg = chargesActuelles.get(g);
            double Cg = g.getCapaciteMax();
            double Ug = Lg / Cg;
            tauxUtilisation.put(g, Ug);
            sommeUg += Ug;
            double surchargeLocale = Math.max(0, (Lg - Cg) / Cg); 
            surchargeTotale += surchargeLocale;
        }
        
        double uMoyen = sommeUg / generateurs.size();
        double dispS = 0;
        for (Double ug : tauxUtilisation.values()) {
            dispS += Math.abs(ug - uMoyen);
        }
        
        return dispS + (lambda * surchargeTotale);
    }
    
    // Méthode gérant l'algorithme d'optimisation
    public void optimiser(int k, int lambda) {
        if (maisons.isEmpty() || generateurs.isEmpty()) return;
        
        System.out.println("Début de l'optimisation...");
        double coutActuel = calculerCoutGlobal(lambda);
        double meilleurCoutGlobal = coutActuel;
        HashMap<Maisons, Generateurs> meilleureSolution = new HashMap<>(connexions);

        System.out.printf("Coût initial : %.4f\n", coutActuel);
        
        Random rand = new Random();

        HashMap<Maisons, Integer> listeInterdit = new HashMap<>();
        int dureeTabou = 7;
        
        for (int i = 0; i < k; i++) {
            Maisons meilleureMaisonCandidate = null;
            Generateurs meilleurGenCandidat = null;
            double meilleurCoutVoisin = Double.MAX_VALUE;
            int nombreEssais = 20; 
            
            for(int j=0; j<nombreEssais; j++) {
                Maisons m = maisons.get(rand.nextInt(maisons.size()));
                Generateurs g = generateurs.get(rand.nextInt(generateurs.size()));
                Generateurs gActuel = connexions.get(m);
                
                if(g == gActuel) continue;
                boolean estTabou = listeInterdit.containsKey(m) && listeInterdit.get(m) > i;
                connexions.put(m, g);
                double coutTest = calculerCoutGlobal(lambda);
                if (coutTest < meilleurCoutGlobal) {
                    estTabou = false; 
                }
                if (!estTabou && coutTest < meilleurCoutVoisin) {
                    meilleurCoutVoisin = coutTest;
                    meilleureMaisonCandidate = m;
                    meilleurGenCandidat = g;
                }
                if(gActuel != null) connexions.put(m, gActuel);
                else connexions.remove(m);
            }
            if (meilleureMaisonCandidate != null) {
                connexions.put(meilleureMaisonCandidate, meilleurGenCandidat);
                coutActuel = meilleurCoutVoisin;
                if (coutActuel < meilleurCoutGlobal) {
                    meilleurCoutGlobal = coutActuel;
                    meilleureSolution = new HashMap<>(connexions);
                }
                
                listeInterdit.put(meilleureMaisonCandidate, i + dureeTabou);
            }
        }
        this.connexions = meilleureSolution;
        
        System.out.println("Optimisation terminée.");
        System.out.printf("Meilleur coût final sauvegardé : %.4f\n", meilleurCoutGlobal);
    }
    
    // Méthode affichant les détails du calcul du coût dans la console. 
    public void calcul(int lambda) {
        if (generateurs.isEmpty()) {
            System.out.println("Aucun générateur.");
            return;
        }
        
       
        double sommeUg = 0;
        double surchargeTotale = 0;
        HashMap<Generateurs, Integer> chargesActuelles = new HashMap<>();
        
        for(Generateurs g : generateurs) {
            chargesActuelles.put(g, 0);
        }
        for (Map.Entry<Maisons, Generateurs> entry : connexions.entrySet()) {
            Generateurs g = entry.getValue();
            if(g != null) chargesActuelles.put(g, chargesActuelles.get(g) + entry.getKey().getConso());
        }
        
        HashMap<Generateurs, Double> tauxUtilisation = new HashMap<>();
        System.out.println("\nDétails par générateur :");
        for (Generateurs g : generateurs) {
            double Lg = chargesActuelles.get(g);
            double Cg = g.getCapaciteMax();
            double Ug = Lg / Cg;
            tauxUtilisation.put(g, Ug);
            sommeUg += Ug;
            double surchargeLocale = Math.max(0, (Lg - Cg) / Cg);
            surchargeTotale += surchargeLocale;

            System.out.printf(" - %s : Charge=%d/%d kW, Taux(u)=%.3f, Surcharge=%.3f\n", 
                    g.getNom(), (int)Lg, (int)Cg, Ug, surchargeLocale);
        }
        double uMoyen = sommeUg / generateurs.size();
        double dispS = 0;
        for (Double ug : tauxUtilisation.values()) {
            dispS += Math.abs(ug - uMoyen);
        }
        
        double cout = dispS + (lambda * surchargeTotale);
        
        System.out.printf("Dispersion: %.4f\n", dispS);
        System.out.printf("Pénalisation Surcharge (lambda=%d) : %.4f\n", lambda, surchargeTotale);
        System.out.printf("Cout total: %.4f\n", cout);
    }
    
    // Méthode vérifiant si le réseau contient bien une maison et un générateur pour permettre les calculs.
    public boolean estValide() {
        return !maisons.isEmpty() && !generateurs.isEmpty();
    }
    
    // Getter renvoyant la liste des générateurs dans le réseau.
    public ArrayList<Generateurs> getGenerateurs() {
        return generateurs;
    }
    
    // Getter renvoyant la liste des maisons dans le réseau.
    public ArrayList<Maisons> getMaisons() {
        return maisons;
    }

    // Getter renvoyant les associations maisons/générateurs.
    public HashMap<Maisons, Generateurs> getConnexions() {
        return connexions;
    }
    
    // Méthode de réinitialisation du réseau.
    public void viderReseau() {
        this.generateurs.clear();
        this.maisons.clear();
        this.connexions.clear();
    }
}