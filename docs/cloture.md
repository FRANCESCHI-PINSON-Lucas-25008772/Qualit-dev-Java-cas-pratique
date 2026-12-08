# Clôture du projet – Santa Village Simulator

## 1. Synthèse

L'application couvre les deux TD du sujet.

- **TD3, village du Père Noël.** Huit sortes de personnages, onze sortes de bâtiments, six aliments, le
  Père Noël piloté par l'utilisateur et le village. Le temps passe par tours d'une heure, avec les
  événements aléatoires demandés (faim, fatigue, saleté, livraisons, sons, rencontres funèbres) et une
  condition de victoire et de défaite.
- **TD4, colonie de lycanthropes**, intégrée au village. Hiérarchie de meute, couple α, domination et
  soumission, rangs qui décroissent naturellement, ω, solitaires et fondation de meutes, reproduction
  pendant la saison des amours, hurlements, vieillissement et transformation en humain.

On y joue en console, avec un menu robuste, ou dans une interface Swing avec un mode automatique.
Trois niveaux de difficulté sont proposés.

## 2. Bilan technique

| Indicateur | Valeur |
|---|---|
| Langage, build | Java 21, Maven |
| Code de production | ~6 400 lignes (Javadoc comprise), 11 paquetages |
| Tests | 205 tests JUnit 5 |
| Couverture des lignes (JaCoCo, interfaces exclues) | ~98 % (seuil imposé : 80 %) |
| Style | Checkstyle, 0 avertissement |
| Intégration continue | GitHub Actions (build, tests, couverture, Javadoc) et publication de la Javadoc sur GitHub Pages |

Tous les critères techniques du sujet sont couverts : héritage, classes abstraites, interfaces,
généricité, types scellés, collections et itérateurs, exceptions, modèles de conception, threads et tri.
La correspondance détaillée se trouve dans l'[étude de conception](etude-conception.md#6-correspondance-avec-les-critères-du-sujet).

## 3. Problèmes rencontrés et solutions

| Problème | Solution |
|---|---|
| Le premier modèle (en français, issu du TD) ne compilait pas et ne respectait pas la convention de nommage anglaise. | Renommage complet en anglais, réorganisation des paquetages, mise en place de Maven et de la CI avant d'ajouter des fonctionnalités. |
| `Werewolf`, `Pack` et les hurlements dépendent les uns des autres. | Ils sont livrés ensemble. Les énumérations (`GreekRank`, `AgeCategory`, `DominationResult`) et le tri sont livrés à part, avant. |
| Le TD4 est prévu comme une application séparée. | Les lycanthropes sont des créatures du village, une meute par enclos. Un solitaire en forme humaine est admis là où vont les humanoïdes. |
| Plusieurs confiseries partagent une même réserve alors que les activités tournent en parallèle. | Méthodes `synchronized` dans `Storehouse`. Un test lance 10 confiseries sur 8 threads et vérifie qu'on ne consomme jamais plus que le stock. |
| Équilibrage : dans la première version, la partie se gagnait sans rien faire, parce que tout le monde travaille au début. | Ajout de la perte de magie (`MagicDecayEvent`) pour les personnages affamés, épuisés ou dans un bâtiment très sale, et réglage des seuils en simulant des centaines de parties automatiques. Sans action la partie est perdue ; avec une stratégie simple elle se gagne. |
| Les rencontres funèbres faisaient perdre la partie d'un coup (perte de 25 par témoin). | Perte ramenée à 10 par témoin et probabilité réduite. |
| L'interface graphique ne peut pas être testée sur la CI, qui n'a pas d'écran. | Le test de la fenêtre est ignoré quand il n'y a pas d'écran, et les interfaces sont exclues du seuil de couverture. La logique est dans les commandes et la simulation, qui sont testées. |

## 4. Écarts avec les prévisions

- **Interface graphique** : Swing a été préféré à JavaFX, inclus dans le JDK, ce qui évite une
  dépendance et une configuration supplémentaires.
- **Le Père Noël n'a que 3 actions par tour.** Garder tout le village en forme est volontairement
  impossible : il faut choisir ses priorités.
- **Entretien** : conformément au sujet, un bâtiment doit être vide pour être entretenu. Il faut donc
  parfois déplacer plusieurs habitants avant de nettoyer, ce qui rend la saleté plus coûteuse que prévu.
  Sa probabilité a été réduite en conséquence.

## 5. Mesures d'amélioration

- Sauvegarder et recharger une partie (sérialisation du village).
- Laisser le joueur construire de nouveaux bâtiments, en respectant la superficie et la capacité maximales.
- Ajouter un calendrier de jeu complet (jusqu'au 24 décembre) avec une tournée qui part à date fixe.
- Afficher l'évolution de la magie sous forme de graphique dans l'interface Swing.
- Tester l'interface graphique sur la CI avec un écran virtuel (Xvfb).
