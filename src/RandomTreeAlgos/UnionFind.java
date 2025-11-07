package RandomTreeAlgos;

/**
 * Structure de données Union-Find (ou Disjoint Set Union).
 * Elle est optimisée avec :
 * 1. Union par rang (pour équilibrer les arbres).
 * 2. Compression de chemin (pour aplatir les arbres lors des find).
 *
 * La complexité pour `find` et `union` est O(α(V)) (quasi-constante).
 * Nécessaire pour l'algorithme de Kruskal (Section 3.3).
 */
public class UnionFind {

  private int[] parent; // parent[i] = parent du sommet i
  private int[] rank;   // rank[i] = "hauteur" de l'arbre dont i est la racine
  private int count;    // Nombre d'ensembles disjoints

  /**
   * Initialise la structure pour n sommets.
   * Au début, chaque sommet est son propre parent (n ensembles).
   * @param n Le nombre de sommets.
   */
  public UnionFind(int n) {
    if (n < 0) throw new IllegalArgumentException();
    count = n;
    parent = new int[n];
    rank = new int[n];
    for (int i = 0; i < n; i++) {
      parent[i] = i;
      rank[i] = 0; // Au début, tous les rangs sont à 0
    }
  }

  /**
   * Trouve la racine (représentant) de l'ensemble contenant i.
   * Applique la compression de chemin.
   * @param i Le sommet à trouver.
   * @return La racine de l'ensemble de i.
   */
  public int find(int i) {
    if (parent[i] == i) {
      return i;
    }
    // Compression de chemin :
    // On rattache i directement à la racine trouvée
    parent[i] = find(parent[i]);
    return parent[i];
  }

  /**
   * Vérifie si p et q sont dans le même ensemble.
   * @return true s'ils sont connectés, false sinon.
   */
  public boolean isConnected(int p, int q) {
    return find(p) == find(q);
  }

  /**
   * Fusionne les ensembles contenant p et q.
   * Utilise l'union par rang pour optimiser.
   * @param p Un sommet.
   * @param q L'autre sommet.
   */
  public void union(int p, int q) {
    int rootP = find(p);
    int rootQ = find(q);

    if (rootP == rootQ) return; // Déjà dans le même ensemble

    // Union par rang :
    // On attache l'arbre le plus petit (en rang)
    // sous la racine de l'arbre le plus grand.
    if (rank[rootP] < rank[rootQ]) {
      parent[rootP] = rootQ;
    } else if (rank[rootP] > rank[rootQ]) {
      parent[rootQ] = rootP;
    } else {
      // Les rangs sont égaux
      parent[rootQ] = rootP;
      rank[rootP]++; // On augmente le rang de la nouvelle racine
    }
    count--; // On a fusionné deux ensembles, donc un de moins
  }

  /**
   * @return Le nombre d'ensembles disjoints restants.
   */
  public int getCount() {
    return count;
  }
}