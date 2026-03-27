Projet PAA : Réseau de distribution d'électricité

1) Classe principale----------------------------------------------------------------------- 
La classe qui doit être utilisée pour exécuter le programme est la classe Main.

2) Comment exécuter le projet------------------------------------------------------------------------
Depuis l'arborescence racine du projet, voici des exemples (PowerShell) :

Compilation manuelle et exécution (sans Maven) :
powershell
javac -d out src\reseauelec\*.java
java -cp out reseauelec.Main <chemin_fichier> [lambda]

Exemples :
- Mode interactif (construction manuelle) :
      java -cp out reseauelec.Main
- Mode fichier (lecture automatique) :
      java -cp out reseauelec.Main data\reseau.txt 10

Avec Maven (si vous disposez d'un accès réseau pour télécharger les dépendances) :
powershell
mvn test    # compile et exécute les tests JUnit
mvn package # produit un jar dans target/ (si nécessaire)

3) Format du fichier d'entrée--------------------------------------------------------------
Le fichier texte doit respecter l'ordre et le format suivants :

- Générateurs d'abord :
      generateur(nom,capacite).
- Maisons ensuite :
      maison(nom,BASSE|NORMAL|FORTE).
- Connexions enfin :
      connexion(genX,maisonY).  (ou connexion(maisonY,genX).)

Exemple :
generateur(G1,60).
generateur(G2,60).
maison(M1,FORTE).
maison(M2,FORTE).
maison(M3,NORMAL).
maison(M4,BASSE).
connexion(G1,M1).
connexion(G2,M2).
connexion(G1,M3).
connexion(G2,M4).

4) Fonctionnalités implémentées------------------------------------------------------------
Toutes les fonctionnalités demandées sont correctement implémentées.

- Construction manuelle via menu (ajout générateur, ajout maison, ajouter/supprimer connexion, validation).
- Lecture d'un fichier d'instance et validation basique de la syntaxe.
- Sauvegarde de la solution au format attendu.
- Calcul du coût (dispersion + pénalisation surcharge) et affichage détaillé.
- Algorithme d'optimisation amélioré.
- Robustesse : gestion d'erreurs de fichier, NumberFormatException et IllegalArgumentException lors des parsings.

Parmi les fonctionnalités bonus, seuls les tests unitaires ont été implémentés.

5) Tests unitaires-------------------------------------------------------------------------
- Nous avons ajouté des tests JUnit 5 ont été ajoutés sous src/test/java/reseauelec :
      - ReseauTest.java
      - GenerateursMaisonsTest.java

- Remarque : si Maven n'a pas d'accès réseau, il ne pourra pas télécharger JUnit et mvn test échouera. Pour permettre des vérifications sans dépendances réseau, un petit exécutable de secours a été ajouté :
      - reseauelec.TestRunner (exécutable via java -cp out reseauelec.TestRunner) qui exécute un lot de tests légers identiques aux assertions JUnit.

6) Exécution rapide des tests locaux (sans Maven)------------------------------------------
powershell
javac -d out src\reseauelec\*.java
java -cp out reseauelec.TestRunner

7) Choix de l'algorithme-------------------------------------------------------------------
Nous avons optés pour un algorithme de recherche tabou pour sa meilleure efficacité que l'algorithme naïf proposé dans le sujet. 
Dans le cas où l'algorithme naïf ne trouvait plus de meilleur coût en faisant un seul changement de connexion, il se bloquait et tournait en rond sans parfois trouver le véritable coût optimal d'une configuration.  
Grâce à sa liste d'interdiction temporaire, l'algorithme de recherche tabou force l'algorithme à tester plusieurs nouvelles connexions à la fois, ce qui permet de tomber sur les coûts optimaux voulus de façon constante.