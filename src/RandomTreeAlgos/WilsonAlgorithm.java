package RandomTreeAlgos;

import Graph.Arc;
import Graph.Edge;
import Graph.Graph;

import java.util.ArrayList;
import java.util.Random;

/**
 * Implémente l'algorithme 3.6 : Algorithme de Wilson.
 * * Cet algorithme génère un arbre couvrant aléatoire avec
 * une distribution UNIFORME, tout comme RandomKruskal.
 * * Il est basé sur des marches aléatoires "loop-erased" (sans boucle).
 * Complexité : L'analyse est complexe, mais il est souvent efficace en pratique.
 */
public class WilsonAlgorithm {

  private static final Random gen = new Random();

  public static ArrayList<Edge> generateTree(Graph graph) {

    ArrayList<Edge> treeEdges = new ArrayList<>();

    // 1. Marquer les sommets qui sont dans l'arbre
    boolean[] inTree = new boolean[graph.order];

    // 2. Choisir un sommet initial (arbitraire, ex: 0) et l'ajouter à l'arbre
    int root = 0; // On peut aussi le prendre au hasard
    inTree[root] = true;
    int verticesInTree = 1;

    // Pour mémoriser le chemin de la marche aléatoire (efface les cycles)
    // predecessor[v] = l'arc qui a mené à v
    Arc[] predecessor = new Arc[graph.order];

    // 3. Tant que l'arbre ne couvre pas tous les sommets
    while (verticesInTree < graph.order) {

      // 4. Choisir un sommet 'u' qui N'EST PAS dans l'arbre
      int u = gen.nextInt(graph.order);
      while (inTree[u]) {
        u = (u + 1) % graph.order; // On prend le prochain
      }

      // 5. Commencer une marche aléatoire depuis 'u'
      int current = u;
      while (!inTree[current]) {
        // On prend un voisin au hasard
        Arc nextArc = graph.getRandomNeighbor(current);
        if (nextArc == null) continue; // Si sommet isolé (ne devrait pas arriver)

        // On mémorise l'arc utilisé.
        // Si on repasse par 'current', on écrase l'ancienne valeur.
        // C'est l'astuce qui efface les cycles !
        predecessor[current] = nextArc;

        current = nextArc.getDest();
      }

      // 6. La marche a atteint un sommet 'w' (ici 'current') qui est dans l'arbre.
      // On retrace le chemin simple de 'u' à 'w' et on l'ajoute à l'arbre.
      int v = u;
      while (v != current) {
        Arc arcToAdd = predecessor[v];
        if (arcToAdd == null) break; // Sécurité

        // On ajoute l'arête
        treeEdges.add(arcToAdd.support);

        // On marque le sommet comme étant dans l'arbre
        inTree[v] = true;
        verticesInTree++;

        // On passe au sommet suivant du chemin
        v = arcToAdd.getDest();

        // On efface le prédécesseur pour la prochaine marche
        predecessor[arcToAdd.getSource()] = null;
      }
    }

    return treeEdges;
  }
}