import Graph.*;
import GraphClasses.*;
import Graphics.*;
// IMPORTATION DES 5 ALGORITHMES
import RandomTreeAlgos.BreadthFirstSearch;
import RandomTreeAlgos.RandomBFS;
import RandomTreeAlgos.RandomKruskal;
import RandomTreeAlgos.WilsonAlgorithm;
import RandomTreeAlgos.AldousBroderAlgorithm; // <-- NOUVEL IMPORT

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JFrame;

public class Main {

  @SuppressWarnings("unused")
  private final static Random gen = new Random();

  static Grid grid = null;

  public static void main(String argv[]) throws InterruptedException {

    Graph graph = chooseFromGraphFamily();
    ArrayList<Edge> randomTree = null;

    // Augmentez ce nombre pour de meilleures stats
    int noOfSamples = 100; // J'ai augmenté pour vous
    Stats stats = new Stats(noOfSamples);

    System.out.println("Starting experiments for " + noOfSamples + " samples...");

    for (int i = 0; i < noOfSamples; i++) {
      randomTree = genTree(graph);
      stats.update(randomTree);
    }
    stats.print();

    if (grid != null) showGrid(grid, randomTree);
  }

  private static Graph chooseFromGraphFamily() {
  // Parametriser ici cette fonction afin de pouvoir choisir
    // quelle classe de graphe utiliser

    // ANCIEN TEST :
    // grid = new Grid(100, 100); // Taille de grille plus petite pour tests rapides
    // Graph graph = grid.graph;

    // NOUVEAU TEST :
    grid = null; // Important si ce n'est pas une grille
    Graph graph = new Complete(200).graph; // Graphe complet de 200 sommets

    // Décommentez pour tester d'autres graphes
    // grid = null; // Important si ce n'est pas une grille
    // Graph graph = new ErdosRenyi(200, 10).graph;
    // Graph graph = new Lollipop(200).graph;
    return graph;
  }

  // --- MÉTHODE genTree MISE À JOUR ---
  public static ArrayList<Edge> genTree(Graph graph) {

    // ==============================================================
    // CHOISISSEZ VOTRE ALGORITHME ICI :
    // Options: "BFS" (l'original non-aléatoire)
    //          "RANDOM_BFS" (Section 3.2)
    //          "KRUSKAL" (Section 3.1)
    //          "WILSON" (Section 3.6)
    //          "ALDOUS_BRODER" (Section 3.4)
    // ==============================================================
    String algoToUse = "ALDOUS_BRODER"; // <-- CHANGEZ CETTE LIGNE
    // ==============================================================


    ArrayList<Edge> randomTree = new ArrayList<>();

    switch (algoToUse) {
      case "KRUSKAL":
        randomTree = RandomKruskal.generateTree(graph);
        return randomTree;

      case "WILSON":
        randomTree = WilsonAlgorithm.generateTree(graph);
        return randomTree;

      case "ALDOUS_BRODER": // <-- NOUVEAU CAS
        randomTree = AldousBroderAlgorithm.generateTree(graph);
        return randomTree;

      case "RANDOM_BFS":
        ArrayList<Arc> arcTreeBFS = RandomBFS.generateTree(graph, 0);
        for (Arc a : arcTreeBFS) randomTree.add(a.support);
        return randomTree;

      case "BFS":
      default:
        ArrayList<Arc> arcTreeDefault = BreadthFirstSearch.generateTree(graph, 0);
        for (Arc a : arcTreeDefault) randomTree.add(a.support);
        return randomTree;
    }
  }

  // ... (La classe Stats reste inchangée) ...
  private static class Stats {
    public int nbrOfSamples = 10;
    private int diameterSum = 0;
    private double eccentricitySum = 0;
    private long wienerSum = 0;
    private int degreesSum[] = {0, 0, 0, 0, 0};
    private int degrees[];
    long startingTime = 0;

    public Stats(int noOfSamples) {
      this.nbrOfSamples = noOfSamples;
      this.startingTime = System.nanoTime();
    }

    public void print() {
      long delay = System.nanoTime() - startingTime;

      System.out.println("On " + nbrOfSamples + " samples:");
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
        + delay / (nbrOfSamples * 1_000_000) + "ms");
    }

    public void update(ArrayList<Edge> randomTree) {
      RootedTree rooted = new RootedTree(randomTree, 0);
      diameterSum = diameterSum + rooted.getDiameter();
      eccentricitySum = eccentricitySum + rooted.getAverageEccentricity();
      wienerSum = wienerSum + rooted.getWienerIndex();
      degrees = rooted.getDegreeDistribution(4);
      for (int j = 1; j < 5; j++) {
        degreesSum[j] = degreesSum[j] + degrees[j];
      }
    }
  }

  // ... (La méthode showGrid reste inchangée) ...
  private static void showGrid(
    Grid grid,
    ArrayList<Edge> randomTree
  ) throws InterruptedException {
    RootedTree rooted = new RootedTree(randomTree, 0);

    JFrame window = new JFrame("solution");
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