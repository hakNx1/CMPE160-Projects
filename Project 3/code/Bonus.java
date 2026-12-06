import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Bonus {
    public static double round(double x) {
        int y = (int)Math.floor(x * 1000);
        if(y % 10 == 9) y += 1;
        y = (y / 10);
        return y / 100.0;
    }
    private static boolean isBadColor(Color color) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue();
        double brightness = 0.299 * r + 0.587 * g + 0.114 * b;
        return brightness > 150;
    }
    public static void main(String[] args) {
        try {
            PrintStream fileOut = new PrintStream(new FileOutputStream("out/bonus.txt"));
            System.setOut(fileOut); // Redirect standard output to the file
        } catch (IOException e) {
            System.err.println("Failed to redirect output: " + e.getMessage());
        }
        boolean drawMode = false;
        String mapFileName, travelCostsFileName, objectivesFileName;
        if (args.length > 0 && args[0].equals("-draw")) {
            drawMode = true;
            if (args.length < 4) {
                System.exit(1);
            }
            mapFileName = args[1];
            travelCostsFileName = args[2];
            objectivesFileName = args[3];
        } else {
            if (args.length < 3) {
                System.exit(1);
            }
            mapFileName = args[0];
            travelCostsFileName = args[1];
            objectivesFileName = args[2];
        }
        double INF = 1000000000;
        int width = 0, height = 0;
        int startRow = 0, startCol = 0;
        ArrayList<ArrayList<Tile>> map = new ArrayList<>();
        ArrayList<ArrayList<Double>> dist = new ArrayList<>();
        ArrayList<ArrayList<Integer>> objectives = new ArrayList<>();
        // read mapData.txt
        try {
            File file = new File(mapFileName);
            Scanner scanner = new Scanner(file);
            if (scanner.hasNextInt()) {
                width = scanner.nextInt();
                height = scanner.nextInt();
                // create map array
                for (int i = 0; i < height; i++) {
                    ArrayList<Tile> row = new ArrayList<>();
                    for (int j = 0; j < width; j++) {
                        row.add(null);
                    }
                    map.add(row);
                }
                // create distance array
                for (int i = 0; i < height * width; i++) {
                    ArrayList<Double> row = new ArrayList<>();
                    for (int j = 0; j < height * width; j++) {
                        row.add(INF);
                    }
                    dist.add(row);
                    dist.get(i).set(i,0.0);
                }
                while (scanner.hasNextInt()) {
                    int x = scanner.nextInt(); // column
                    int y = scanner.nextInt(); // row
                    int type = scanner.nextInt(); // 0: grass, 1: sand, 2: impassable
                    Tile currentTile = new Tile(y, x, type);
                    map.get(y).set(x, currentTile);
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - " + mapFileName);
        }
        // read travelCosts.txt
        try {
            File file = new File(travelCostsFileName);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextInt()) {
                int x1 = scanner.nextInt(); // column
                int y1 = scanner.nextInt(); // row
                int x2 = scanner.nextInt();
                int y2 = scanner.nextInt();
                double cost = scanner.nextDouble();
                Tile t1 = map.get(y1).get(x1);
                Tile t2 = map.get(y2).get(x2);
                t1.addNeighbor(t2);
                t2.addNeighbor(t1);
                // set the costs
                dist.get(y1 * width + x1).set(y2 * width + x2, cost);
                dist.get(y2 * width + x2).set(y1 * width + x1, cost);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - " + travelCostsFileName);
        }
        // read objectives.txt
        try {
            File file = new File(objectivesFileName);
            Scanner scanner = new Scanner(file);
            // Read starting point
            if (scanner.hasNextInt()) {
                int startX = scanner.nextInt(); // column
                int startY = scanner.nextInt(); // row
                startCol = startX;
                startRow = startY;
            } else {
                System.err.println("Error reading starting point from " + objectivesFileName);
            }
            // Read objective points
            while (scanner.hasNextInt()) {
                int objCol = scanner.nextInt(); // column
                int objRow = scanner.nextInt(); // row
                // add the objective coordinates into objectives array
                ArrayList<Integer> obj = new ArrayList<>();
                obj.add(objRow);
                obj.add(objCol);
                objectives.add(obj);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - " + objectivesFileName);
        }

        PathFinder p = new PathFinder(height, width, dist, objectives);
        p.allPairsShortestPaths(dist);
        ShortestRoute finder = new ShortestRoute(height, width, startRow, startCol, dist, objectives);
        finder.compute();
        ArrayList<Integer> objOrder = finder.bestOrder();
        ArrayList<Integer> bonusPath = new ArrayList<>();
        int currentVertex = startRow * width + startCol;
        bonusPath.add(currentVertex);
        double totalCost = 0; int stepCount = 0;
        for(int i = 0; i < objOrder.size(); i++){
            int curIndex = objOrder.get(i);
            int nextVertex = objectives.get(curIndex).get(0) * width + objectives.get(curIndex).get(1);
            if(p.dist.get(currentVertex).get(nextVertex) >= INF){
                //System.out.println("No Hamiltonian found!");
                break;
            }
            ArrayList<Integer> path = p.constructPath(currentVertex, nextVertex);
            for(int j = 1; j < path.size(); j++){
                bonusPath.add(path.get(j));
                totalCost += p.dist.get(currentVertex).get(path.get(j));
                System.out.printf(
                        "Step Count: %d, move to (%d, %d). Total Cost: %.2f.\n",
                        stepCount + 1,
                        path.get(j) % width,
                        path.get(j) / width,
                        round(totalCost)
                );
                currentVertex = path.get(j); stepCount++;
            }
            bonusPath.add(-1);
            System.out.println("Objective " + (curIndex + 1) + " reached!");
            if(i == objOrder.size() - 1){
                ArrayList<Integer> lastPath = p.constructPath(currentVertex, startRow * width + startCol);
                for(int j = 1; j < lastPath.size(); j++){
                    bonusPath.add(lastPath.get(j));
                    totalCost += p.dist.get(currentVertex).get(lastPath.get(j));
                    System.out.printf(
                            "Step Count: %d, move to (%d, %d). Total Cost: %.2f.\n",
                            stepCount + 1,
                            lastPath.get(j) % width,
                            lastPath.get(j) / width,
                            round(totalCost)
                    );
                    currentVertex = lastPath.get(j); stepCount++;
                }
            }
        }
        System.out.printf("Total Step: %d, Total Cost: %.2f", stepCount, round(totalCost));
        bonusPath.add(startRow * width + startCol);
        if(drawMode) {
            MapDraw m = new MapDraw(height, width, startRow, startCol, map, objectives);
            StdDraw.setCanvasSize(width * 40, height * 40);
            StdDraw.enableDoubleBuffering();
            StdDraw.setXscale(0, width);
            StdDraw.setYscale(0, height);
            m.isBonus = true; Random rand = new Random(); Color color;
            do {
                color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
            } while (isBadColor(color));
            for(int i = 0; i < bonusPath.size(); i++){
                int currentLocation = bonusPath.get(i);
                if(currentLocation == -1){
                    m.update(); continue;
                }
                boolean isObjective = (i < bonusPath.size() - 1) && (bonusPath.get(i + 1) == -1);
                if(i == bonusPath.size() - 1) isObjective = true;
                m.knightRow = currentLocation / width; m.knightCol = currentLocation % width;
                //m.hasRedDot[currentLocation / width][currentLocation % width] = true;
                if(isObjective){
                    m.hasObjective[currentLocation / width][currentLocation % width] = false;
                    // now change the color for the new path
                    do {
                        color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
                    } while (isBadColor(color));
                }
                m.colors[currentLocation / width][currentLocation % width] = color;
                m.drawMap();
                StdDraw.show();
                if(!isObjective) StdDraw.pause(100);
                else StdDraw.pause(200);
            }
        }
    }
}
