# Qualit-dev-Java-cas-pratique

[![CI](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/ci.yml)
[![Docs](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/docs.yml/badge.svg?branch=main)](https://github.com/FRANCESCHI-PINSON-Lucas-25008772/Qualit-dev-Java-cas-pratique/actions/workflows/docs.yml)

Simulation du village du Père Noël (TD3) avec une colonie de lycanthropes (TD4).

## Prérequis

- Java 21 ou plus récent
- Maven 3.9 ou plus récent

## Commandes

```bash
mvn -B verify             # compile, style (Checkstyle), tests, couverture (JaCoCo, seuil 60 %)
mvn -B javadoc:javadoc    # Javadoc dans target/site/apidocs
mvn -B exec:java          # lance l'application en console
```

Après `mvn -B verify` :

- rapport de couverture : `target/site/jacoco/index.html`
- avertissements de style : `target/checkstyle-result.xml` (et dans la sortie de Maven)
- résumé couverture + style : `bash .github/scripts/build-summary.sh`

## Intégration continue

- **CI** (`.github/workflows/ci.yml`) : à chaque push et chaque pull request vers `main`, lance
  `mvn verify` et la Javadoc. Le résumé du job affiche la couverture par paquetage et le nombre
  d'avertissements Checkstyle. Les rapports sont téléchargeables dans les artefacts du run.
- **Docs** (`.github/workflows/docs.yml`) : à chaque merge sur `main`, publie la Javadoc et le rapport
  de couverture sur GitHub Pages.
- **Dependabot** (`.github/dependabot.yml`) : propose chaque semaine les mises à jour des plugins Maven
  et des actions GitHub.
