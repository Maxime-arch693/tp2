package Graph;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random; // Import nécessaire pour la sélection aléatoire

public class Graph {
  // classe de graphe non orientés permettant de manipuler
  // en même temps des arcs (orientés)
  // pour pouvoir stocker un arbre couvrant, en plus du graphe

  public int order;
  public int upperBound;
  int edgeCardinality;

  ArrayList<LinkedList<Edge>> incidency;
  ArrayList<LinkedList<Arc>> inIncidency;
  ArrayList<LinkedList<Arc>> outIncidency;

  // Un générateur aléatoire pour les méthodes futures
  private static final Random gen = new Random();

  public Graph(int upperBound) {
    // Au début, upperBound==order

    // --- IMPLÉMENTATION ---
    this.order = upperBound; // On suppose order == upperBound pour l'instant
    this.upperBound = upperBound;
    this.edgeCardinality = 0;

    // !! INITIALISATION NÉCESSAIRE !!
    // On crée les listes principales
    incidency = new ArrayList<>(upperBound);
    inIncidency = new ArrayList<>(upperBound);
    outIncidency = new ArrayList<>(upperBound);

    // Et on initialise une LinkedList vide pour CHAQUE sommet
    // C'est l'oubli de cette partie qui cause le NullPointerException
    for (int i = 0; i < upperBound; i++) {
      incidency.add(new LinkedList<Edge>());
      inIncidency.add(new LinkedList<Arc>());
      outIncidency.add(new LinkedList<Arc>());
    }
    // --- FIN IMPLÉMENTATION ---
  }

  public boolean isVertex(int vertex) {
    // --- IMPLÉMENTATION ---
    // Une simple vérification des bornes
    return vertex >= 0 && vertex < order;
    // --- FIN IMPLÉMENTATION ---
  }

  public void addVertex(int vertex) {
    // (Non prioritaire si l'ordre est fixe au début)
    // à compléter
  }

  public void deleteVertex(int vertex){
    // (Nécessaire pour l'algo 3.9, mais pas pour les 4 requis)
    // à compléter
  }

  public void ensureVertex(int vertex) {
    // Synonime de addVertex ?
    // à compléter
  }

  public void addArc(Arc arc) {
    // --- IMPLÉMENTATION ---
    // Ajoute l'arc aux listes d'adjacence orientées
    outIncidency.get(arc.getSource()).add(arc);
    inIncidency.get(arc.getDest()).add(arc);
    // --- FIN IMPLÉMENTATION ---
  }

  public void addEdge(Edge edge) {
    // --- IMPLÉMENTATION ---
    // Ajoute l'arête non-orientée aux deux listes d'incidence
    incidency.get(edge.source).add(edge);
    incidency.get(edge.dest).add(edge);

    // Crée les deux arcs (orientés) correspondants
    Arc arcForward = new Arc(edge, false); // Arc source -> dest
    Arc arcBackward = new Arc(edge, true); // Arc dest -> source

    // Ajoute les arcs
    addArc(arcForward);
    addArc(arcBackward);

    edgeCardinality++;
    // --- FIN IMPLÉMENTATION ---
  }

  public Arc[] outEdges(int vertex) {
    // Cette méthode était correcte et ne plantera plus
    // car outIncidency.get(vertex) n'est plus null.
    return outIncidency.get(vertex).toArray(new Arc[0]);
  }

  // --- MÉTHODES UTILITAIRES AJOUTÉES POUR LES ÉTAPES FUTURES ---

  /**
   * Renvoie le degré sortant (nombre de voisins) d'un sommet.
   * Complexité : O(1) (si LinkedList maintient sa taille, ce qui est le cas).
   */
  public int getDegree(int vertex) {
    return outIncidency.get(vertex).size();
  }

  /**
   * Renvoie un arc sortant (voisin) au hasard.
   * Nécessaire pour les algos de Wilson (3.6) et Aldous-Broder (3.4).
   * Complexité : O(deg(v)) (à cause de toArray), ce qui est optimal.
   */
  public Arc getRandomNeighbor(int vertex) {
    Arc[] neighbors = outEdges(vertex);
    if (neighbors.length == 0) {
      return null;
    }
    return neighbors[gen.nextInt(neighbors.length)];
  }

  /**
   * Renvoie une liste de TOUTES les arêtes du graphe, sans doublon.
   * Nécessaire pour l'algo de Kruskal (3.1).
   * Complexité : O(V+E) - On parcourt toutes les listes d'incidence.
   */
  public ArrayList<Edge> getAllEdges() {
    ArrayList<Edge> allEdges = new ArrayList<>(edgeCardinality);
    for (int u = 0; u < order; u++) {
      for (Edge e : incidency.get(u)) {
        // Astuce pour éviter les doublons :
        // On n'ajoute l'arête (u,v) que si u < v
        if (u < e.oppositeExtremity(u)) {
          allEdges.add(e);
        }
      }
    }
    return allEdges;
  }
}