package RandomTreeAlgos;

import Graph.Arc;
import Graph.Graph;

// Importation de java.util.* pour Collections, List, Arrays, etc.
import java.util.*;


// La classe est renommée en RandomBFS
public class RandomBFS {

  Graph graph;
  Queue<Arc> frontier;
  ArrayList<Arc> tree;
  BitSet reached;

  // --- C'EST LA MÉTHODE MODIFIÉE ---
  private void push(int vertex) {
    // 1. Récupérer tous les arcs sortants
    Arc[] arcs = graph.outEdges(vertex);

    // 2. Les mettre dans une liste et les mélanger
    List<Arc> arcsList = Arrays.asList(arcs);
    Collections.shuffle(arcsList); // La ligne clé qui ajoute l'aléatoire

    // 3. Les ajouter à la frontière dans le nouvel ordre aléatoire
    for (Arc arc : arcsList) {
      frontier.offer(arc);
    }
  }

  private void explore(Arc nextArc) {
    if (reached.get(nextArc.getDest())) return;
    reached.set(nextArc.getDest());
    tree.add(nextArc);
    push(nextArc.getDest());
  }

  private void bfs(int startingVertex) {
    reached.set(startingVertex);
    push(startingVertex);
    while (!frontier.isEmpty()) {
      explore(frontier.poll());
    }
  }

  // Le constructeur est renommé en RandomBFS
  private RandomBFS (Graph graph) {
    this.graph = graph;
    this.frontier = new LinkedList<>();
    this.tree = new ArrayList<>();
    this.reached = new BitSet(graph.order);
  }

  // La méthode statique utilise maintenant RandomBFS
  public static ArrayList<Arc> generateTree(Graph graph, int root) {
    RandomBFS algo = new RandomBFS(graph);
    algo.bfs(root);
    return algo.tree;
  }

}