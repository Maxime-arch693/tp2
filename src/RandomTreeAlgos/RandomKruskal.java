package RandomTreeAlgos;

import Graph.Edge;
import Graph.Graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * Implémente l'algorithme 3.1 : Arbre couvrant de poids minimum aléatoire.
 * C'est une application directe de l'algorithme de Kruskal
 * sur un graphe dont les arêtes ont des poids aléatoires.
 *
 * Complexité : O(E log E) à cause du tri des arêtes.
 */
public class RandomKruskal {

  private static final Random gen = new Random();

  /**
   * Génère un arbre couvrant aléatoire en utilisant l'algo de Kruskal.
   * @param graph Le graphe source.
   * @return Une liste d'arêtes formant l'arbre couvrant.
   */
  public static ArrayList<Edge> generateTree(Graph graph) {

    // 1. Récupérer toutes les arêtes
    // Note : graph.getAllEdges() doit être implémentée (nous l'avons fait à l'étape 1)
    ArrayList<Edge> allEdges = graph.getAllEdges();

    // 2. Attribuer un poids réel aléatoire à chaque arête
    for (Edge e : allEdges) {
      e.weight = gen.nextDouble(); // Poids aléatoire entre 0.0 et 1.0
    }

    // 3. Trier les arêtes par poids croissant
    // La classe Edge a déjà une méthode compareTo(Edge e)
    Collections.sort(allEdges);

    // 4. Appliquer Kruskal
    ArrayList<Edge> treeEdges = new ArrayList<>();
    UnionFind uf = new UnionFind(graph.order);

    int edgesAdded = 0;
    int totalEdgesNeeded = graph.order - 1;

    for (Edge e : allEdges) {
      // Si on a assez d'arêtes, on s'arrête
      if (edgesAdded == totalEdgesNeeded) {
        break;
      }

      // 5. Vérifier si l'ajout de l'arête crée un cycle
      // On le fait en vérifiant si les deux extrémités sont déjà connectées
      if (!uf.isConnected(e.getSource(), e.getDest())) {
        // Pas de cycle : on ajoute l'arête à l'arbre
        treeEdges.add(e);

        // On fusionne les deux ensembles
        uf.union(e.getSource(), e.getDest());

        edgesAdded++;
      }
    }

    return treeEdges;
  }
}