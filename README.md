# TP 2 : Génération Aléatoire d'Arbres Couvrants

**Membres du binôme :**
* COUTON--BAUDOIN Maxime
* KOTCHKAREFF Ulyana

## 1. Description du projet

Ce projet implémente et compare plusieurs algorithmes de génération aléatoire d'arbres couvrants. L'objectif est de comparer à la fois leurs performances (temps de calcul) et les propriétés structurelles (diamètre, indice de Wiener...) des arbres qu'ils génèrent.

## 2. Utilisation

Le projet utilise un `Makefile`. Pour utiliser le projet, ouvrez un terminal et tapez :

1.  **Pour compiler :**
    ```bash
    make compile
    ```
2.  **Pour créer le fichier JAR :**
    ```bash
    make jar
    ```
3.  **Pour exécuter le programme principal :**
    ```bash
    make exec
    ```

### Configuration

* **Choix de l'algorithme :** Modifier la variable `ALGO_TO_USE` dans `src/Main.java`.
* **Choix du graphe :** Modifier la variable `GRAPH_TO_USE` dans `src/Main.java`.

## 3. Algorithmes implémentés

Nous avons implémenté les 5 algorithmes suivants, dont 4 aléatoires (le minimum requis) :

1.  **Parcours en largeur (BFS) :** L'algorithme de base non-aléatoire, qui sert de point de comparaison.
2.  **Parcours en largeur aléatoire (RandomBFS) :** (Section 3.2) Un BFS qui mélange l'ordre d'exploration des voisins à chaque étape.
3.  **Kruskal Aléatoire (RandomKruskal) :** (Section 3.1) Attribue des poids aléatoires à chaque arête et calcule l'arbre couvrant de poids minimum (MST).
4.  **Algorithme de Wilson :** (Section 3.6) Un algorithme basé sur des marches aléatoires "sans boucle" (Loop-Erased Random Walk) qui garantit une distribution uniforme.
5.  **Algorithme d'Aldous-Broder :** (Section 3.4) Un second algorithme basé sur une marche aléatoire simple, qui garantit aussi une distribution uniforme.

## 4. Comparaison des Algorithmes

*Les statistiques ont été calculées sur 100 échantillons (`noOfSamples = 100`). Les graphes non-grilles ont une taille de 200 sommets.*

---

### Test 1 : Graphe `Grid(100, 100)` (10 000 sommets)

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 297 | 6 583 665 000 | 7 |
| RandomBFS | 297 | 5 946 697 783 | 8 |
| Kruskal | 595 | 11 443 606 071 | 10 |
| Wilson | 718 | 13 312 232 784 | 14 |
| Aldous-Broder | 706 | 13 249 085 276 | 19 |

---

### Test 2 : Graphe `Complete(200)` (Graphe dense)

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 2 | 39 601 | 1 |
| RandomBFS | 2 | 39 601 | 3 |
| Kruskal | 32 | 263 477 | 6 |
| Wilson | 41 | 328 470 | 2 |
| Aldous-Broder | 42 | 330 863 | 2 |

---

### Test 3 : Graphe `Lollipop(200)` (Graphe "piégé")

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 68 | 379 358 | 1 |
| RandomBFS | 68 | 379 358 | 1 |
| Kruskal | 86 | 542 110 | 3 |
| Wilson | 91 | 573 303 | 1 |
| **Aldous-Broder** | **92** | **581 394** | **411** |

---

### Test 4 : Graphe `ErdosRenyi(200, 10)` (Graphe aléatoire)

| Algorithme | Diamètre Moyen | Indice Wiener Moyen | Temps (ms) |
| :--- | :---: | :---: | :---: |
| BFS (Base) | 7 | 96 842 | 0 |
| RandomBFS | 7 | 91 282 | 0 |
| Kruskal | 33 | 264 185 | 1 |
| Wilson | 42 | 329 695 | 0 |
| Aldous-Broder | 41 | 323 099 | 0 |

---

## 5. Analyse des résultats

### Performances (Temps de calcul)

* **Meilleure performance générale :** Sur 3 des 4 graphes, `Wilson`, `RandomBFS` et `BFS` sont les plus rapides (0-2ms).
* **Point faible de Kruskal :** `Kruskal` est plus lent sur le graphe **complet** (6ms) que les autres. Cela s'explique par sa complexité en O(E log E) : le graphe complet ayant beaucoup d'arêtes (E ≈ V²), le tri domine le temps d'exécution.
* **Point faible d'Aldous-Broder :** L'algorithme est devenu *extrêmement* lent (411ms) sur le graphe **Lollipop**. La structure en "goulot d'étranglement" de ce graphe piège la marche aléatoire, qui peine à couvrir l'ensemble du graphe.
* **Conclusion (Performance) :** L'algorithme de `Wilson` semble être le meilleur compromis, restant très rapide sur tous les types de graphes, y compris les graphes "piégés" où `Aldous-Broder` échoue.

### Structure des arbres (Statistiques)

Nos tests confirment visuellement et statistiquement les prédictions du PDF. On observe deux familles d'arbres :

1.  **Famille BFS (BFS / RandomBFS) :**
    * Ces algorithmes produisent des arbres avec un **diamètre très faible** (ex: 2 sur le graphe complet, 7 sur Erdos-Renyi).
    * Visuellement (sur la grille), l'arbre est "plat" et "touffu", s'étendant par vagues depuis la racine.
    * Sur les graphes `Complete` et `Lollipop`, l'aléatoire du `RandomBFS` n'a *aucun effet* : les statistiques sont identiques au BFS standard.

2.  **Famille Uniforme (Kruskal / Wilson / Aldous-Broder) :**
    * Ces trois algorithmes produisent des statistiques **très similaires** les uns aux autres sur tous les graphes (Diamètre, Indice Wiener, nombre de feuilles...).
    * Sur tous les graphes, ils génèrent des arbres avec un **diamètre bien plus élevé** que les BFS (ex: 41 contre 7 sur Erdos-Renyi).
    * Cela confirme l'hypothèse du PDF : les algorithmes générant un arbre uniformément aléatoire produisent des arbres aux propriétés structurelles très proches, qui "se ressemblent assez fortement".