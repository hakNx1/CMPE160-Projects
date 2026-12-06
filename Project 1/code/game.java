import java.awt.*;
import java.awt.event.KeyEvent;

public class game {
    private static double dist(double x1, double y1, double x2, double y2){
        // distance between two points
        return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
    }
    private static double[] reflect(double[] ballPos, double vx, double vy, double cornerX, double cornerY){
        // reflection for corner collisions
        double cX = cornerX - ballPos[0];
        double cY = cornerY - ballPos[1];
        double dotProduct = cX * vx + cY * vy; double length = cX * cX + cY * cY;
        return new double[]{vx - 2 * (dotProduct / length) * cX, vy - 2 * (dotProduct / length) * cY};
    }
    private static int isCorner(double[][] brickCoordinates, int i, double cornerX, double cornerY, double brickHalfwidth, double brickHalfheight, boolean[] isAlive){
        // is (cornerX, cornerY) also a corner of another brick j with j different from i
        double eps = 0.0001;
        for(int j = 0; j < brickCoordinates.length; j++){
            if(j != i && isAlive[j]){
                for(int a = 0; a < 2; a++){
                    for(int b = 0; b < 2; b++){
                        double cx = brickCoordinates[j][0] + (2*a - 1) * brickHalfwidth;
                        double cy = brickCoordinates[j][1] + (2*b - 1) * brickHalfheight;
                        if(Math.abs(cx - cornerX) < eps && Math.abs(cy - cornerY) < eps){
                            return j;
                        }
                    }
                }
            }
        }
        return -1;
    }
    private static double[] updateVSide(double[] center, double halfWidth, double halfHeight, double[] ballPos, double ballRadius, double vx, double vy){
        double updated = 0;
        // Upper side collision
        if (ballPos[1] - ballRadius <= center[1] + halfHeight &&
                ballPos[1] + ballRadius >= center[1] + halfHeight &&
                Math.abs(ballPos[0] - center[0]) < halfWidth) {

            ballPos[1] = center[1] + halfHeight + ballRadius;
            vy *= -1;
            updated = 1;
        }

        // Lower side collision
        else if (ballPos[1] + ballRadius >= center[1] - halfHeight &&
                ballPos[1] - ballRadius <= center[1] - halfHeight &&
                Math.abs(ballPos[0] - center[0]) < halfWidth) {

            ballPos[1] = center[1] - halfHeight - ballRadius;
            vy *= -1;
            updated = 1;
        }

        // Left side collision
        else if (ballPos[0] + ballRadius >= center[0] - halfWidth &&
                ballPos[0] - ballRadius <= center[0] - halfWidth &&
                Math.abs(ballPos[1] - center[1]) < halfHeight) {

            ballPos[0] = center[0] - halfWidth - ballRadius;
            vx *= -1;
            updated = 1;
        }

        // Right side collision
        else if (ballPos[0] - ballRadius <= center[0] + halfWidth &&
                ballPos[0] + ballRadius >= center[0] + halfWidth &&
                Math.abs(ballPos[1] - center[1]) < halfHeight) {

            ballPos[0] = center[0] + halfWidth + ballRadius;
            vx *= -1;
            updated = 1;
        }
        return new double[]{vx, vy, updated};
    }
    private static double[] updateVCorner(double[] center, double halfWidth, double halfHeight, double[] ballPos, double ballRadius, double vx, double vy){
        double updated = 0;
        for(int i = 0; i < 2; i++){
            for(int j = 0; j < 2; j++){
                //corner pos_x = center pos_x + (2i-1) * halfWidth
                //corner pos_y = center pos_y + (2j-1) * halfHeight
                double cornerX = center[0] + (2 * i - 1) * halfWidth;
                double cornerY = center[1] + (2 * j - 1) * halfHeight;
                if (dist(ballPos[0], ballPos[1], cornerX, cornerY) <= ballRadius) {
                    // Reflect the velocity
                    double[] reflectedV = reflect(center, vx, vy, cornerX, cornerY);
                    vx = reflectedV[0];
                    vy = reflectedV[1];
                    updated = 1;
                }
            }
        }
        return new double[]{vx, vy, updated};
    }
    private static void drawHeart(double centerX, double centerY, double radius){
        StdDraw.setPenColor(StdDraw.RED);
        StdDraw.filledCircle(centerX + radius / 2, centerY + radius / 2, radius / Math.sqrt(2));
        StdDraw.filledCircle(centerX - radius / 2, centerY + radius / 2, radius / Math.sqrt(2));
        double[] x = {centerX - radius, centerX, centerX + radius};
        double[] y = {centerY, centerY - radius, centerY};
        StdDraw.filledPolygon(x,y);
    }
    private static boolean isValidLocation(double x, double y, double radius, double[][] apples, double[][] gems, double[][] brickCoordinates, boolean [] isAlive, double[] ballPos, double ballRadius, double brickHalfwidth, double brickHalfheight, double xScale, double yScale){
        // function that checks if our new location for generating apples & gems is valid
        int n = apples.length; double R = radius * Math.sqrt(5) / 2;
        if(x < 30 + R || y < 30 + R || y > yScale - 30 - R || x > xScale - 30 - R) return false;
        double criticalDistance = R + Math.max(brickHalfwidth, brickHalfheight) * Math.sqrt(2);
        // check if it can collide with bricks
        for(int i = 0; i < brickCoordinates.length; i++){
            if(isAlive[i]){
                if(dist(x,y,brickCoordinates[i][0],brickCoordinates[i][1]) <= criticalDistance){
                    return false;
                }
            }
        }
        // check if it can collide with apples & gems on the board
        for(int i = 0; i < n; i++){
            if(apples[i][0] != 0 || apples[i][1] != 0){
                // apple exists here
                if(dist(x,y,apples[i][0],apples[i][1]) <= R + 5) return false;
            }
            if(gems[i][0] != 0 || gems[i][1] != 0){
                // gem exists here
                if(dist(x,y,gems[i][0],gems[i][1]) <= R + 5) return false;
            }
        }
        // check if it collides with our ball
        if(dist(x,y,ballPos[0],ballPos[1]) <= R + ballRadius + 5) return false;
        return true;
    }
    private static void drawGem(double x, double y, double radius){
        StdDraw.setPenColor(StdDraw.BLUE);
        double[] x1 = {x, x - radius, x - radius / 2, x + radius / 2, x + radius};
        double[] y1 = {y - radius, y + radius / 2, y + radius, y + radius, y + radius / 2};
        StdDraw.filledPolygon(x1,y1);
    }
    private static void drawApple(double x, double y, double radius){
        StdDraw.setPenColor(StdDraw.MAGENTA);
        StdDraw.filledCircle(x,y,radius);
        StdDraw.setPenColor(StdDraw.GREEN);
        double[] x1 = {x, x + 2 * radius / 8, x + 2 * radius / 3, x + 2 * 5 * radius / 24};
        double[] y1 = {y + radius, y + 13 * radius / 9, y + 5 * radius / 3, y + 11 * radius / 9};
        StdDraw.filledPolygon(x1,y1);
    }
    private static double[] closestPointOnSegment(double[] A, double[] B, double[] P){
        // closest point on segment AB closest to point P
        double[] sVector = {B[0] - A[0], B[1] - A[1]};
        double[] pVector = {P[0] - A[0], P[1] - A[1]};
        double dotProduct = sVector[0] * pVector[0] + sVector[1] * pVector[1];
        double length = sVector[0] * sVector[0] + sVector[1] * sVector[1];
        double t = Math.max(0, Math.min(1, dotProduct / length));
        return new double[]{A[0] + t * sVector[0], A[1] + t * sVector[1]};
    }
    private static boolean collideGem(double[] ballPos, double ballRadius, double x, double y, double radius){
        // does our ball collide with gem with radius centered at (x,y)
        double[] x1 = {x, x - radius, x - radius / 2, x + radius / 2, x + radius};
        double[] y1 = {y - radius, y + radius / 2, y + radius, y + radius, y + radius / 2};
        for(int i = 0; i < 5; i++){
            double[] u = {x1[i], y1[i]}; double[] v = {x1[(i + 1) % 5], y1[(i + 1) % 5]};
            double[] closestPoint = closestPointOnSegment(u,v,ballPos);
            if(dist(ballPos[0],ballPos[1],closestPoint[0],closestPoint[1]) <= ballRadius) return true;
        }
        return false;
    }
    private static boolean isVictory(boolean[] isAlive){
        for (boolean b : isAlive) {
            if (b) return false;
        }
        return true;
    }
    public static void main(String[] args){
        // Canvas properties, scale and set the canvas with the given parameters
        double x_Scale = 800.0, y_Scale = 400.0;
        StdDraw.setCanvasSize(800, 400);
        StdDraw.setXscale(0.0, x_Scale);
        StdDraw.setYscale(0.0, y_Scale);
        StdDraw.enableDoubleBuffering();
        StdDraw.clear();
        StdDraw.show();
        Color[] colors = { new Color(255, 0, 0), new Color(220, 20, 60),
                new Color(178, 34, 34), new Color(139, 0, 0),
                new Color(255, 69, 0), new Color(165, 42, 42)
        };
        double[] paddlePos = {400, 5};
        double paddleHalfwidth = 60; double paddleHalfheight = 5; double paddleSpeed = 20;
        Color paddleColor = new Color(128, 128, 128);
        double ballRadius = 8; double[] initialBallPos = {400,2 * paddleHalfheight + ballRadius}; //Initial position of the ball in the format {x, y}
        double[] ballPos = {400,2 * paddleHalfheight + ballRadius}; double vx = 0, vy = 0; //x and y velocities of the ball during the animation
        Color ballColor = new Color(15, 82, 186);
        double brickHalfwidth = 50; double brickHalfheight = 10;
        int keyboardPauseDuration = 100; double vLimit = 30;
        double directionSize = 40; double initialAngle = 0; double dTheta = 1.0; double chosenVelocity = 0;
        boolean started = false; boolean paused = false; boolean lost = false; boolean won = false;
        int appleGemLimit = 2; int applesCount = 0; int gemsCount = 0; int score = 0; int hp = 3;
        double[][] apples = new double[appleGemLimit][2] ; double[][] gems = new double[appleGemLimit][2];
        double dt = 0.05; // Time step
// 2D array to store center coordinates of bricks in the format {x, y}
        double[][] brickCoordinates = new double[][]{
                {250, 320},{350, 320},{450, 320},{550, 320},
                {150,300},{250, 300},{350, 300},{450, 300},{550, 300},{650, 300},
                {50, 280},{150, 280},{250, 280},{350, 280},{450, 280},{550, 280},{650, 280},{750, 280},
                {50, 260},{150, 260},{250, 260},{350, 260},{450, 260},{550, 260},{650, 260},{750, 260},
                {50, 240},{150, 240},{250, 240},{350, 240},{450, 240},{550, 240},{650, 240},{750, 240},
                {150, 220},{250, 220},{350, 220},{450, 220},{550, 220},{650, 220},
                {250, 200},{350, 200},{450, 200},{550, 200}};
        boolean[] isAlive = new boolean[brickCoordinates.length];
        for(int i = 0; i < brickCoordinates.length; i++){
            isAlive[i] = true;
        }
// Brick colors
        Color [] brickColors = new Color[] {
                colors[0], colors[1], colors[2], colors[3],
                colors[2], colors[4], colors[3], colors[0], colors[4], colors[5],
                colors[5], colors[0], colors[1], colors[5], colors[2], colors[3], colors[0], colors[4],
                colors[1], colors[3], colors[2], colors[4], colors[0], colors[5], colors[2], colors[1],
                colors[4], colors[0], colors[5], colors[1], colors[2], colors[3], colors[0], colors[5],
                colors[1], colors[4], colors[0], colors[5], colors[1], colors[2],
                colors[3], colors[2], colors[3], colors[0]};
        while(true) {
            if(!lost && !won){
                StdDraw.setPenColor(StdDraw.WHITE);
                // change the ball pos
                StdDraw.filledCircle(ballPos[0], ballPos[1], ballRadius + 0.5);
                // change the paddle pos
                StdDraw.filledRectangle(paddlePos[0], paddlePos[1], paddleHalfwidth + 0.5, paddleHalfheight + 0.5);
                if(!started){ // user haven't pressed SPACE yet, so game hasn't started
                    StdDraw.setPenColor(Color.WHITE);
                    // change the angle
                    StdDraw.filledRectangle(90, 350, 85, 35);
                    // change the initial direction
                    StdDraw.filledRectangle(400, 2 * paddleHalfheight + (directionSize + ballRadius) / 2, paddleHalfwidth + 3, (directionSize + ballRadius) / 2 + 3);
                    StdDraw.setPenColor(ballColor);
                    StdDraw.filledCircle(initialBallPos[0],initialBallPos[1],ballRadius);
                    StdDraw.setPenColor(Color.RED);
                    StdDraw.setPenRadius(0.008);
                    StdDraw.line(initialBallPos[0], initialBallPos[1], initialBallPos[0] + directionSize * Math.cos(initialAngle * Math.PI / 180), initialBallPos[1] + directionSize * Math.sin(initialAngle * Math.PI / 180));
                    StdDraw.setPenRadius(0.005);
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 24) );
                    StdDraw.textLeft(10, 370, "Angle : "+initialAngle);
                    StdDraw.textLeft(10, 340, "Velocity : "+ chosenVelocity);
                    if(StdDraw.isKeyPressed(KeyEvent.VK_UP)){
                        StdDraw.pause(30);
                        chosenVelocity += 0.5;
                        if(chosenVelocity > vLimit) chosenVelocity = vLimit;
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_DOWN)){
                        StdDraw.pause(30);
                        chosenVelocity -= 0.5;
                        if(chosenVelocity < 0) chosenVelocity = 0;
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_LEFT)){
                        StdDraw.pause(30);
                        initialAngle += dTheta;
                        if(initialAngle > 180) initialAngle = 180;
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)){
                        StdDraw.pause(30);
                        initialAngle -= dTheta;
                        if(initialAngle < 0) initialAngle = 0;
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                        // erase angle and direction
                        StdDraw.pause(keyboardPauseDuration);
                        started = true; StdDraw.clear(StdDraw.WHITE);
                        double radian_angle = initialAngle * Math.PI / 180.0;
                        // initialize the velocities
                        vx = chosenVelocity * Math.cos(radian_angle);
                        vy = chosenVelocity * Math.sin(radian_angle);
                    }
                }
                else if(started && !paused){ // game isn't paused
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.filledRectangle(500, 380, 150, 20);
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 24) );
                    StdDraw.textLeft(675, 380, "Score : " + score);
                    StdDraw.textLeft(300, 380, "HP : ");
                    for(int i = 0; i < hp; i++){
                        drawHeart(360 + 25 * i, 380, 10);
                    }

                    // update ball position
                    ballPos[0] += vx * dt; ballPos[1] += vy * dt;
                    // check if we got any gem or apple
                    for(int i = 0; i < appleGemLimit; i++){
                        if (apples[i][0] != 0 || apples[i][1] != 0) {
                            if(dist(apples[i][0],apples[i][1],ballPos[0],ballPos[1]) < ballRadius + 10){
                                StdDraw.setPenColor(StdDraw.WHITE);
                                StdDraw.filledCircle(apples[i][0],apples[i][1],20);
                                hp++; hp = Math.min(hp, 5); apples[i][0] = 0; apples[i][1] = 0; applesCount--;
                            }
                        }
                        if(gems[i][0] != 0 || gems[i][1] != 0) {
                            if(collideGem(ballPos, ballRadius, gems[i][0], gems[i][1], 10)){
                                StdDraw.setPenColor(StdDraw.WHITE);
                                StdDraw.filledCircle(gems[i][0],gems[i][1],20);
                                score += 100; gems[i][0] = 0; gems[i][1] = 0; gemsCount--;
                                StdDraw.setPenColor(StdDraw.WHITE);
                                // change the score
                                StdDraw.filledRectangle(750, 380, 40, 15);
                            }
                        }
                    }
                    //Now check for collisions
                    //There are 3 cases: Paddle, Screen Edge, Brick
                    //Screen Edge:
                    if(ballPos[0] + ballRadius > x_Scale || ballPos[0] < ballRadius){
                        vx = -vx;
                    }
                    if(ballPos[1] + ballRadius > y_Scale){
                        vy = -vy;
                    }
                    if(ballPos[1] <= ballRadius){
                        hp--;
                        if(hp == 0) lost = true;
                        else vy = -vy;
                    }
                    //Paddle:
                    // first check if corner collision
                    double[] velocities = updateVCorner(paddlePos, paddleHalfwidth, paddleHalfheight, ballPos, ballRadius, vx, vy);
                    vx = velocities[0];
                    vy = velocities[1];
                    // then check if side collision
                    double[] velocities_1 = updateVSide(paddlePos, paddleHalfwidth, paddleHalfheight, ballPos, ballRadius, vx, vy);
                    vx = velocities_1[0];
                    vy = velocities_1[1];
                    //Bricks:
                    // we first check if collision happens at the corner and if its common corner we reflect the velocity only once
                    boolean ok = false; // if corner collision happened or not
                    for(int i = 0; i < brickCoordinates.length; i++){
                        if(isAlive[i]){ // our brick has to be alive
                            for(int j = 0; j < 2; j++){
                                for(int k = 0; k < 2; k++){
                                    double cornerX = brickCoordinates[i][0] + (2*j - 1) * brickHalfwidth;
                                    double cornerY = brickCoordinates[i][1] + (2*k - 1) * brickHalfheight;
                                    if (dist(ballPos[0], ballPos[1], cornerX, cornerY) <= ballRadius) {
                                        int l = isCorner(brickCoordinates, i, cornerX, cornerY, brickHalfwidth, brickHalfheight, isAlive);
                                        ok = true;
                                        score += 10; isAlive[i] = false;
                                        if(l != -1){ // another brick with same corner exists, then reflect as it were side.
                                            score += 10; isAlive[l] = false;
                                            if(ballPos[1] < brickCoordinates[i][1] - brickHalfheight){
                                                vy = -vy;
                                            }
                                            else if(ballPos[1] > brickCoordinates[i][1] + brickHalfheight){
                                                vy = -vy;
                                            }
                                            else if(ballPos[0] < brickCoordinates[i][0] - brickHalfwidth){
                                                vx = -vx;
                                            }
                                            else if(ballPos[0] > brickCoordinates[i][0] + brickHalfwidth){
                                                vx = -vx;
                                            }
                                        }
                                        else{ // no other brick with this corner exists, so reflect as a corner.
                                            double[] velocities_3 = updateVCorner(brickCoordinates[i], brickHalfwidth, brickHalfheight, ballPos, ballRadius, vx, vy);
                                            vx = velocities_3[0];
                                            vy = velocities_3[1];
                                        }
                                        if(isVictory(isAlive)) won = true;
                                        StdDraw.setPenColor(StdDraw.WHITE);
                                        // change the score
                                        StdDraw.filledRectangle(750, 380, 40, 15);
                                    }
                                }
                            }
                        }
                    }
                    if(!ok){ // if no corner collision happened, check side collisions.
                        for(int i = 0; i < brickCoordinates.length; i++){
                            if(isAlive[i]){
                                if(updateVSide(brickCoordinates[i], brickHalfwidth, brickHalfheight, ballPos, ballRadius, vx, vy)[2] != 0){
                                    // side collision with ith brick happened
                                    score += 10;
                                    StdDraw.setPenColor(StdDraw.WHITE);
                                    // change the score
                                    StdDraw.filledRectangle(750, 380, 40, 15);
                                    isAlive[i] = false;
                                    if(isVictory(isAlive)) won = true;
                                    double[] velocities_2 = updateVSide(brickCoordinates[i], brickHalfwidth, brickHalfheight, ballPos, ballRadius, vx, vy);
                                    vx = velocities_2[0];
                                    vy = velocities_2[1];
                                }
                            }
                        }
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_LEFT)){
                        //StdDraw.pause(keyboardPauseDuration);
                        paddlePos[0] -= paddleSpeed * dt;
                        if(paddlePos[0] < paddleHalfwidth){
                            paddlePos[0] = paddleHalfwidth;
                        }
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)){
                        //StdDraw.pause(keyboardPauseDuration);
                        paddlePos[0] += paddleSpeed * dt;
                        if(paddlePos[0] > x_Scale - paddleHalfwidth){
                            paddlePos[0] = x_Scale - paddleHalfwidth;
                        }
                    }
                    if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                        while(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                            // do nothing
                        }
                        paused = true;
                        StdDraw.setPenColor(StdDraw.BLACK);
                        StdDraw.setFont( new Font("Serif", Font.PLAIN, 24) );
                        StdDraw.textLeft(10, 370, "PAUSED");
                    }
                }
                else if(paused){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                        while(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                            // do nothing
                        }
                        paused = false;
                        StdDraw.setPenColor(StdDraw.WHITE);
                        StdDraw.filledRectangle(50, 370, 60, 15);
                    }
                }
            }
            else{
                if(won){
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.filledRectangle(500, 380, 200, 20);
                    StdDraw.filledRectangle(750, 380, 100, 30);
                    for(int i = 0; i < appleGemLimit; i++){
                        if(apples[i][0] != 0 || apples[i][1] != 0){
                            StdDraw.filledCircle(apples[i][0], apples[i][1], 20);
                        }
                        if(gems[i][0] != 0 || gems[i][1] != 0){
                            StdDraw.filledCircle(gems[i][0], gems[i][1], 20);
                        }
                    }
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 40) );
                    StdDraw.textLeft(300, 150, "VICTORY!");
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 30) );
                    StdDraw.textLeft(330, 100, "Score: " + score);
                }
                else{
                    StdDraw.setPenColor(StdDraw.WHITE);
                    StdDraw.filledRectangle(500, 380, 200, 20);
                    StdDraw.filledRectangle(750, 380, 100, 30);
                    for(int i = 0; i < appleGemLimit; i++){
                        if(apples[i][0] != 0 || apples[i][1] != 0){
                            StdDraw.filledCircle(apples[i][0], apples[i][1], 20);
                        }
                        if(gems[i][0] != 0 || gems[i][1] != 0){
                            StdDraw.filledCircle(gems[i][0], gems[i][1], 20);
                        }
                    }
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 40) );
                    StdDraw.textLeft(275, 150, "GAME OVER!");
                    StdDraw.setFont( new Font("Serif", Font.PLAIN, 30) );
                    StdDraw.textLeft(340, 100, "Score: " + score);
                }
            }

            // refill apples and gems
            if(applesCount + hp < 5){
                while(true){
                    double xa = Math.random(); double ya = Math.random(); // random numbers from (0,1)
                    xa *= x_Scale; ya *= y_Scale; // scale them to our board
                    if(isValidLocation(xa,ya,10, apples, gems, brickCoordinates, isAlive, ballPos, ballRadius, brickHalfwidth, brickHalfheight, x_Scale, y_Scale)){
                        applesCount++;
                        // set our new apple
                        for(int i = 0; i < appleGemLimit; i++){
                            if(apples[i][0] == 0 && apples[i][1] == 0){
                                apples[i][0] = xa; apples[i][1] = ya; break;
                            }
                        }
                    }
                    if(applesCount == appleGemLimit || applesCount + hp == 5) break;
                }
            }
            if(gemsCount < appleGemLimit){
                while(true){
                    double xa = Math.random(); double ya = Math.random();
                    xa *= x_Scale; ya *= y_Scale;
                    if(isValidLocation(xa,ya,10, apples, gems, brickCoordinates, isAlive, ballPos, ballRadius, brickHalfwidth, brickHalfheight, x_Scale, y_Scale)){
                        gemsCount++;
                        // set our new gem
                        for(int i = 0; i < appleGemLimit; i++){
                            if(gems[i][0] == 0 && gems[i][1] == 0){
                                gems[i][0] = xa; gems[i][1] = ya; break;
                            }
                        }
                    }
                    if(gemsCount == appleGemLimit) break;
                }
            }
            for (int i = 0; i < brickCoordinates.length; i++) {
                if(isAlive[i]){
                    StdDraw.setPenColor(brickColors[i]);
                    StdDraw.filledRectangle(brickCoordinates[i][0], brickCoordinates[i][1], brickHalfwidth, brickHalfheight);
                }
                else{
                    StdDraw.setPenColor(Color.WHITE);
                    StdDraw.filledRectangle(brickCoordinates[i][0], brickCoordinates[i][1], brickHalfwidth, brickHalfheight);
                }
            }
            // redraw the paddle
            StdDraw.setPenColor(paddleColor);
            StdDraw.filledRectangle(paddlePos[0], paddlePos[1], paddleHalfwidth, paddleHalfheight);
            // redraw the ball
            StdDraw.setPenColor(ballColor);
            StdDraw.filledCircle(ballPos[0], ballPos[1], ballRadius);
            // redraw apples and gems only if game isn't over
            if(!won && !lost) {
                for (int i = 0; i < appleGemLimit; i++) {
                    if(apples[i][0] != 0 || apples[i][1] != 0) drawApple(apples[i][0], apples[i][1], 10);
                    if(gems[i][0] != 0 || gems[i][1] != 0) drawGem(gems[i][0], gems[i][1], 10);
                }
            }
            StdDraw.show();
        }
    }
}
