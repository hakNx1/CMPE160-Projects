import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Game {
    private int stageIndex;
    private ArrayList<Stage> stages = new ArrayList<Stage>();
    private int deathNumber;
    private double gameTime, resetTime;
    private boolean helpPressed;
    private boolean isResetting = false;
    private long resetBannerTime = 0; // helper variable to wait 2 seconds after reset is pressed
    private long stageBannerTime = 0; // helper variable to wait 2 seconds after a stage is over
    private boolean isGameOver = false;


    public Game(ArrayList<Stage> stages){
        this.stages = stages;
        this.resetTime = System.currentTimeMillis();
    }
    public void resetBanner(){ // draws the reset banner
        StdDraw.setPenColor(new Color(22, 74, 5));
        StdDraw.filledRectangle(400, 340, 400, 75);
        StdDraw.setPenColor(StdDraw.WHITE);
        Font defaultFont = StdDraw.getFont();
        Font font = new Font("Arial", Font.BOLD, 36); // Adjust size as needed
        StdDraw.setFont(font);
        StdDraw.text(400, 320, "RESETTING THE GAME...");
        StdDraw.setFont(defaultFont);
    }
    public void stageBanner(){ // draws the new stage banner
        StdDraw.setPenColor(new Color(22, 74, 5));
        StdDraw.filledRectangle(400, 340, 400, 75);
        StdDraw.setPenColor(StdDraw.WHITE);
        Font defaultFont = StdDraw.getFont();
        Font font = new Font("Arial", Font.BOLD, 36);
        StdDraw.setFont(font);
        StdDraw.text(400, 360, "You passed the stage");
        StdDraw.text(400,310, "But is the level over?!");
        StdDraw.setFont(defaultFont);
    }
    public void endGameBanner(){ // draws the end game banner
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.filledRectangle(400, 300, 400, 300);
        StdDraw.setPenColor(StdDraw.GREEN);
        StdDraw.filledRectangle(400, 340, 400, 75);
        StdDraw.setPenColor(StdDraw.WHITE);
        Font defaultFont = StdDraw.getFont();
        Font font = new Font("Arial", Font.BOLD, 30);
        StdDraw.setFont(font);
        StdDraw.text(400, 360, "CONGRATULATIONS YOU FINISHED THE LEVEL");
        StdDraw.text(400, 310, "PRESS A TO PLAY AGAIN");
        StdDraw.setFont(defaultFont);
        StdDraw.text(400, 285, "You finished with " + deathNumber + " deaths in " + (int)(gameTime / 60) + ":" + (int)(gameTime % 60) + ":" + (int)((gameTime * 100) % 100));
    }
    public void drawBottom(Map map){ // draws the bottom part
        StdDraw.setPenColor(new Color(56, 93, 172)); // Color of the area
        StdDraw.filledRectangle(400, 60, 400, 60); // Drawing bottom part
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.text(250,85,"Help");
        StdDraw.rectangle(250,85,40,15); // Help button
        StdDraw.text(550,85,"Restart");
        StdDraw.rectangle(550,85,40,15); // Restart button
        StdDraw.text(400,20,"RESET THE GAME");
        StdDraw.rectangle(400,20,80,15); // Reset button
        StdDraw.text(700, 75, "Deaths: " + deathNumber);
        StdDraw.text(700, 50, "Stage: " + (stageIndex + 1));
        // variables for time
        int minutes = (int) (gameTime / 60);
        int seconds = (int) (gameTime % 60);
        int milliseconds = (int) ((gameTime * 100) % 100);
        StdDraw.text(100, 35, String.format("%02d:%02d:%02d", minutes, seconds, milliseconds));
        StdDraw.text(100,75, "Level: 1");
        if(helpPressed){
            StdDraw.text(400, 85, "Help:");
            StdDraw.text(400, 55, map.getStage().getHelp());
        }
        else{
            StdDraw.text(400, 85, "Clue:");
            StdDraw.text(400, 55, map.getStage().getClue());
        }
    }
    public void play(Map map){
        if(isGameOver){ // if game is over only show the end game banner until A is pressed
            endGameBanner();
            return;
        }
        if(System.currentTimeMillis() < stageBannerTime){ // if stage is over show the stage banner for 2 seconds
            drawBottom(map);
            stageBanner();
            return;
        }
        if(System.currentTimeMillis() < resetBannerTime){ // if game is reset show the reset banner for 2 seconds
            drawBottom(map);
            resetBanner();
            return;
        }
        if(isResetting){
            resetTime = System.currentTimeMillis();
            isResetting = false;
            map.getPlayer().respawn(new int[]{130, 465});
            return;
        }
        gameTime = (System.currentTimeMillis() - resetTime) / 1000.0 - 2 * (stageIndex); // update game time
        drawBottom(map); // draw the bottom part
        if(map.spikeCheck()){
            if(stageIndex != 4){
                // collision with spike occurred
                deathNumber++;
                map.restartStage(false);
            }
            else{
                map.movePlayerUp(); // stage 4 is different
            }
        }
        if(stageIndex == 2) map.movePlayerUp(); // for stage 3
        map.movePlayer();
        map.checkCollision();
        map.doorCollision();
        if(map.changeStage()){ // stage is over
            stageIndex++;
            helpPressed = false;
            if(stageIndex == 5){
                // game is over, show the end game screen
                isGameOver = true;
                return;
            }
            stageBannerTime = System.currentTimeMillis() + 2000;
            map.getPlayer().respawn(new int[]{-100, -100}); // make player invisible after finishing the stage (for 2 seconds)
        }
    }
    public void handleInput(Map map){
        if(isGameOver){
            if(StdDraw.isKeyPressed(KeyEvent.VK_A)){
                // reset everything
                deathNumber = 0;
                resetTime = System.currentTimeMillis();
                stageBannerTime = 0;
                resetBannerTime = 0;
                stageIndex = 0;
                helpPressed = false;
                isGameOver = false;
                map.restartStage(true);
            }
            return;
        }
        if (StdDraw.isMousePressed() && !isResetting) { // handle mouse inputs while game is not resetting
            double x = StdDraw.mouseX();
            double y = StdDraw.mouseY();
            // if reset is pressed, reset_time = system_time and game_time = system_time - reset_time always.
            //StdDraw.rectangle(400,20,80,15); // Reset button
            //StdDraw.rectangle(550,85,40,15); // Restart button
            //StdDraw.rectangle(250,85,40,15); // Help button
            if(Math.abs(x - 400) < 80 && Math.abs(y - 20) < 15){ // reset is pressed
                resetBannerTime = System.currentTimeMillis() + 2000; // add 2 seconds
                resetTime = System.currentTimeMillis();
                isResetting = true;
                deathNumber = 0;
                stageIndex = 0;
                helpPressed = false;
                map.restartStage(true); // do not respawn player immediately
            }
            else if(Math.abs(x - 550) < 40 && Math.abs(y - 85) < 15){ // restart is pressed
                deathNumber++;
                map.restartStage(false); // reset map variables and respawn the player
            }
            else if(Math.abs(x - 250) < 40 && Math.abs(y - 85) < 15){ // help is pressed
                helpPressed = true;
            }
            StdDraw.pause(100);
        } // mouse inputs
        if(!isResetting){ // handle controls while the game is not resetting (for 2 seconds)
            if(StdDraw.isKeyPressed(map.getStage().getKeyCodes()[0])){ // move right
                map.movePlayerRight();
                if(map.getStage().getKeyCodes()[0] == KeyEvent.VK_RIGHT){
                    map.getPlayer().setDirection(1);
                }
                if(map.getStage().getKeyCodes()[0] == KeyEvent.VK_LEFT){
                    map.getPlayer().setDirection(-1);
                }
            }
            if(StdDraw.isKeyPressed(map.getStage().getKeyCodes()[1])){ // move left
                map.movePlayerLeft();
                if(map.getStage().getKeyCodes()[1] == KeyEvent.VK_RIGHT){
                    map.getPlayer().setDirection(1);
                }
                if(map.getStage().getKeyCodes()[1] == KeyEvent.VK_LEFT){
                    map.getPlayer().setDirection(-1);
                }
            }
            if(StdDraw.isKeyPressed(map.getStage().getKeyCodes()[2])){ // move up
                map.movePlayerUp();
            }
        } // keyboard inputs
    }
    public int getStageIndex(){
        return stageIndex;
    }
    public Stage getCurrentStage(){
        return stages.get(stageIndex);
    }
    public int getDeathNumber(){
        return deathNumber;
    }
    public void setDeathNumber(int deathNumber){
        this.deathNumber = deathNumber;
    }
    public double getGameTime(){
        return gameTime;
    }
    public double getResetTime(){
        return resetTime;
    }
}
