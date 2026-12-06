import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.awt.Color;

public class main {
    public static void main(String[] args){
        StdDraw.enableDoubleBuffering(); // for better rendering

        int nullButton = -1;
        // Given Stages
        Stage s1 = new Stage(-0.45, 3.65,10,0,KeyEvent.VK_RIGHT,KeyEvent.VK_LEFT,KeyEvent.VK_UP,"Arrow keys are required","Arrow keys move player, press button and enter the second pipe"); // normal game
        Stage s2 = new Stage(-0.45, 3.65,10,1,KeyEvent.VK_LEFT,KeyEvent.VK_RIGHT,KeyEvent.VK_UP,"Not always straight forward","Right and left buttons reversed"); // Reversed Buttons
        Stage s3 = new Stage(-2, 3.65, 22,2,KeyEvent.VK_RIGHT,KeyEvent.VK_LEFT,nullButton,"A bit bouncy here","You jump constantly"); // bouncing
        Stage s4 = new Stage(-0.45, 3.65,10,3,KeyEvent.VK_RIGHT,KeyEvent.VK_LEFT,KeyEvent.VK_UP,"Never gonna give you up","Press button 5 times "); // press button 5 times
        Stage s5 = new Stage(-0.45, 3.65, 20, 4, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, nullButton, "Take risks", "Spikes are trampolines"); // spikes do not kill
        Stage empty_stage = new Stage(0,0,0,5,0,0,0,"",""); // empty stage

        ArrayList<Stage> stages = new ArrayList<Stage>();
        stages.add(s1); stages.add(s2); stages.add(s3); stages.add(s4); stages.add(s5);
        stages.add(empty_stage); // to get back to first stage after finishing the game

        Game game = new Game(stages); // our game object
        Player player = new Player(130,450, 20,20,1); // our player and its starting location

        // Draw the game area
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 800);
        StdDraw.setYscale(0, 600);
        StdDraw.setPenColor(new Color(56, 93, 172)); // Color of the area
        StdDraw.filledRectangle(400, 60, 400, 60); // Drawing bottom part

        Map m = new Map(stages.getFirst(), player); // our map object
        double wait = 0; // helper variable to wait between stage transitions (2 seconds)
        while(true){
            if(game.getStageIndex() != 5) m.draw(); // if we finished the game, don't draw
            game.play(m);
            game.handleInput(m);
            StdDraw.show();
            StdDraw.setPenColor(Color.white); // recolor the entire screen with white
            StdDraw.filledRectangle(400,300,400,300);
            if(m.getStage() != game.getCurrentStage()){ // we passed to the new stage
                if(game.getStageIndex() == 0){ // player pressed 'A' to play again, so start from stage 0
                    m = new Map(stages.getFirst(), player);
                    continue;
                }
                // we wait 2 seconds between stage transitions (except when player presses 'A' to play again)
                if(wait == 0) wait = System.currentTimeMillis();
                if(System.currentTimeMillis() - wait > 2000){
                    m = new Map(stages.get(game.getStageIndex()), player);
                    wait = 0;
                }
            }
        }
    }
}
