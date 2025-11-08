package RandomTreeAlgos;

import Graph.Arc;
import Graph.Edge;
import Graph.Graph;

import java.util.ArrayList;
import java.util.Random;

/**
 * Implémente l'algorithme 3.4 : Algorithme d'Aldous-Broder.
 *
 * Cet algorithme génère un arbre couvrant aléatoire avec
 * une distribution UNIFORME, basé sur une marche aléatoire simple.
 *
 * Complexité : Dépend du "temps de couverture" du graphe, peut être lent.
 */
public class AldousBroderAlgorithm {

  private static final Random gen = new Random();

  public static ArrayList<Edge> generateTree(Graph graph) {

    ArrayList<Edge> treeEdges = new ArrayList<>();

    // 1. Marquer les sommets qui ont été visités
    boolean[] visited = new boolean[graph.order];

    // 2. Choisir un sommet de départ au hasard
    int current = gen.nextInt(graph.order);
    visited[current] = true;
    int visitedCount = 1;

    // 3. Tant que l'arbre ne couvre pas tous les sommets
    while (visitedCount < graph.order) {

      // 4. Prendre un voisin au hasard
      // (getRandomNeighbor est dans votre Graph.java de l'Étape 1)
      Arc randomArc = graph.getRandomNeighbor(current);
      if (randomArc == null) continue; // Sommet isolé

      int nextVertex = randomArc.getDest();

      // 5. Si ce voisin n'a pas encore été visité...
      if (!visited[nextVertex]) {
        // ...on l'ajoute à l'arbre
        visited[nextVertex] = true;
        visitedCount++;
        treeEdges.add(randomArc.support);
      }

      // 6. On continue la marche, que le sommet ait été visité ou non
      current = nextVertex;
    }

    return treeEdges;
  }
}