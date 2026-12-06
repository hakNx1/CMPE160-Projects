import java.util.*;
public class PathFinder {
    public int h,w; // height and width of the grid
    public double INF = 1000000000;
    public ArrayList<ArrayList<Double>> dist; // (h * w) x (h * w) array
    public int[][] best; // (h * w) x (h * w) array
    public PathFinder(int h, int w, ArrayList<ArrayList<Double>> dist, ArrayList<ArrayList<Integer>> objectives) {
        this.h = h;
        this.w = w;
        this.dist = dist;
        this.best = new int[h * w][h * w];
        for(int i = 0; i < h * w; i++) {
            for(int j = 0; j < h * w; j++) {
                best[i][j] = -1;
            }
        }
    }
    public void allPairsShortestPaths(ArrayList<ArrayList<Double>> dist){
        int N = dist.size(); // N = h * w (total number of vertices)
        // floyd warshall algorithm
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                for (int j = 0; j < N; j++) {
                    if (dist.get(i).get(k) < INF && dist.get(k).get(j) < INF) {
                        if(dist.get(i).get(j) > dist.get(i).get(k) + dist.get(k).get(j)) {
                            dist.get(i).set(j, dist.get(i).get(k) + dist.get(k).get(j));
                            best[i][j] = k;
                        }
                    }
                }
            }
        }
    }
    public ArrayList<Integer> constructPath(int i, int j){
        // i = start node, j = end node
        ArrayList<Integer> path = new ArrayList<>();
        if(dist.get(i).get(j) >= INF){
            return null;
        }
        if(i == j){
            path.add(i);
            return path;
        }
        ArrayList<Integer> inNodes = intermediatePath(i, j);
        path.add(i);
        path.addAll(inNodes);
        path.add(j);
        return path;
    }
    public ArrayList<Integer> intermediatePath(int i, int j){
        ArrayList<Integer> nodes = new ArrayList<>();
        if(best[i][j] == -1){
            return nodes;
        }
        int k = best[i][j];
        nodes.addAll(intermediatePath(i, k));
        nodes.add(k);
        nodes.addAll(intermediatePath(k, j));
        return nodes;
    }
}
