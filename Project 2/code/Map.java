import java.awt.*;
import java.util.Random;

public class Map {
    // keyCodes are KeyEvent.VK_RIGHT, KeyEvent.VK_A etc.
// Obstacles List (formant is int[] = {xLeftDown , yLeftDown, xRightUp, yRightUp}
    public double dt = 0.25;
    private Stage stage;
    private Player player;
    private final int[][] obstacles = {
            new int[]{0, 120, 120, 270}, new int[]{0, 270, 168, 330},
            new int[]{0, 330, 30, 480}, new int[]{0, 480, 180, 600},
            new int[]{180, 570, 680, 600}, new int[]{270, 540, 300, 570},
            new int[]{590, 540, 620, 570}, new int[]{680, 510, 800, 600},
            new int[]{710, 450, 800, 510}, new int[]{740, 420, 800, 450},
            new int[]{770, 300, 800, 420}, new int[]{680, 240, 800, 300},
            new int[]{680, 300, 710, 330}, new int[]{770, 180, 800, 240},
            new int[]{0, 120, 800, 150}, new int[]{560, 150, 800, 180},
            new int[]{530, 180, 590, 210}, new int[]{530, 210, 560, 240},
            new int[]{320, 150, 440, 210}, new int[]{350, 210, 440, 270},
            new int[]{220, 270, 310, 300}, new int[]{360, 360, 480, 390},
            new int[]{530, 310, 590, 340}, new int[]{560, 400, 620, 430}};
    // Button Coordinates
    private int[] button = new int[]{400, 390, 470, 410};
    private int[] buttonFloor = new int[]{400, 390, 470, 400};
    // Start Pipe Coordinates for Drawing
    private int[][] startPipe = {new int[]{115, 450, 145, 480},
            new int[]{110, 430, 150, 450}};
    // center is (130, 465) with hh = 15, hw = 15
    // center is (130, 440) with hh = 10, hw = 20
    // Exit Pipe Coordinates for Drawing
    private int[][] exitPipe = {new int[]{720, 175, 740, 215},
            new int[]{740, 180, 770, 210}};
    // center is (730, 195) with hh = 20, hw = 10
    // center is (755, 195) with hh = 15, hw = 15
    // Coordinates of spike areas
    private int[][] spikes = {
            new int[]{30, 333, 50, 423}, new int[]{121, 150, 207, 170},
            new int[]{441, 150, 557, 170}, new int[]{591, 180, 621, 200},
            new int[]{750, 301, 769, 419}, new int[]{680, 490, 710, 510},
            new int[]{401, 550, 521, 570}};
    // Timer Area (Blue Area at the Bottom)
    private int[] timerArea = new int[]{0, 0, 800, 120};
    // Door Coordinates
    private int[] door = new int[]{685, 180, 700, 240};
    // center is (692.5, 210) with hh = 30, hw = 7.5
    public boolean isDoorOpen = false;
    public double buttonPressTime = 0;
    private int buttonPressNum = 0;
    private boolean isButtonAlive = true; // if the player is on the button or not (if it is then isButtonAlive = false)

