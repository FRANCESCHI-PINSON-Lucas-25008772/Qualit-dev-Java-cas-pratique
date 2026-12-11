# Santa Village Simulator

[![CI](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/ci.yml)
[![Docs](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/docs.yml/badge.svg?branch=main)](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/docs.yml)

Simulation du village du Père Noël (TD3 : *Java, cas pratique*) avec une colonie de lycanthropes
(TD4 : *Algorithmique « avancée »*), réalisée pour le module Qualité de développement (IUT d'Aix-Marseille, S3).

L'utilisateur dirige le Père Noël : à chaque heure, il dispose de 3 actions pour examiner, entretenir les
bâtiments et déplacer les habitants. La partie est gagnée quand la magie de Noël du village atteint le seuil
de la tournée du Père Noël, et perdue si elle tombe trop bas.

## Équipe

| Membre | Contact | Parties principales |
|---|---|---|
| Ombeline Chaud | ombeline.chaud@etu.univ-amu.fr | bâtiments (base, maison du Père Noël, tour de l'horloge), meutes et couple α, rencontres funèbres, commandes, interface Swing |
| Kalvin Duran | kalvin.duran@etu.univ-amu.fr | tri fusion, exécution parallèle des activités, observateurs et journal, difficulté et équilibrage |
| Lucas Franceschi--Pinson | lucas.franceschi--pinson@orange.fr | personnages (première version), rangs et catégories d'âge, admission des lycanthropes, événements aléatoires, fabriques |
| Mathis Lauriol-Torcq | mathis.lauriol-torcq@etu.univ-amu.fr | build Maven et CI, hiérarchie scellée des personnages, types de bâtiments, Père Noël et village, colonie, boucle de simulation, console |

Dépôt Git : https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique

## Gestion de projet

Les fonctionnalités sont suivies dans les
[issues GitHub](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/issues?q=is%3Aissue),
et chaque fonctionnalité est développée sur sa propre branche puis intégrée par une
[pull request](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/pulls?q=is%3Apr)
validée par la CI.

## Prérequis

- Java 21 ou plus récent
- Maven 3.9 ou plus récent

## Lancer l'application

```bash
mvn -B package -DskipTests            # construit target/santa-village-*.jar
mvn -B exec:java                       # version console
mvn -B exec:java -Dexec.args=--gui     # interface graphique Swing
java -jar target/santa-village-*.jar --gui
```

Le projet s'importe aussi dans Eclipse (*File > Import > Existing Projects into Workspace*, fichiers
`.project` et `.classpath` fournis) ou dans IntelliJ IDEA (ouvrir le `pom.xml`).

## Commandes de développement

```bash
mvn -B verify             # compile, style (Checkstyle), tests, couverture (JaCoCo, seuil 80 %)
mvn -B javadoc:javadoc    # Javadoc dans target/site/apidocs
```

Après `mvn -B verify` :

- rapport de couverture : `target/site/jacoco/index.html`
- avertissements de style : `target/checkstyle-result.xml` (et dans la sortie de Maven)
- résumé couverture + style : `bash .github/scripts/build-summary.sh`

## Documentation

- [Manuel d'utilisation](docs/manuel-utilisation.md) : scénarios pas à pas
- [Étude de conception](docs/etude-conception.md) : architecture, diagrammes, modèles de conception
- [Clôture du projet](docs/cloture.md) : synthèse, bilan technique, problèmes rencontrés, écarts, améliorations
- [Sources](docs/sources.md) : références utilisées et utilisation d'outils d'IA
- Javadoc : dossier `javadoc/` de l'archive de rendu (ouvrir `javadoc/index.html`), ou `mvn -B javadoc:javadoc`

## Organisation du code

```
src/main/java/fr/amu/iut/santavillage/
├── app/          point d'entrée (Main)
├── command/      actions du Père Noël (modèle Commande) et historique
├── exception/    exceptions métier (VillageException et ses sous-classes)
├── factory/      fabriques de personnages et du village de départ
├── model/        personnages, bâtiments, nourriture, village, lycanthropes
├── simulation/   tours, événements aléatoires, threads, observateurs, difficulté
├── util/         tri fusion générique
└── view/         interfaces console et Swing
```

## Intégration continue

- **CI** (`.github/workflows/ci.yml`) : à chaque push et chaque pull request vers `main`, lance
  `mvn verify` et la Javadoc. Le résumé du job affiche la couverture par paquetage et le nombre
  d'avertissements Checkstyle. Les rapports sont téléchargeables dans les artefacts du run.
- **Docs** (`.github/workflows/docs.yml`) : à chaque fusion sur `main`, publie la Javadoc et le rapport
  de couverture sur GitHub Pages.
- **Dependabot** (`.github/dependabot.yml`) : propose chaque semaine les mises à jour des plugins Maven
  et des actions GitHub.
