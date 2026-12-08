# Étude de conception – Santa Village Simulator

## 1. Objectif

L'application simule le village du Père Noël (TD3) et y intègre une colonie de lycanthropes (TD4). Le
TD4 est réalisé dans le même projet : les lycanthropes sont des créatures du village, leurs meutes
vivent dans les enclos, et un lycanthrope solitaire transformé en humain peut entrer là où vont les
humanoïdes (la « condition » du sujet).

L'utilisateur dirige le Père Noël au moyen d'un menu (console) ou d'une interface Swing. La simulation
avance par tours d'une heure.

## 2. Architecture

Le code est organisé en couches. Une couche ne dépend que des couches qui sont en dessous d'elle :

```mermaid
flowchart TD
    app[app : point d'entrée] --> view
    view[view : console et Swing] --> command
    view --> simulation
    command[command : actions du Père Noël] --> model
    factory[factory : village de départ] --> model
    factory --> simulation
    simulation[simulation : tours, événements, threads] --> model
    model[model : personnages, bâtiments, village, lycanthropes] --> util[util : tri fusion]
    model --> exception[exception : erreurs métier]
```

| Paquetage | Rôle |
|---|---|
| `model.character` | hiérarchie scellée des personnages |
| `model.behavior` | interfaces de comportement (`Worker`, `Entertainer`, `Fantastic`) et farces |
| `model.building` | bâtiments et leurs règles d'admission et d'activité |
| `model.food`, `model.common` | nourriture, sexe, propreté |
| `model.village` | Père Noël et village |
| `model.werewolf` | rangs grecs, catégories d'âge, meute, couple α, colonie, hurlements |
| `simulation`, `simulation.event` | boucle de tours, événements aléatoires, threads, observateurs, difficulté |
| `command` | actions du Père Noël et historique |
| `factory` | création des personnages et du village de départ |
| `view.console`, `view.gui` | interfaces utilisateur |
| `exception` | exceptions contrôlées, toutes filles de `VillageException` |

## 3. Modèle

### 3.1 Personnages

```mermaid
classDiagram
    class Character {
        <<abstract sealed>>
        -name, gender, age
        -hunger, fatigue, magic
        +makeSound() String
        +move()* String
        +eat(Food)
        +rest() / wakeUp()
        +increaseMagic(int) / decreaseMagic(int)
        +effectiveMagic() int
    }
    class Humanoid { <<abstract sealed>> }
    class Creature { <<abstract sealed>> }
    class Worker { <<interface>> +work() }
    class Entertainer { <<interface>> +haveFun() }
    class Fantastic { <<interface>> +behaveFantastically() }
    Character <|-- Humanoid
    Character <|-- Creature
    Humanoid <|-- Elf
    Humanoid <|-- PostalElf
    Humanoid <|-- ChristmasFairy
    Humanoid <|-- VisitingChild
    Creature <|-- Reindeer
    Creature <|-- Werewolf
    Creature <|-- LivingSnowman
    Creature <|-- NorthSpirit
    Worker <|.. Elf
    Worker <|.. PostalElf
    Worker <|.. ChristmasFairy
    Entertainer <|.. Elf
    Entertainer <|.. VisitingChild
    Fantastic <|.. Elf
    Fantastic <|.. ChristmasFairy
    Fantastic <|.. Werewolf
    Fantastic <|.. LivingSnowman
    Fantastic <|.. NorthSpirit
```

- Les classes sont **scellées** : un personnage est soit un humanoïde, soit une créature. Le compilateur
  vérifie donc qu'un `switch` sur un personnage couvre tous les cas (voir `Elf.playPrank`).
- Les capacités propres à certains personnages (travailler, se divertir, se comporter en créature
  fantastique) sont des **interfaces**. Chaque activité appelle `doActivity()`, qui augmente la magie,
  la faim et la fatigue.
- `VisitingChild` redéfinit `effectiveMagic()` : sa magie compte double. Un `LivingSnowman` fond s'il
  reste trop longtemps en intérieur. Un `Elf` peut devenir farceur pendant quelques tours.

### 3.2 Bâtiments

