import java.util.ArrayList;
import java.util.stream.StreamSupport;

public class ShortestRoute {
    public int height, width;
    public double INF = 1000000000;
    public int[][] bestHamiltonian;
    public double[][] dp;
    public int startRow, startCol;
    public int startLoc;
    public ArrayList<ArrayList<Double>> dist;
    public ArrayList<ArrayList<Integer>> objectives;
    public ShortestRoute(int height, int width, int startRow, int startCol, ArrayList<ArrayList<Double>> dist, ArrayList<ArrayList<Integer>> objectives) {
        this.height = height;
        this.width = width;
        this.startRow = startRow;
        this.startCol = startCol;
        startLoc = startRow * width + startCol;
        this.dist = dist;
        this.objectives = objectives;
        int n = objectives.size();
        this.bestHamiltonian = new int[(1 << n)][n];
        this.dp = new double[(1 << n)][n];
        for(int i = 0; i < (1 << n); i++){
            for(int j = 0; j < n; j++){
                dp[i][j] = INF;
                bestHamiltonian[i][j] = -1;
            }
        }
    }
    public void compute(){
        int n = objectives.size();
        for(int i = 0; i < n; i++){
            int obj = objectives.get(i).get(0) * width + objectives.get(i).get(1);
            dp[(1 << i)][i] = dist.get(startLoc).get(obj);
        }
        for(int mask = 1; mask < (1 << n); mask++){
            for(int i = 0; i < n; i++){
                int firstPos = objectives.get(i).get(0) * width + objectives.get(i).get(1);
                if((mask & (1 << i)) != 0){
                    // we want to update dp[mask][i]
                    for(int j = 0; j < n; j++){
                        int secondPos = objectives.get(j).get(0) * width + objectives.get(j).get(1);
                        if(j != i && (mask & (1 << j)) != 0){
                            if(dp[mask][i] > dp[(mask ^ (1 << i))][j] + dist.get(secondPos).get(firstPos)){
                                dp[mask][i] = dp[(mask ^ (1 << i))][j] + dist.get(secondPos).get(firstPos);
                                bestHamiltonian[mask][i] = j;
                            }
                        }
                    }
                }
            }
        }
    }
    public ArrayList<Integer> bestOrder() {
        ArrayList<Integer> ansArray = new ArrayList<>();
        int maxMask = -1; // msk is the best mask
        // not everything might be reachable, msk is the best out of reachable
        double bestCost = INF; int n = objectives.size();
        for(int i = (1 << n) - 1; i >= 1; i--){
            for(int j = 0; j < n; j++){
                if((i & (1 << j)) != 0 && dp[i][j] < INF){
                    maxMask = i; break;
                }
            }
            if(maxMask != -1) break;
        }
        if(maxMask == -1){
            return ansArray; // no objective can be reached
        }
        int fullMask = maxMask; int bestStart = -1;
        for(int i = 0; i < objectives.size(); i++){
            // what is our best cost if we start with ith objective
            if((maxMask & (1 << i)) == 0){
                continue;
            }
            int firstPos = objectives.get(i).get(0) * width + objectives.get(i).get(1);
            double curCost = dp[fullMask][i] + dist.get(startLoc).get(firstPos);
            if(curCost < bestCost){
                bestCost = curCost;
                bestStart = i;
            }
        }
        int curObj = bestStart;
        while(fullMask > 0){
            ansArray.add(curObj);
            int next = bestHamiltonian[fullMask][curObj];
            if(next == -1) break;
            fullMask ^= (1 << curObj); curObj = next;
        }
        return ansArray;
    }
}
