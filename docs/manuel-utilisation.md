# Manuel d'utilisation – Santa Village Simulator

## 1. Le but du jeu

Vous dirigez le Père Noël. Le village compte 28 habitants au départ : lutins, fées de Noël et elfes postiers
au travail, enfants visiteurs, rennes, lycanthropes, bonshommes de neige vivants et esprits du Nord.

Chaque tour représente une heure. Pendant un tour, chaque habitant fait automatiquement l'activité du
bâtiment où il se trouve : travailler, se divertir, se reposer, se restaurer, se comporter en créature
fantastique. Ces activités augmentent sa **magie de Noël**, mais aussi sa faim et sa fatigue. La tour de
l'horloge additionne la magie de tout le village.

- **Victoire** : la magie totale atteint le seuil de la tournée du Père Noël.
- **Défaite** : la magie totale passe sous le seuil minimal, ou le village se vide.

Les seuils dépendent de la difficulté choisie au départ (Facile, Normal, Difficile) et sont affichés
à chaque tour.

Un habitant affamé ou épuisé perd de la magie à chaque tour, tout comme un habitant qui vit dans un
bâtiment très sale. Les créatures peuvent aussi dévorer les humanoïdes qui partagent leur bâtiment :
c'est une **rencontre funèbre**, et les témoins perdent beaucoup de magie. Votre rôle est d'envoyer les
habitants au bon endroit au bon moment.

## 2. Lancer le jeu

```bash
mvn -B package -DskipTests
java -jar target/santa-village-1.0.0-SNAPSHOT.jar          # console
java -jar target/santa-village-1.0.0-SNAPSHOT.jar --gui    # interface graphique
```

Sans construire le jar, on peut aussi lancer `mvn -B exec:java` (console) ou
`mvn -B exec:java -Dexec.args=--gui` (interface graphique).

## 3. La console

Au démarrage, choisissez la difficulté en tapant son numéro (`2` pour Normal). La ligne d'état rappelle
ensuite à chaque tour l'heure, la magie, les seuils et les actions restantes :

```
[Turn 0 - Tue 1 Dec, 08:00] magic 1600 (lose < 800, win >= 2640) - Santa has 3 action(s) left
```

| Choix | Action | Coût |
|---|---|---|
| 1 | Afficher le village : nombre d'habitants, magie totale, habitants de chaque bâtiment | gratuit |
| 2 | Examiner un bâtiment : caractéristiques et habitants | gratuit |
| 3 | Entretenir un bâtiment (seulement s'il est sale **et** vide) | 1 action |
| 4 | Transférer un habitant vers un autre bâtiment | 1 action |
| 5 | Afficher la colonie de lycanthropes (meutes, couple α, rangs) | gratuit |
| 6 | Classer les habitants par magie décroissante | gratuit |
| 7 | Revoir les dernières actions du Père Noël | gratuit |
| 8 | Revoir les derniers événements | gratuit |
| 9 | Finir le tour : une heure passe | – |
| 0 | Quitter | – |

Une saisie invalide (lettre, nombre hors limites) est simplement redemandée. Dans les listes de choix,
`0` annule.

## 4. Scénarios pas à pas

### Scénario 1 : premier tour et lecture des événements

1. Lancez le jeu en console et tapez `2` (Normal).
2. Tapez `1` pour voir qui se trouve où. Les lutins et les fées sont à l'atelier, les enfants à la
   boutique de jouets, les lycanthropes dans la forêt sombre.
3. Tapez `9` pour finir le tour. Les événements de l'heure s'affichent :
   ```
   === Turn 1 - Tue 1 Dec, 09:00 ===
    * 3 x HOT_CHOCOLATE delivered to Storehouse.
    * Jingle plays a prank: soup in a stocking!
    * A new pack is founded: Pack of Dark forest (4 werewolves, alpha couple: Holly 4 and Jingle 2).
   Total magic: 1682
   ```
   La magie monte parce que tout le monde travaille. Les livraisons remplissent la réserve, un lutin
   farceur égaie les humanoïdes, et les lycanthropes solitaires de la forêt fondent une meute.
4. Tapez `5` pour voir la hiérarchie de la meute (couple α, β, …, ω).

### Scénario 2 : envoyer un habitant fatigué se reposer

Après une dizaine de tours, certains habitants deviennent fatigués ou affamés.

1. Tapez `6` : le classement montre ceux dont la magie baisse.
2. Tapez `4` (Transférer), puis le numéro de l'habitant : la liste affiche sa faim et sa fatigue.
3. Seules les destinations qui l'acceptent sont proposées. Choisissez le chalet de son sexe pour qu'il
   se repose, ou la confiserie s'il a faim.
4. La ligne d'état indique une action de moins. Le transfert apparaît dans l'historique (choix `7`).
5. Une fois reposé ou rassasié, renvoyez-le au travail : il recommence à gagner de la magie.

Un transfert impossible (bâtiment plein, personnage interdit) est refusé avec un message et ne coûte
aucune action.

### Scénario 3 : entretenir un bâtiment sale

1. Le choix `2` affiche la propreté des bâtiments (`GOOD`, `CORRECT` ou `BAD`). L'aire de jeux se salit
   plus vite que les autres.
2. Un bâtiment ne peut être entretenu que s'il est **vide**. Videz-le d'abord avec des transferts.
3. Tapez `3`, choisissez le bâtiment : il redevient propre (`GOOD`). Si le bâtiment est propre ou occupé,
   l'action est refusée sans coût :
   ```
   Impossible: Santa's house is already clean.
   ```

### Scénario 4 : gagner la partie

1. Gardez tout le monde actif. Faites reposer les épuisés et manger les affamés, entretenez les bâtiments
   très sales, et éloignez les humanoïdes des bâtiments où rôdent des créatures éveillées.
2. Les créatures fantastiques (lycanthropes, bonshommes de neige, esprits du Nord) gagnent de la magie
   à l'école de magie et à l'aire de jeux. Dans leur enclos, elles ne font que se reposer.
3. Quand la magie atteint le seuil, le jeu affiche :
   ```
   The village is full of Christmas magic: Santa starts his round. You win!
   ```

## 5. L'interface graphique

Lancez le jeu avec `--gui` et choisissez la difficulté dans la fenêtre qui s'ouvre.

- **À gauche**, les bâtiments, avec leur occupation et leur propreté. Cliquez sur un bâtiment pour
  l'examiner.
- **Au centre**, la fiche du bâtiment et la liste de ses habitants. Sélectionnez un habitant : la liste
  déroulante propose les destinations possibles.
- **À droite**, le journal des événements.
- **En bas**, les boutons :
  - *Maintain* : entretenir le bâtiment sélectionné ;
  - *Transfer to* : déplacer l'habitant sélectionné vers la destination choisie ;
  - *Werewolf colony* et *Magic ranking* : ouvrir la colonie et le classement ;
  - *End the turn* : faire passer une heure ;
  - *Auto* : faire passer une heure chaque seconde jusqu'à ce que vous le désactiviez.

  La barre de progression montre la magie entre le seuil de défaite et celui de victoire.

À la fin de la partie, une fenêtre annonce la victoire ou la défaite et le bouton *End the turn* se
désactive.
