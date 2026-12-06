import java.util.ArrayList;
import java.awt.Color;

public class MapDraw {
    private int height, width;
    public int knightRow, knightCol;
    ArrayList<ArrayList<Tile>> map;
    ArrayList<ArrayList<Integer>> objectives;
    public boolean[][] hasObjective;
    public boolean[][] hasRedDot;
    public boolean isBonus = false;
    public Color[][] colors;
    public MapDraw(int height, int width, int knightRow, int knightCol, ArrayList<ArrayList<Tile>> map, ArrayList<ArrayList<Integer>> objectives) {
        this.height = height;
        this.width = width;
        this.knightRow = knightRow;
        this.knightCol = knightCol;
        this.map = map;
        this.objectives = objectives;
        hasObjective = new boolean[height][width];
        hasRedDot = new boolean[height][width];
        colors = new Color[height][width];
        for (ArrayList<Integer> objective : objectives) {
            int r = objective.get(0); int c = objective.get(1);
            hasObjective[r][c] = true;
        }
        for(int i = 0; i < height; i++){
            for(int j = 0; j < width; j++){
                colors[i][j] = Color.WHITE;
            }
        }
    }
    public void drawMap(){
        // (i,j) in my coordinates is (j, height - 1 - i) in Canvas
        for(int i = 0; i < height; i++){
            for(int j = 0; j < width; j++){
                if(map.get(i).get(j).getType() == 0){
                    StdDraw.picture((double)(j + 0.5), (double)(height - 1 - i + 0.5), "./misc/grassTile.jpeg", 1, 1);
                }
                if(map.get(i).get(j).getType() == 1){
                    StdDraw.picture((double)(j + 0.5), (double)(height - 1 - i + 0.5), "./misc/sandTile.png", 1, 1);
                }
                if(map.get(i).get(j).getType() == 2){
                    StdDraw.picture((double)(j + 0.5), (double)(height - 1 - i + 0.5), "./misc/impassableTile.jpeg", 1, 1);
                }
                if(hasRedDot[i][j]){
                    StdDraw.setPenColor(Color.RED);
                    StdDraw.filledCircle((double)(j + 0.5), (double)(height - 1 - i + 0.5), 0.15);
                }
                if(colors[i][j] != Color.WHITE){
                    StdDraw.setPenColor(colors[i][j]);
                    StdDraw.filledCircle((double)(j + 0.5), (double)(height - 1 - i + 0.5), 0.15);
                }
                if(hasObjective[i][j]){
                    StdDraw.picture((double)(j + 0.5), (double)(height - 1 - i + 0.5), "./misc/coin.png", 0.60, 0.60);
                }
            }
        }
        StdDraw.picture(knightCol + 0.5, height - 1 - knightRow + 0.5, "./misc/knight.png", 0.75, 0.75);
    }
    public void update(){
        if(isBonus){
            return;
        }
        else{
            for(int i = 0; i < height; i++){
                for(int j = 0; j < width; j++){
                    hasRedDot[i][j] = false;
                }
            }
            hasRedDot[knightRow][knightCol] = true;
        }
    }
}
