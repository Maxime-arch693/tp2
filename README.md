# TP 2 : Génération Aléatoire d'Arbres Couvrants

**Membres du binôme :**
* COUTON--BAUDOIN Maxime
* KOTCHKAREFF Ulyana

## 1. Description du projet

Ce projet, réalisé dans le cadre de l'UE Algorithmique 2 (SIN5U24L), 
implémente et compare plusieurs algorithmes de génération aléatoire d'arbres couvrants. [cite_start]L'objectif est de comparer à la fois leurs performances (temps de calcul) et les propriétés structurelles (diamètre, indice de Wiener...) des arbres qu'ils génèrent[cite: 11, 17].

## 2. Utilisation

### Compilation et Exécution

Le projet utilise un `Makefile`.

1.  **Compiler :**
    ```bash
    make compile
    ```
2.  **Créer le JAR :**
    ```bash
    make jar
    ```
3.  **Exécuter (via le JAR) :**
    ```bash
    make exec
    ```

### Configuration

* **Choix de l'algorithme :** Modifier la variable `algoToUse` dans `src/Main.java`.
* **Choix du graphe :** Modifier la méthode `chooseFromGraphFamily` dans `src/Main.java`.

## 3. Algorithmes implémentés

Nous avons implémenté les 5 algorithmes suivants :

1.  **Parcours en largeur (BFS) :** L'algorithme de base non-aléatoire, qui sert de point de comparaison.
2.  [cite_start]**Parcours en largeur aléatoire (RandomBFS) :** (Section 3.2) Un BFS qui mélange l'ordre d'exploration des voisins à chaque étape [cite: 58-59].
3.  [cite_start]**Kruskal Aléatoire (RandomKruskal) :** (Section 3.1) Attribue des poids aléatoires à chaque arête et calcule l'arbre couvrant de poids minimum (MST) [cite: 50-51].
4.  [cite_start]**Algorithme de Wilson :** (Section 3.6) Un algorithme basé sur des marches aléatoires "sans boucle" (Loop-Erased Random Walk) qui garantit une distribution uniforme [cite: 85-86, 95].
5.  [cite_start]**Algorithme d'Aldous-Broder :** (Section 3.4) Un second algorithme basé sur une marche aléatoire simple, qui garantit aussi une distribution uniforme [cite: 70-75].

## 4. Comparaison des Algorithmes

*Les statistiques ont été calculées sur 100 échantillons (`noOfSamples = 100`).*

### Test 1 : Graphe `Grid(100, 100)` (10 000 sommets)

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 297 | 6 583 665 000 | 7 |
| RandomBFS | 297 | 5 946 697 783 | 8 |
| Kruskal | 595 | 11 443 606 071 | 10 |
| Wilson | 718 | 13 312 232 784 | 14 |
| Aldous-Broder | 706 | 13 249 085 276 | 19 |

### Test 2 : Graphe `Complete(200)` (200 sommets)

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 2 | 39 601 | 1 |
| RandomBFS | 2 | 39 601 | 3 |
| Kruskal | 32 | 263 477 | 6 |
| Wilson | 41 | 328 470 | 2 |
| Aldous-Broder | 42 | 330 863 | 2 |

---

## 5. Analyse des résultats

### Performances (Temps de calcul)

* **Sur la Grille (graphe "creux") :** Tous les algorithmes sont très rapides (moins de 20ms). Le `RandomBFS` (O(V+E)) est le plus rapide, suivi de près par `Kruskal` (O(E log E)). Les marches aléatoires (`Wilson`, `Aldous-Broder`) sont les plus lentes, ce qui est attendu.
* **Sur le Graphe Complet (graphe "dense") :** Les temps changent ! `Wilson` et `Aldous-Broder` deviennent extrêmement rapides (2ms). En effet, sur un graphe complet, une marche aléatoire trouve un sommet non-visité presque à chaque pas. `Kruskal` est ralenti (6ms) car il doit trier E ≈ V² arêtes. Les BFS restent quasi-instantanés.

### Structure des arbres (Statistiques)

Les données de nos deux tests révèlent **deux familles d'arbres** distinctes :

1.  **Famille BFS (BFS / RandomBFS) :**
    * Ces algorithmes produisent des arbres avec un **diamètre extrêmement faible** (297 sur la grille, 2 sur le graphe complet).
    * Visuellement (voir `randomBFS.png`), l'arbre est "plat" et "touffu", s'étendant à partir de la racine. Il ne ressemble pas à un labyrinthe.
    * Sur le graphe complet, le BFS et le RandomBFS produisent le même arbre en étoile (1 racine, 199 feuilles, d'où le diamètre de 2). L'aléatoire n'a aucun effet car tous les sommets sont à distance 1.

2.  **Famille Uniforme (Kruskal / Wilson / Aldous-Broder) :**
    * Ces trois algorithmes produisent des statistiques **très similaires** les uns aux autres.
    * Sur la grille, ils génèrent des arbres avec un **diamètre élevé** (~600-700) et beaucoup de feuilles (~3000). C'est ce qui crée les images de labyrinthes "tortueux" que nous avons obtenues.
    * Sur le graphe complet, ils produisent aussi des arbres similaires, avec un diamètre bien plus grand (~30-40) que le BFS.
    * [cite_start]Cela confirme l'hypothèse du PDF : les algorithmes générant un arbre uniformément aléatoire produisent des arbres aux propriétés structurelles très proches [cite: 145-147].