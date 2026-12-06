public class Player {
    private double x,y;
    private double width, height;
    private double velocityY;
    private int direction = 1;

    public Player(double x, double y, double width, double height, int direction) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.direction = direction;
    }
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }
    public double getVelocityY() {
        return velocityY;
    }
    public void setX(double x) {
        this.x = x;
    }
    public void setY(double y) {
        this.y = y;
    }
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public void respawn(int[] spawnPoint){
        this.x = spawnPoint[0];
        this.y = spawnPoint[1];
        this.direction = 1; // make player face right when starting
    }
    public double getWidth() {
        return width;
    }
    public double getHeight() {
        return height;
    }
    public void setDirection(int direction) {
        this.direction = direction;
    }
    public void draw(){
        //StdDraw.setPenColor(StdDraw.BLACK);
        //StdDraw.filledRectangle(x,y,width/2.0,height/2.0);
        if(this.direction == 1){
            StdDraw.picture(x,y,"misc/ElephantRight.png", this.width, this.height);
        }
        else{
            StdDraw.picture(x,y,"misc/ElephantLeft.png", this.width, this.height);
        }
    }
}
