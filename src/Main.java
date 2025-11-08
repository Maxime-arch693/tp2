import Graph.*;
import GraphClasses.*;
import Graphics.*;
import RandomTreeAlgos.*; // Importe tous les algorithmes d'un coup

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JFrame;

public class Main {

  // ==================================================================
  //
  //            PANNEAU DE CONFIGURATION
  //
  // ==================================================================
  // Changez ces deux lignes pour configurer votre test

  private static final Algorithm ALGO_TO_USE = Algorithm.ALDOUS_BRODER;
  private static final GraphType GRAPH_TO_USE = GraphType.ERDOS_RENYI;

  // ==================================================================

  // Enum pour un choix d'algorithme propre et sécurisé
  private enum Algorithm {
    BFS,
    RANDOM_BFS,
    KRUSKAL,
    WILSON,
    ALDOUS_BRODER
  }

  // Enum pour un choix de graphe propre et sécurisé
  private enum GraphType {
    GRID,
    COMPLETE,
    ERDOS_RENYI,
    LOLLIPOP
  }

  // --- Le reste du code est automatique ---

  @SuppressWarnings("unused")
  private final static Random gen = new Random();
  static Grid grid = null; // Reste 'null' si ce n'est pas une grille

  public static void main(String argv[]) throws InterruptedException {

    System.out.println("Configuration: Algo=" + ALGO_TO_USE + ", Graphe=" + GRAPH_TO_USE);

    Graph graph = chooseFromGraphFamily();
    ArrayList<Edge> randomTree = null;

    int noOfSamples = 100;
    Stats stats = new Stats(noOfSamples);

    System.out.println("Starting experiments for " + noOfSamples + " samples...");

    long startTime = System.nanoTime();
    for (int i = 0; i < noOfSamples; i++) {
      randomTree = genTree(graph);
      stats.update(randomTree);
    }
    long totalTime = System.nanoTime() - startTime;

    stats.print(totalTime);

    // N'affiche la grille que si le graphe EST une grille
    if (grid != null) {
      showGrid(grid, randomTree);
    }
  }

  /**
   * Crée le graphe basé sur le choix dans GRAPH_TO_USE.
   * Modifiez les paramètres (ex: taille) ici si besoin.
   */
  private static Graph chooseFromGraphFamily() {
    grid = null; // Réinitialise au cas où

    switch (GRAPH_TO_USE) {
      case GRID:
        grid = new Grid(100, 100);
        return grid.graph;

      case COMPLETE:
        return new Complete(200).graph;

      case ERDOS_RENYI:
        return new ErdosRenyi(200, 10).graph;

      case LOLLIPOP:
        return new Lollipop(200).graph;

      default:
        // Par défaut, on retourne une grille
        grid = new Grid(100, 100);
        return grid.graph;
    }
  }

  /**
   * Lance le bon algorithme basé sur le choix dans ALGO_TO_USE.
   */
  public static ArrayList<Edge> genTree(Graph graph) {
    ArrayList<Edge> randomTree = new ArrayList<>();

    switch (ALGO_TO_USE) {
      case KRUSKAL:
        randomTree = RandomKruskal.generateTree(graph);
        break;

      case WILSON:
        randomTree = WilsonAlgorithm.generateTree(graph);
        break;

      case ALDOUS_BRODER:
        randomTree = AldousBroderAlgorithm.generateTree(graph);
        break;

      case RANDOM_BFS:
        ArrayList<Arc> arcTreeBFS = RandomBFS.generateTree(graph, 0);
        for (Arc a : arcTreeBFS) randomTree.add(a.support);
        break;

      case BFS:
      default:
        ArrayList<Arc> arcTreeDefault = BreadthFirstSearch.generateTree(graph, 0);
        for (Arc a : arcTreeDefault) randomTree.add(a.support);
        break;
    }
    return randomTree;
  }

  /**
   * Classe interne pour les statistiques
   */
  private static class Stats {
    public int nbrOfSamples;
    private int diameterSum = 0;
    private double eccentricitySum = 0;
    private long wienerSum = 0;
    private int[] degreesSum = {0, 0, 0, 0, 0};
    private int[] degrees;

    public Stats(int noOfSamples) {
      this.nbrOfSamples = noOfSamples;
    }

    public void print(long totalNanoTime) {
      System.out.println("\n--- Results on " + nbrOfSamples + " samples ---");
      System.out.println("Average eccentricity: "
        + (eccentricitySum / nbrOfSamples));
      System.out.println("Average wiener index: "
        + (wienerSum / nbrOfSamples));
      System.out.println("Average diameter: "
        + (diameterSum / nbrOfSamples));
      System.out.println("Average number of leaves: "
        + (degreesSum[1] / nbrOfSamples));
      System.out.println("Average number of degree 2 vertices: "
        + (degreesSum[2] / nbrOfSamples));
      System.out.println("Average computation time: "
        + (totalNanoTime / nbrOfSamples / 1_000_000) + "ms");
      System.out.println("Total computation time: "
        + (totalNanoTime / 1_000_000) + "ms");
    }

    public void update(ArrayList<Edge> randomTree) {
      RootedTree rooted = new RootedTree(randomTree, 0);
      diameterSum += rooted.getDiameter();
      eccentricitySum += rooted.getAverageEccentricity();
      wienerSum += rooted.getWienerIndex();

      degrees = rooted.getDegreeDistribution(4);
      for (int j = 1; j < 5; j++) {
        degreesSum[j] += degrees[j];
      }
    }
  }

  /**
   * Gère l'affichage Swing de la grille
   */
  private static void showGrid(
    Grid grid,
    ArrayList<Edge> randomTree
  ) throws InterruptedException {
    RootedTree rooted = new RootedTree(randomTree, 0);

    JFrame window = new JFrame("solution - " + ALGO_TO_USE);
    final Labyrinth laby = new Labyrinth(grid, rooted);

    laby.setStyleBalanced();
    laby.setShapeSmoothSmallNodes();

    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    window.getContentPane().add(laby);
    window.pack();
    window.setLocationRelativeTo(null);

    for (final Edge e : randomTree) {
      laby.addEdge(e);
    }
    laby.drawLabyrinth();
    window.setVisible(true);

    try {
      laby.saveImage("resources/random.png");
    } catch (IOException e1) {
      e1.printStackTrace();
    }
  }
}