    public Map(Stage stage, Player player){
        this.stage = stage;
        this.player = player;
        Random rand = new Random();
        Color randomColor = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
        this.stage.setColor(randomColor); // start the stage with a random color
        this.player.respawn(new int[]{130,450});
    }
    public boolean groundCheck(){ // checks if the player is on the ground
        double posX = player.getX(); double posY = player.getY();
        for(int[] obstacle : obstacles){
            double[] center = new double[]{(double)(obstacle[0] + obstacle[2])/2.0, (double)(obstacle[1] + obstacle[3])/2.0};
            double halfHeight = (double)(obstacle[3] - obstacle[1])/2;
            double halfWidth = (double)(obstacle[2] - obstacle[0])/2;
            if(Math.abs(posX - center[0]) < halfWidth && Math.abs(posY - center[1] - halfHeight - player.getHeight()/2.0) < 0.01){
                return true;
            }
        }
        return false;
    }
    public void movePlayerRight(){ // moves player to the right
        player.setX(player.getX() + dt * stage.getVelocityX());
        //player.setDirection(1);
    }
    public void movePlayerLeft(){ // moves player to the left
        player.setX(player.getX() - dt * stage.getVelocityX());
        //player.setDirection(-1);
    }
    public void movePlayerUp(){ // moves player up only when it is on the ground
        if(groundCheck()){
            player.setVelocityY(stage.getVelocityY());
        }
    }
    public void movePlayer(){ // applies gravity and vy effects
        player.setY(player.getY() + dt * player.getVelocityY());
        if(!groundCheck()){
            //System.out.println("here");
            player.setVelocityY(player.getVelocityY() + dt * stage.getGravity());
            //System.out.println(player.getVelocityY());
        }
        //player.setY(player.getY() + dt * player.getVelocityY());
    }
    public boolean isOnButton(){ // returns if player is on button
        double posX = player.getX(); double posY = player.getY();
        //button center is (435,400), 70 * 20 rectangle
        return (posX >= 400 - player.getWidth()/2.0 && posX < 470 + player.getWidth()/2.0 && posY >= 390 + player.getHeight()/2.0 && posY < 410 + player.getHeight()/2.0);
    }
    public void restartStage(boolean isReset){ // resets variables
        buttonPressTime = 0; isDoorOpen = false; buttonPressNum = 0;
        isButtonAlive = true;
        if(!isReset) getPlayer().respawn(new int[]{130, 465});
    }
    public boolean spikeCheck(){ // checks if player collides with one of the spikes
        for(int[] spike : spikes){
            double[] center = new double[]{(double)(spike[0] + spike[2])/2.0, (double)(spike[1] + spike[3])/2.0};
            double halfHeight = (double)(spike[3] - spike[1])/2;
            double halfWidth = (double)(spike[2] - spike[0])/2;
            // Upper side collision
            if (player.getY() - player.getHeight()/2.0 <= center[1] + halfHeight &&
                    player.getY() + player.getHeight()/2.0 >= center[1] + halfHeight &&
                    Math.abs(player.getX() - center[0]) < halfWidth) {
                return true;
            }

            // Lower side collision
            else if (player.getY() + player.getHeight()/2.0 >= center[1] - halfHeight &&
                    player.getY() - player.getHeight()/2.0 <= center[1] - halfHeight &&
                    Math.abs(player.getX() - center[0]) < halfWidth) {
                return true;
            }

            // Left side collision
            else if (player.getX() + player.getWidth()/2.0 >= center[0] - halfWidth &&
                    player.getX() - player.getWidth()/2.0 <= center[0] - halfWidth &&
                    Math.abs(player.getY() - center[1]) < halfHeight) {
                return true;
            }

            // Right side collision
            else if (player.getX() - player.getWidth()/2.0 <= center[0] + halfWidth &&
                    player.getX() + player.getWidth()/2.0 >= center[0] + halfWidth &&
                    Math.abs(player.getY() - center[1]) < halfHeight) {
                return true;
            }
        }
        return false;
    }
    public void doorCollision(){ // adjusts the position of the player if it collides with the door
        if(isDoorOpen){ // no collision is possible
            return;
        }
        // center is (692.5, 210) with hh = 30, hw = 7.5
        double[] center = new double[]{692.5, 210};
        double halfHeight = 30; double halfWidth = 7.5;
        // we only need to check left collision
        if(player.getX() + player.getWidth()/2.0 >= center[0] - halfWidth &&
                player.getX() - player.getWidth()/2.0 <= center[0] - halfWidth &&
                Math.abs(player.getY() - center[1]) < halfHeight) {
            player.setX(center[0] - halfWidth - player.getWidth()/2.0);
        }
    }
    public boolean changeStage(){ // checks if stage is over
        //private int[][] exitPipe = {new int[]{720, 175, 740, 215}, new int[]{740, 180, 770, 210}};
        return (player.getX() + player.getWidth()/2.0 >= 740 && player.getY() <= 240);
    }
    public void pressButton(){ // increases number of button presses
        buttonPressNum++;
    }
    public void checkCollision(double nextX, double nextY, int[] obstacle){
        double[] center = new double[]{(double)(obstacle[0] + obstacle[2])/2.0, (double)(obstacle[1] + obstacle[3])/2.0};
        double halfHeight = (double)(obstacle[3] - obstacle[1])/2.0;
        double halfWidth = (double)(obstacle[2] - obstacle[0])/2.0;
        // Upper side collision
        if (player.getY() - player.getHeight()/2.0 <= center[1] + halfHeight &&
                player.getY() + player.getHeight()/2.0 >= center[1] + halfHeight &&
                Math.abs(player.getX() - center[0]) < halfWidth) {

            player.setY(center[1] + halfHeight + player.getHeight()/2.0);
            player.setVelocityY(0);
        }

        // Lower side collision
        else if (player.getY() + player.getHeight()/2.0 >= center[1] - halfHeight &&
                player.getY() - player.getHeight()/2.0 <= center[1] - halfHeight &&
                Math.abs(player.getX() - center[0]) < halfWidth) {

            player.setY(center[1] - halfHeight - player.getHeight()/2.0 - 0.1);
            player.setVelocityY(0);
        }

        // Left side collision
        else if (player.getX() + player.getWidth()/2.0 >= center[0] - halfWidth &&
                player.getX() - player.getWidth()/2.0 <= center[0] - halfWidth &&
                Math.abs(player.getY() - center[1]) < halfHeight) {

            player.setX(center[0] - halfWidth - player.getWidth()/2.0);
        }

        // Right side collision
        else if (player.getX() - player.getWidth()/2.0 <= center[0] + halfWidth &&
                player.getX() + player.getWidth()/2.0 >= center[0] + halfWidth &&
                Math.abs(player.getY() - center[1]) < halfHeight) {

            player.setX(center[0] + halfWidth + player.getWidth()/2.0);
        }
    }
    public void checkCollision(){ // adjusts the position based on the type of collision
        for(int[] obstacle : obstacles){
            double[] center = new double[]{(double)(obstacle[0] + obstacle[2])/2.0, (double)(obstacle[1] + obstacle[3])/2.0};
            double halfHeight = (double)(obstacle[3] - obstacle[1])/2.0;
            double halfWidth = (double)(obstacle[2] - obstacle[0])/2.0;
            // Upper side collision
            if (player.getY() - player.getHeight()/2.0 <= center[1] + halfHeight &&
                    player.getY() + player.getHeight()/2.0 >= center[1] + halfHeight &&
                    Math.abs(player.getX() - center[0]) < halfWidth) {

                player.setY(center[1] + halfHeight + player.getHeight()/2.0);
                player.setVelocityY(0);
            }

            // Lower side collision
            else if (player.getY() + player.getHeight()/2.0 >= center[1] - halfHeight &&
                    player.getY() - player.getHeight()/2.0 <= center[1] - halfHeight &&
                    Math.abs(player.getX() - center[0]) < halfWidth) {

                player.setY(center[1] - halfHeight - player.getHeight()/2.0 - 0.1);
                player.setVelocityY(0);
            }

            // Left side collision
            else if (player.getX() + player.getWidth()/2.0 >= center[0] - halfWidth &&
                    player.getX() - player.getWidth()/2.0 <= center[0] - halfWidth &&
                    Math.abs(player.getY() - center[1]) < halfHeight) {

                player.setX(center[0] - halfWidth - player.getWidth()/2.0);
            }

            // Right side collision
            else if (player.getX() - player.getWidth()/2.0 <= center[0] + halfWidth &&
                    player.getX() + player.getWidth()/2.0 >= center[0] + halfWidth &&
                    Math.abs(player.getY() - center[1]) < halfHeight) {

                player.setX(center[0] + halfWidth + player.getWidth()/2.0);
            }
        }
    }
    public Stage getStage() {
        return stage;
    }
    public Player getPlayer() {
        return player;
    }
    public void draw(){
        // draw the map
        // first obstacles
        StdDraw.setPenColor(stage.getColor());
        for(int[] obstacle : obstacles){
            double centerX = (double)(obstacle[0] + obstacle[2])/2.0;
            double centerY = (double)(obstacle[1] + obstacle[3])/2.0;
            double halfHeight = (double)(obstacle[3] - obstacle[1])/2.0;
            double halfWidth = (double)(obstacle[2] - obstacle[0])/2.0;
            StdDraw.filledRectangle(centerX, centerY, halfWidth, halfHeight);
        }
        // then pipes
        StdDraw.setPenColor(StdDraw.YELLOW);
        StdDraw.filledRectangle(130, 465, 15, 15);
        StdDraw.filledRectangle(130, 440, 20, 10);
        StdDraw.filledRectangle(730, 205, 10, 20);
        StdDraw.filledRectangle(755, 205, 15, 15);
        // then spikes
        for(int i = 0; i < spikes.length; i++){
            double centerX = (double)(spikes[i][0] + spikes[i][2])/2.0;
            double centerY = (double)(spikes[i][1] + spikes[i][3])/2.0;
            if(i == 0){ //left spike
                StdDraw.picture(centerX + 15,centerY,"misc/SpikeLEFT.png", 50,150);
                //StdDraw.filledRectangle(centerX + 3,centerY + 2,13,50);
            }
            if(i == 1){ // down
                StdDraw.picture(centerX + 5,centerY + 15,"misc/SpikeDOWN.png", 150,50);
                //StdDraw.filledRectangle(centerX + 6,centerY + 3,50,13);
            }
            if(i == 2){
                StdDraw.picture(centerX,centerY + 18,"misc/SpikeDOWN.png", 175,55);
            }
            if(i == 3){
                StdDraw.picture(centerX,centerY + 20,"misc/SpikeDOWN.png", 50,60);
            }
            if(i == 5){
                StdDraw.picture(centerX,centerY - 20,"misc/SpikeUP.png", 45,60);
            }
            if(i == 6){ // up
                StdDraw.picture(centerX,centerY - 15,"misc/SpikeUP.png", 200,50);
                //StdDraw.filledRectangle(centerX,centerY - 50,15,15);
            }
            if(i == 4){ // right
                StdDraw.picture(centerX - 15,centerY,"misc/SpikeRIGHT.png", 50,150);
                //StdDraw.filledRectangle(centerX - 50,centerY,15,15);
            }
        }
        // buttons
        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.filledRectangle(435, 395, 35, 5);
        if(!isOnButton()){
            isButtonAlive = true;
            StdDraw.setPenColor(StdDraw.RED);
            StdDraw.filledRectangle(435, 405, 35, 5);
        }
        else{
            if(isButtonAlive) pressButton();
            isButtonAlive = false;
            if(stage.getStageNumber() == 3){
                if(buttonPressNum >= 5 && !isDoorOpen){
                    isDoorOpen = true;
                    buttonPressTime = System.currentTimeMillis();
                }
            }
            else{
                if(!isDoorOpen){
                    isDoorOpen = true;
                    buttonPressTime = System.currentTimeMillis();
                }
            }
        }
        // door
        StdDraw.setPenColor(StdDraw.TEAL);
        if(isDoorOpen){
            // we animate the door opening
            // height of the door is linearly decreasing so that it disappears in 1 second
            double t = System.currentTimeMillis() - buttonPressTime;
            StdDraw.filledRectangle(692.5, Math.max(180, 210 - 3*t/100.0), 7.5, Math.max(0,30 - 3*t/100.0));
        }
        else{
            StdDraw.filledRectangle(692.5, 210, 7.5, 30);
        }
        //private int[] door = new int[]{685, 180, 700, 240};
        // player
        player.draw();
    }
}
