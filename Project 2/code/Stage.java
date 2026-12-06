import java.awt.*;

public class Stage {
    private int StageNumber;
    private double gravity, velocityX, velocityY;
    private int rightCode, leftCode, upCode;
    private String clue,help;
    private Color color;
    public Stage(double gravity, double velocityX, double velocityY, int StageNumber, int rightCode, int leftCode, int upCode, String clue, String help) {
        this.gravity = gravity;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.StageNumber = StageNumber;
        this.rightCode = rightCode;
        this.leftCode = leftCode;
        this.upCode = upCode;
        this.clue = clue;
        this.help = help;
    }
    public int getStageNumber() {
        return StageNumber;
    }
    public double getGravity() {
        return gravity;
    }
    public double getVelocityX() {
        return velocityX;
    }
    public double getVelocityY() {
        return velocityY;
    }
    public int[] getKeyCodes(){
        return new int[]{rightCode, leftCode, upCode};
    }
    public String getClue() {
        return clue;
    }
    public String getHelp() {
        return help;
    }
    public void setColor(Color color){
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
}
