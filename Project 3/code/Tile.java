import java.util.*;
public class Tile {
    private int row, column;
    private int type;
    private ArrayList<Tile> adjacentTiles;
    public Tile(int row, int column, int type) {
        this.row = row;
        this.column = column;
        this.type = type;
        this.adjacentTiles = new ArrayList<>();
    }
    public void addNeighbor(Tile tile) {
        adjacentTiles.add(tile);
    }
    public ArrayList<Tile> getNeighbors() {
        return adjacentTiles;
    }
    public int getRow() {
        return row;
    }
    public int getColumn() {
        return column;
    }
    public int getType() {
        return type;
    }
}