`Building` est une **classe abstraite**. Elle porte la superficie, la capacité, la propreté et les
occupants. `accepts(Character)` (qui peut entrer) et `applyActivity(Character)` (ce que fait l'occupant)
sont abstraites. `runActivities()` est une **méthode patron**, finale, qui applique l'activité à chaque
occupant et retire avec `Iterator.remove()` les bonshommes de neige fondus.

| Bâtiment | Admission | Activité |
|---|---|---|
| `SantaHouse`, `ClockTower`, `Storehouse` | personne (`NonOccupiableBuilding`) | la tour additionne la magie et donne l'heure ; la réserve stocke la nourriture |
| `Dormitory` | humanoïdes d'un sexe (et lycanthrope solitaire en forme humaine) | repos |
| `Enclosure` | un seul type de créature à la fois ; peut être ouvert | repos |
| `CandyShop` | tout le monde | se restaurer avec la nourriture de la réserve |
| `Workshop` | lutins et fées | travail |
| `PostOffice` | elfes postiers | travail |
| `MagicSchool` | êtres fantastiques | se comporter en créature fantastique |
| `ToyShop` | humanoïdes (et lycanthrope solitaire en forme humaine) | divertissement |
| `Playground` | ouvert, divertissement ou comportement fantastique | se salit deux fois plus vite |

Les refus sont signalés par des exceptions contrôlées : `CharacterNotAllowedException`,
`BuildingFullException`, `MaintenanceNotAllowedException`, `FoodOutOfStockException`, etc.

### 3.3 Village et Père Noël

`Village` contient le Père Noël, la superficie et la capacité maximales, et les bâtiments. La maison du
Père Noël et la tour de l'horloge sont créées avec le village et ne peuvent pas être ajoutées une
seconde fois (`UniqueBuildingException`).

`Santa` est un **Singleton** : l'instance unique est créée au chargement de la classe, ce qui est sûr
entre threads sans verrou. Il dispose de 3 actions par tour. Examiner est gratuit ; entretenir et
transférer coûtent une action, et seulement si l'action réussit.

### 3.4 Lycanthropes (TD4)

```mermaid
classDiagram
    class Colony {
        -Map~Enclosure, Pack~ packs
        +tick(buildings, random) List~String~
        +broadcast(Howl, random) List~Howl~
    }
    class Pack {
        -List~Werewolf~ members
        +createHierarchy()
        +formAlphaCouple(Werewolf)
        +attemptDomination(Werewolf, Werewolf, List~Howl~) DominationResult
        +decreaseRanks()
        +declareOmegas()
        +reproduce(random, max) List~Werewolf~
    }
    class AlphaCouple { <<record>> male, female }
    class Howl { <<sealed interface>> }
    class GreekRank { <<enum>> ALPHA … OMEGA }
    class AgeCategory { <<enum>> YOUNG, ADULT, OLD }
    Colony "1" o-- "*" Pack
    Pack "1" *-- "1" AlphaCouple
    Pack "1" o-- "*" Werewolf
    Werewolf --> GreekRank
    Werewolf --> AgeCategory
    Howl <|.. BelongingHowl
    Howl <|.. DominationHowl
    Howl <|.. SubmissionHowl
    Howl <|.. AggressivenessHowl
```

- Le **niveau** d'un lycanthrope dépend de sa catégorie d'âge, de sa force, de son facteur de domination
  et de son rang.
- `Pack.createHierarchy()` choisit le couple α : le mâle et la femelle adultes les plus forts. Les autres
  membres de chaque sexe sont ensuite triés par niveau décroissant avec le tri fusion et reçoivent β, γ…
  dans cet ordre. Enfin, les ω (adultes nettement plus faibles que la moyenne) sont déclarés. Complexité :
  O(n log n).
- Une domination réussit si l'agresseur a un niveau supérieur ou si la cible est ω : les rangs sont
  échangés. Sinon, la cible répond par un hurlement d'agressivité. Battre le mâle α forme un nouveau
  couple.
- Les hurlements sont quatre **records** d'une interface scellée. `Colony.broadcast` les diffuse en
  largeur avec une file (`ArrayDeque`) : chaque membre ne répond qu'une fois (`HashSet`), et une réponse
  n'appelle pas d'autre réponse.
- `Colony` associe chaque enclos à sa meute dans une `HashMap`, pour retrouver une meute en O(1). Chaque
  tour, elle fonde les meutes où se trouvent un mâle et une femelle solitaires, lance la reproduction
  pendant la saison des amours (portée de 1 à 7 jeunes), fait évoluer les hiérarchies, fait vieillir
  certains lycanthropes, génère des hurlements et transforme parfois un lycanthrope en humain. Il peut
  alors quitter sa meute.

## 4. Simulation

```mermaid
sequenceDiagram
    participant UI as Console / Swing
    participant S as Simulation
    participant E as VillageEvent (x7)
    participant R as ActivityRunner (threads)
    participant C as Colony
    participant L as SimulationListener
    UI->>S: nextTurn()
    S->>S: newTurn() de chaque personnage
    loop chaque événement
        S->>E: happen(village, random)
    end
    S->>R: run(bâtiments) en parallèle
    S->>C: tick(bâtiments, random)
    S->>S: horloge +1 h, magie totale, état (en cours, gagné, perdu)
    S->>L: turnPlayed(report) [gameOver(state)]
    S-->>UI: TurnReport
```

Les événements aléatoires (`simulation.event`) réalisent les demandes du sujet :

| Événement | Effet |
|---|---|
| `NeedsEvent` | affame et fatigue certains personnages ; un épuisé s'endort |
| `DirtEvent` | salit certains bâtiments (deux fois plus souvent s'ils sont occupés) |
| `RestockEvent` | livre de la nourriture aux réserves, sans dépasser leur capacité |
| `SoundEvent` | fait émettre leur son à certains personnages éveillés, qui deviennent bruyants |
| `PrankEvent` | change certains lutins en farceurs, qui font des farces dans leur bâtiment |
| `FuneralEncounterEvent` | une créature éveillée peut dévorer un humanoïde de son bâtiment (proies favorites : ceux qui dorment, puis les bruyants ; les lycanthropes attaquent deux fois plus) ; les témoins perdent beaucoup de magie |
| `MagicDecayEvent` | un personnage affamé, épuisé ou dans un bâtiment très sale perd de la magie |

**Équilibrage.** Les probabilités, les seuils et la perte de magie dépendent de la `Difficulty`.
Les seuils sont des proportions de la magie initiale, et ont été réglés en simulant des parties :

- sans action du joueur, la partie est perdue en une cinquantaine de tours ;
- un joueur qui fait reposer, nourrir et travailler les habitants gagne en Facile et le plus souvent en
  Normal ;
- le mode Difficile demande une vraie stratégie.

**Threads.** `ActivityRunner` exécute les activités des bâtiments en parallèle sur un `ExecutorService`,
une tâche par bâtiment. C'est sûr parce qu'un personnage n'est que dans un bâtiment, et que la seule
ressource partagée (la réserve, utilisée par les confiseries) a des méthodes `synchronized`. Les
résultats sont rendus dans l'ordre des bâtiments. `EventLog` est lui aussi synchronisé. L'interface
Swing reçoit les notifications par `SwingUtilities.invokeLater`, et son mode automatique utilise un
`javax.swing.Timer`.

## 5. Modèles de conception

| Modèle | Où | Pourquoi |
|---|---|---|
| Singleton | `Santa` | il n'y a qu'un seul Père Noël |
| Méthode patron | `Building.runActivities` / `applyActivity` | le déroulé est commun, l'activité est propre à chaque bâtiment |
| Stratégie | `VillageEvent` et ses implémentations | ajouter un événement ne modifie pas la simulation |
| Fabrique | `CharacterFactory`, `CharacterType`, `VillageFactory` | les interfaces n'appellent jamais les constructeurs du modèle |
| Commande | `Command`, `CommandHistory` | les actions du Père Noël sont des objets, exécutés et historisés de la même façon en console et en Swing |
| Observateur | `SimulationListener`, `EventLog`, `VillageWindow` | la simulation ne connaît pas ses affichages |

## 6. Correspondance avec les critères du sujet

| Critère | Mise en œuvre |
|---|---|
| Héritage | `Character` → `Humanoid` / `Creature` → 8 personnages ; `Building` → 12 bâtiments ; `RandomEvent` → 6 événements |
| Classes abstraites | `Character`, `Humanoid`, `Creature`, `Building`, `NonOccupiableBuilding`, `RandomEvent`, `VillageException` |
| Interfaces | `Worker`, `Entertainer`, `Fantastic`, `VillageEvent`, `Command`, `SimulationListener` |
| Généricité | `MergeSorter.sort<T>`, `ConsoleIO.choose<T>`, `LabelRenderer<T>`, `VillageFactory.add<B extends Building>`, jokers `? extends` / `? super` |
| Types scellés | `Character`, `Humanoid`, `Creature`, `Howl` ; records `TurnReport`, `AlphaCouple` et hurlements |
| Collections et itérateurs | `ArrayList` partout, `HashMap` (colonie), `EnumMap` (réserve), `ArrayDeque` (diffusion, historique), `LinkedList` (journal), `HashSet`, `CopyOnWriteArrayList` ; `Iterator.remove()` dans `Building`, itérateurs propres à `CommandHistory` et `EventLog` |
| Exceptions | hiérarchie contrôlée `VillageException` (8 classes), exceptions d'exécution pour les erreurs de programmation |
| Modèles de conception | voir § 5 |
| Threads | `ActivityRunner` (`ExecutorService`), méthodes `synchronized`, `Timer` et `invokeLater` en Swing |
| Algorithme de tri | tri fusion générique et stable `MergeSorter` (O(n log n)), utilisé pour la hiérarchie des meutes et le classement par magie |

## 7. Qualité

- Conventions de nommage en anglais, vérifiées par Checkstyle (`config/checkstyle/checkstyle.xml`).
- Javadoc sur toutes les classes et méthodes publiques.
- Tests JUnit 5 (plus de 200 tests), couverture mesurée par JaCoCo avec un seuil de 80 % des lignes.
  Les interfaces utilisateur sont exclues de ce calcul, mais ont leurs propres tests.
- Intégration continue GitHub Actions : build, tests, couverture et Javadoc à chaque push ; publication
  de la Javadoc sur GitHub Pages.
