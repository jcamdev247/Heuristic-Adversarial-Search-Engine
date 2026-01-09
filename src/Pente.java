
// -----------------------------------------------------------------------
//  pente.java originally pente_java.rww (written by Dr. Roger Webster)	
//  This code was modified by Chris Scott and Max Jacobs May 6, 1996.  
//  re-Updated by Dr. Roger Webster April 2000
//  re-Updated by Dr. Roger Webster August 2024
//  re-Updated by Dr. Roger Webster January 2025
//             GiveToStudents Code
//--------------------------------------------------------------------------

import java.awt.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.List;
import java.util.concurrent.*;


public class Pente extends JFrame implements ActionListener, WindowListener {

    // MATRIX STATES
    final int empty = 0;
    final int blue = 1;
    final int redTan = -1;
    final int erased = 22;
    final int aiPossibleMove = 9;


    Color khaki = new Color(179, 179, 126);
    protected Image[] images;
    boolean gameOver = false;
    boolean you_go_first;
    public AllAIMoves allAIMoves;
    boolean aIOpponent = false;
    boolean debug = true;

    Stack<int[][]> undoStack = new Stack<>();
    Stack<int[]> undoCapture = new Stack<>();
    // Directions

    private final int[] upVertically = {-1, 0};
    private final int[] downVertically = {1, 0};
    private final int[] rightHorizontally = {0, 1};
    private final int[] leftHorizontally = {0, -1};
    private final int[] upLeft = {-1, -1};
    private final int[] downLeft = {1, -1};
    private final int[] upRight = {-1, 1};
    private final int[] downRight = {1, 1};
    // add all offSets directions to an array of direction arrays.
    int[][] directions = {upVertically, rightHorizontally, upLeft, upRight, downVertically, leftHorizontally, downLeft, downRight};

    // Player or Computer Turn.
    public int turn = blue;
    public int turnCount = 0;
    // Global variable for neighbors of player stone choice
    // count of captures
    public int paircount_blue;
    public int paircount_red_tan;

    // The board. 19 x 19 matrix

    List<Point> removePoints;
    int[][] stone = new int[19][19];
    TextArea outputArea; // text area
    final int fieldSize = 35; // text area width in chars
    pentePanel mypentepanel;
    Button quitbutton;
    Button resetbutton;
    Button debugButton;
    Button aiMoveButton;
    Button undoButton;
    Button aIOpponentButton;
    Button toggleTurnButton;
    Panel ButtonPanel = new Panel();
    Font newFont = new Font("Serif, Segoe UI:", Font.BOLD, 15);
    // ----------------------------------------------------
    // COP3538 Data Structures for IT FSW AI OOP PENTE GAME
    // ----------------------------------------------------
    // Constructor


    public Pente() {
        super("Dr. Webster's COP3538 FSW AI OOP J A V A   P E N T E  V 1.0");

        this.you_go_first = true;

        // IMAGE STUFF - RWW
        images = new Image[10];
        createImage("1.gif", 0);
        createImage("2.gif", 1);
        createImage("4.gif", 2);
        createImage("5.gif", 3);
        createImage("6.png", 4);
        createImage("7.gif", 7);
        createImage("bluelarge.png", 5);
        createImage("redtanlarge.png", 6);
        createImage("yesbugsmall.png", 8);
        createImage("debugOffSword.png", 9);

        gameOver = false;
        paircount_blue = 0;
        paircount_red_tan = 0;

        for (int row = 0; row < 19; row++) {
            for (int col = 0; col < 19; col++) {
                stone[row][col] = empty;
            }
        }

        //testSetup();
        if (allAIMoves == null) {
            this.allAIMoves = new AllAIMoves(paircount_blue, stone, paircount_red_tan, turnCount, turn);
        }

        layoutStuff();
        mypentepanel.setVisible(true);
    }

    private void testSetup() {
        int[][] testPoints = {{4, 0}, {4, 1}, {6, 0}, {6, 1}, {7, 0}, {7, 1}, {5, 1}, {8, 0}, {0, 18}, {0, 17}, {1, 18}, {0, 16}, {2, 18}, {1, 17}, {1, 16}, {2, 17}, {3, 18}, {3, 17}, {1, 15}, {8, 9}, {0, 0}, {0, 1}, {0, 2}, {0, 3}};
        int[] testSetUp = {1, -1, 1, -1, 1, -1, 1, -1, 1, -1, 1, -1, 1, -1, 1, -1, 1, -1, 1, -1, -1, -1, -1, -1};
        int[][] testPointsCap5 = {{0, 1}, {0, 2}, {0, 3}, {0, 4}};
        int[] testPointsCap5Stone = {1, 1, 1, 1};
        int[] testPointsCap5Turns = {1, 1, 0, 1};

        int[][] testPointsCapture2 = {{0, 0}, {1, 0}, {2, 0}};
        int[] testPointsCapture2Turns = {-1, 1, 1};

        int[][] testCounterCapture = {{0, 1}, {1, 1}, {1, 2}, {1, 3}, {1, 4}, {2, 1}};
        int[] testCounterMoves = {-1, 1, 1, 1, 1, 1};


        for (int i = 0; i < testCounterCapture.length; i++) {
            stone[testCounterCapture[i][0]][testCounterCapture[i][1]] = testCounterMoves[i];
        }

    }

    public void layoutStuff() {
        int x, y = 1;
        int width = 800;
        int height = 800;

        JLayeredPane layeredPane = new JLayeredPane();
        this.setLayeredPane(layeredPane);
        layeredPane.setLayout(null);
        BackImage bckGround = new BackImage("bckImg.png");
        bckGround.setBounds(0, -25, width + 400, height + 400);
        layeredPane.add(bckGround, JLayeredPane.DEFAULT_LAYER);

        outputArea = new TextArea(5, fieldSize);
        outputArea.setEditable(false);
        outputArea.setBounds(85, 700, width + 55, 200);
        outputArea.setFont(newFont);

        quitbutton = new Button("Quit");
        quitbutton.addActionListener(this);
        quitbutton.setFont(newFont);

        resetbutton = new Button("Reset");
        resetbutton.addActionListener(this);
        resetbutton.setFont(newFont);

        debugButton = new Button(debug ? "Debug ON" : "Debug OFF");
        debugButton.addActionListener(this);
        debugButton.setFont(newFont);
        debugButton.setBackground(debug ? Color.RED : null);
        debugButton.setForeground(debug ? Color.YELLOW : Color.BLACK);

        toggleTurnButton = new Button("Toggle Turn");
        toggleTurnButton.addActionListener(this);
        toggleTurnButton.setFont(newFont);

        aiMoveButton = new Button("Make AI Move");
        aiMoveButton.addActionListener(this);
        aiMoveButton.setFont(newFont);

        undoButton = new Button("Undo Move");
        undoButton.addActionListener(this);
        undoButton.setFont(newFont);

        aIOpponentButton = new Button(aIOpponent ? "Opponent ON" : "Opponent Off");
        aIOpponentButton.setBackground(aIOpponent ? Color.RED : null);
        aIOpponentButton.setForeground(aIOpponent ? Color.YELLOW : Color.BLACK);
        aIOpponentButton.addActionListener(this);
        aIOpponentButton.setFont(newFont);

        ButtonPanel.add(quitbutton);
        ButtonPanel.add(resetbutton);
        ButtonPanel.add(undoButton);
        ButtonPanel.add(debugButton);
        ButtonPanel.add(aIOpponentButton);
        ButtonPanel.add(toggleTurnButton);
        ButtonPanel.add(aiMoveButton);

        ButtonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        ButtonPanel.setBounds(88, 890, width + 50, 35);
        mypentepanel = new pentePanel();
        mypentepanel.setBounds(85, 125, width + 55, height);

        layeredPane.add(outputArea, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(ButtonPanel, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(mypentepanel, JLayeredPane.PALETTE_LAYER);


        this.setVisible(true);
        this.setSize(width + 230, height + 200);
        this.addWindowListener(this);

        outputArea.append("Welcome to COP3538 FSW AI OOP Pente version 1.0 \n ------------------------------\n");
        outputArea.append("You are BLUE, your opponent the Computer is RED-TAN.\n");

        if (you_go_first) {
            turn = blue;
            outputArea.append("You move first. He who casts the first stone...!\n");
        } else {
            turn = redTan;
            outputArea.append("The Computer has the first move.\n");
        }
    }

    public void Reset() {
        gameOver = false;
        paircount_blue = 0;
        paircount_red_tan = 0;
        turn = blue;
        turnCount = 0;
        for (int row = 0; row < 19; row++)
            for (int col = 0; col < 19; col++) {
                stone[row][col] = empty;
            }
        this.allAIMoves = new AllAIMoves(paircount_blue, stone, paircount_red_tan, turnCount, turn);
        //testSetup();

        outputArea.setText("Welcome to FSW Pente version 1.0 \n ------------------------------ \n ");
        outputArea.append("You are BLUE, your opponent the Computer is RED-TAN.\n");
        outputArea.append("You move first. He who casts the first stone...!\n");
    }

    // method to create image, then add image file to Images array.
    public void createImage(String filename, int index) {
        try {
            File myPic = new File(filename);
            if (!myPic.exists()) {
                JOptionPane.showMessageDialog(null, filename + " File Not Found");
                return;
            }
            images[index] = ImageIO.read(myPic);
        } catch (IOException ex) {
            String msg = "The error is\n" + ex.toString();
            JOptionPane.showMessageDialog(null, msg);
        }
    }

    // method to get from the mouse click the object, then either reset or close the
    // window.


    public void actionPerformed(ActionEvent event) {
        Component source = (Component) event.getSource();

        if (source == quitbutton) {
            this.dispose();
            System.exit(0);
        }

        if (source == resetbutton) {
            Reset();
        }
        if (source == aiMoveButton) {
            aiMove();
        }
        if (source == toggleTurnButton) {
            turn = -turn;
        }
        if (source == undoButton) {
            undoMove();
        }
        if (source == aIOpponentButton) {
            aIOpponent = !aIOpponent;
            aIOpponentButton.setBackground(aIOpponent ? Color.RED : null);
            aIOpponentButton.setForeground(aIOpponent ? Color.YELLOW : Color.BLACK);
            aIOpponentButton.setLabel(aIOpponent ? "Opponent ON" : "Opponent Off");

            if (turn == redTan) {
                aiMove();
            }
        }

        if (source == debugButton) {
            debug = !debug;
            debugTotalAIMoves();
            debugButton.setLabel(debug ? "Debug ON" : "Debug OFF");
            debugButton.setBackground(debug ? Color.RED : null);
            debugButton.setForeground(debug ? Color.YELLOW : Color.BLACK);
        }
    }

    public void windowActivated(WindowEvent e) {

    }

    public void windowClosed(WindowEvent e) {
    }

    public void windowClosing(WindowEvent e) {
        this.dispose();
        System.exit(0);
    }

    public void windowDeactivated(WindowEvent e) {
    }

    public void windowDeiconified(WindowEvent e) {
    }

    public void windowIconified(WindowEvent e) {
    }

    public void windowOpened(WindowEvent e) {
        mypentepanel.repaint();
    }

    public void debugTotalAIMoves() {
        //put this in paint routine
        if (gameOver) {
            return;
        }

        if (debug) {
            if (allAIMoves != null && allAIMoves.turnCount != turnCount) {
                allAIMoves = new AllAIMoves(paircount_blue, stone, paircount_red_tan, turnCount, turn);
            }
        }
    }

    public void undoMove() {

        if (undoStack.isEmpty()) {
            return;
        }

        if (gameOver) {
            gameOver = !gameOver;
        }

        int[][] undoneStone = undoStack.pop();
        int[] undoneCapture = undoCapture.pop();
        paircount_red_tan = undoneCapture[0];
        paircount_blue = undoneCapture[1];
        turn = -turn;
        turnCount--;

        for (int row = 0; row < 19; row++) {
            for (int col = 0; col < 19; col++) {
                stone[row][col] = undoneStone[row][col];
            }
        }
    }

    public void aiMove() {

        if (gameOver || turn == blue) {
            return;
        }

        if (allAIMoves.turnCount != turnCount || allAIMoves.aiMoves.isEmpty()) {
            allAIMoves = new AllAIMoves(paircount_blue, stone, paircount_red_tan, turnCount, turn);
        }

        //Need to set up sorting method to account for penalties.
        AIMove aiMove = allAIMoves.aiMoves.removeFirst();
        Point placementPoint = aiMove.getPlacementPoint();

        int column = placementPoint.y;
        int row = placementPoint.x;
        mypentepanel.repaint();


        if (checkSlot(row, column)) {

            StringBuilder sb = new StringBuilder();
            sb.append("Computer move is: ").append(row).append(", ").append(column).append("| Score of Move: ").append(aiMove.score).append("| Type: ").append(aiMove.type.toUpperCase()).append(aiMove.type.equals("line") ? "| Empty Edges: " + aiMove.emptyEdges : "").append("\n");
            outputArea.append(sb.toString());
            turn = -turn;
        } else {
            outputArea.append("WE HAVE A PROBLEM AT AIMOVE()");
        }
    }

    // ----------------------------------------------------
    // checkSlot
    // ----------------------------------------------------
    // Bool to check if x,y coordinate is open. Checks for AI move. Adds turn to x,y
    // coordinate.
    public boolean checkSlot(int row, int column) {


        if (BoundCheck(row, column) && stone[row][column] == empty || stone[row][column] == aiPossibleMove) {
            int[][] oldStones = new int[19][19];

            for (int i = 0; i < stone.length; i++) {
                oldStones[i] = Arrays.copyOf(stone[i], stone[i].length);
            }
            int[] captureState = {paircount_red_tan, paircount_blue};
            undoStack.push(oldStones);
            undoCapture.push(captureState);
            stone[row][column] = turn;
            turnCount++;
            StoneCount(row, column);
            captureCheck(row, column);
            return true;
        }
        outputArea.append("You have made an illegal move.\n");
        outputArea.append("Please choose another move.\n");
        return false;
    }

    public Boolean check_opponent_move(int row, int col) {

        turn = redTan;
        outputArea.append("check_opponent_move the Computer: oppponent move it is ROW: : " + row + " COL " + col + "\n");

        if (!checkSlot(row, col)) {
            outputArea.append("Bad Computer move:  " + row + ", " + col + "\n");
            return false;// rww
        } else {
            outputArea.append("RED TANS's move row: " + row + " col:  " + col);
        }
        outputArea.append(checkPairCount());
        return true;
    }

    public void StoneCount(int row, int column) {
        outerLoop:
        for (int[] direction : directions) {
            List<Point> currentLine = new ArrayList<>();

            innerLoop:
            for (int dirCount = 0; dirCount < 5; dirCount++) { // Check 4 in each direction
                int newRow = row + direction[0] * dirCount;
                int newCol = column + direction[1] * dirCount;

                if (!BoundCheck(newRow, newCol)) {
                    break;
                } else if (stone[newRow][newCol] == -stone[row][column]) {
                    break;
                } else if (stone[newRow][newCol] == empty) {
                    break;
                } else if (stone[newRow][newCol] == stone[row][column]) {
                    currentLine.add(new Point(newRow, newCol));
                }

                if (currentLine.size() > 4) {
                    GameOver(currentLine);
                    return;
                }
            }
        }
    }

    public void captureCheck(int row, int column) {
        for (int[] direction : directions) {
            for (int dirCount = -3; dirCount <= 3; dirCount++) {
                int newRow = row + direction[0] * dirCount;
                int newCol = column + direction[1] * dirCount;

                if (BoundCheck(newRow, newCol) && stone[newRow][newCol] == turn) {
                   List<Point> captureLine = new ArrayList<>();
                    for (int offset = 1; offset <= 2; offset++) {
                        int nextRow = row + direction[0] * offset;
                        int nextCol = column + direction[1] * offset;

                        if (!BoundCheck(nextRow, nextCol)) {
                            continue;
                        }

                        if (stone[nextRow][nextCol] == (turn * -1)) {
                            captureLine.add(new Point(nextRow, nextCol));
                        }

                        if (captureLine.size() == 2) {
                            int thirdRow = row + direction[0] * 3;
                            int thirdCol = column + direction[1] * 3;
                            if (BoundCheck(thirdRow, thirdCol) && stone[thirdRow][thirdCol] == turn) {
                                removeStones(captureLine);
                            }
                        }
                    }
                }
            }
        }
    }

    public void removeStones(List<Point> captureLine) {
        for (Point point : captureLine) {
            int newRow = point.x;
            int newCol = point.y;
            stone[newRow][newCol] = empty;
        }
        removePoints = captureLine;
        changeCaptureCount(turn);
        if (paircount_red_tan >= 5 || paircount_blue >= 5) {
            GameOver(captureLine);
        }
    }


    private void GameOver(List<Point> currentLine) {

        if (currentLine.size() > 4) {
            String msg;
            msg = turn == 1 ? "Player BLUE wins!\nBLUE had 5-in-a-row" : "RED-TAN wins!\nRED-TAN had 5-in-a-row.";
            JOptionPane.showMessageDialog(null, msg);
            outputArea.append(String.valueOf(msg));
            gameOver = !gameOver;
        } else {
            checkPairCount();
        }
    }

    public boolean BoundCheck(int row, int column) {
        return (row < stone.length && row > -1 && column < stone.length && column > -1);
    }

    public void changeCaptureCount(int color) {
        if (color == blue) {
            paircount_blue++;
        } else {
            paircount_red_tan++;
        }
    }

    public String checkPairCount() {
        if (paircount_blue > 4 || paircount_red_tan > 4) {
            String outputmsg = paircount_blue > 4 ? "Y O U  W I N!\nYou captured 5 pairs!\n" : "Y O U   L O S E!\nYour opponent the Computer had 5 captured pairs!\n";
            gameOver = true;
            JOptionPane.showMessageDialog(null, outputmsg);
            outputArea.append(outputmsg);
            return outputmsg;
        }

        return "";
    }


    // --------------------------------------------------------
// class pentepanel
// --------------------------------------------------------
    class pentePanel extends JPanel implements MouseListener {
        int WIDTH = 570;

        pentePanel() {
            super();
            this.addMouseListener(this);
            this.repaint();
        }

        public void mouseEntered(MouseEvent e) {

        }

        public void mouseExited(MouseEvent e) {

        }

        public void mouseClicked(MouseEvent e) {

        }

        public void mouseReleased(MouseEvent e) {
            if (e.getButton() == MouseEvent.BUTTON3) {
                turn = -turn;
            }
        }

        public void mousePressed(MouseEvent e) {
            if (e.getButton() == MouseEvent.BUTTON3) {
                return;
            }

            if (gameOver) {
                return;
            }


            int x;
            int y;
            x = e.getX();
            y = e.getY();
            // insert check for pairs in all directions, check for gameOver
            int column = (int) (x / (WIDTH / 19));
            int row = (int) (y / (WIDTH / 19));


            if (row > 18 || column > 18) {
                return;
            }

            if (column == 0 && !allAIMoves.aiMoves.isEmpty()) {
                aiMove();
                return;
            } else if (column == 0) {
                return;
            }

            if (turn == blue) {
                // added second boolean to see if out of bounds exception can be removed. &&
                // (row < 20 || column < 20)??
                if (checkSlot(row, column)) {
                    mypentepanel.repaint();
                    outputArea.append("Your move is:  " + row + ", " + column + "\n");
                    turn = redTan;
                }
            } else {
                outputArea.append("Computer move is: " + row + ", " + column + " value " + stone[row][column] + "\n");
                if (check_opponent_move(row, column)) {
                    turn = blue;
                }
            }

            if (aIOpponent && turn == redTan) {
                aiMove();
            }
        }

        // ----------------------------------------------------
        // GRAPHICS METHODS
        // ----------------------------------------------------
        // changed lined from paintComponents to paintComponent
        public void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.setFont(newFont);
            drawBoard(g);

            int numAIMoves = debug ? allAIMoves.aiMoves.size() : 0;
            String num = " " + Integer.toString(numAIMoves);
            String howMany = "Number of AI moves: " + num;
            g.drawString(howMany, 595, 65);

            for (int row = 0; row < 19; row++) {
                for (int col = 0; col < 19; col++) {
                    if (stone[row][col] != 0) {
                        if (stone[row][col] == erased) {
                            stone[row][col] = empty;
                        }
                        drawStone(row, col, g);
                    }
                }
            }


            if (debug && !gameOver) {
                if (allAIMoves.turnCount != turnCount) {
                    allAIMoves = new AllAIMoves(paircount_blue, stone, paircount_red_tan, turnCount, turn);
                }

                // Show all priorities in the board
                for (int row = 0; row < 19; row++) {
                    for (int col = 0; col < 19; col++) {
                        if (stone[row][col] != 0) {
                            if (stone[row][col] == erased) {
                                stone[row][col] = empty;
                            }
                            drawStone(row, col, g);
                        }
                    }
                }

                for (int traverseAImoves = 0; traverseAImoves < allAIMoves.aiMoves.size(); traverseAImoves++) {
                    drawAIMove(g, allAIMoves.aiMoves.get(traverseAImoves), traverseAImoves);
                }

                if(removePoints != null){
                    for (Point point : removePoints){
                        g.setColor(Color.RED);
                        g.drawRect(point.y * WIDTH / 19 + 2, point.x * WIDTH / 19 + 2, 27, 27);
                        g.fillRect(point.y * WIDTH / 19 + 2, point.x * WIDTH / 19 + 2, 27, 27);
                    }
                    removePoints.clear();
                }

            } else if (!gameOver) {
                for (int row = 0; row < 19; row++) {
                    for (int column = 0; column < 19; column++) {
                        if (stone[row][column] == empty) {
                            g.setColor(khaki);
                            g.drawRect(column * WIDTH / 19 + 2, row * WIDTH / 19 + 2, 27, 27);
                            g.fillRect(column * WIDTH / 19 + 2, row * WIDTH / 19 + 2, 27, 27);
                            g.drawString("    ", column * WIDTH / 19 + 9, row * WIDTH / 19 + 20);
                        }
                    }
                }
            }

            for (int row = 0; row < stone.length; row++) {
                g.drawImage(images[debug ? 8 : 9], 0 * WIDTH / 19 + 1, row * WIDTH / 19 + 1, this);
            }
            drawCountStone(g);
        }

        public void drawAIMove(Graphics g, AIMove aiMove, int aiMoveRank) {
            Point placementPoint = aiMove.placementPoint;
            int placementRow = placementPoint.x;
            int placementColumn = placementPoint.y;
            int newWidth = aiMove.score < 9 ? WIDTH / 19 + 1 : WIDTH / 19;

            if (aiMove.score == 15 && aiMove.whichPlayerStone == redTan) {
                g.drawImage(images[4], placementColumn * WIDTH / 19 + 1, placementRow * WIDTH / 19 + 1, this);
            } else if (aiMove.score == 99 && aiMove.whichPlayerStone == blue) {
                g.drawImage(images[7], placementColumn * WIDTH / 19 + 1, placementRow * WIDTH / 19 + 1, this);
            } else if (aiMoveRank == 0) {
                g.setColor(Color.RED);
                String pri = " " + Integer.toString(aiMove.score);
                g.drawString(pri, placementColumn * newWidth, placementRow * WIDTH / 19 + 20);
            } else { //if ((allAIMoves.aiMoves.getFirst().score > 3 && aiMove.score > 2) ||  (aiMove.lineSizeList.size() > 2) || allAIMoves.aiMoves.getFirst().score < 3)
                g.setColor(Color.black);
                String pri = " " + Integer.toString(aiMove.score);
                g.drawString(pri, placementColumn * newWidth, placementRow * WIDTH / 19 + 20);
            }
        }

        // ----------------------------------------------------
        // Draw the Pente board
        // ----------------------------------------------------
        public void drawBoard(Graphics g) {

            setBackground(khaki);
            g.setColor(Color.black);
            g.drawLine(0, 0, 0, WIDTH);
            g.drawLine(WIDTH, 0, WIDTH, WIDTH);
            g.drawLine(0, 0, WIDTH, 0);
            g.drawLine(0, WIDTH, WIDTH, WIDTH);

            g.setColor(Color.white);
            g.drawLine(0, 1, 0, WIDTH + 1);
            g.drawLine(WIDTH, 1, WIDTH, WIDTH + 1);
            g.drawLine(0, 1, WIDTH, 1);
            g.drawLine(0, WIDTH + 1, WIDTH, WIDTH + 1);
            for (int i = 1; i < 19; i++) {
                g.drawLine(WIDTH * i / 19 + 1, 0, WIDTH * i / 19 + 1, WIDTH);
                g.drawLine(0, WIDTH * i / 19 + 1, WIDTH, WIDTH * i / 19 + 1);
            }
            g.setColor(Color.black);
            for (int i = 1; i < 19; i++) {
                g.drawLine(WIDTH * i / 19, 0, WIDTH * i / 19, WIDTH);
                g.drawLine(0, WIDTH * i / 19, WIDTH, WIDTH * i / 19);
            }

            if (debug) {
                g.drawString("Debug is ON ", 595, 85);
            } else {
                g.drawString("Debug is OFF GAME ON!!", 595, 85);
            }
            //This is probably a bad idea.
            mypentepanel.repaint();
        }

        // ----------------------------------------------------
        // Paint stones on the board.
        // ----------------------------------------------------

        public void drawStone(int row, int column, Graphics g) {

            if (stone[row][column] == erased || stone[row][column] == empty) {
                // do not draw any stone

            } else {// rww put the stone image there
                if (stone[row][column] == blue) {
                    g.drawImage(images[0], column * WIDTH / 19 + 1, row * WIDTH / 19 + 1, this);
                }
                if (stone[row][column] == redTan) {
                    g.drawImage(images[1], column * WIDTH / 19 + 1, row * WIDTH / 19 + 1, this);
                }
            }
        }

        // ----------------------------------------------------
        // Display for the number of stones.
        // ----------------------------------------------------
        void drawCountStone(Graphics g) {
            g.setColor(Color.white);
            g.fill3DRect(WIDTH + 15, 160, 60, 20, false);
            g.fill3DRect(WIDTH + 15, 410, 60, 20, false); // 30

            g.drawImage(images[0], WIDTH + 5, 130, this);
            g.drawImage(images[1], WIDTH + 5, 380, this);

            if (turn == blue) {
                g.drawImage(images[5], WIDTH + 60, 220, this);
            } else {
                g.drawImage(images[6], WIDTH + 60, 220, this);
            }

            g.setColor(Color.black);
            g.drawString("CAPTURE", WIDTH + 35, 397);
            g.drawString("CAPTURE", WIDTH + 35, 147);
            // ---------------------------------------------------
            if (paircount_blue == 1) {
                g.drawLine(WIDTH + 27, 165, WIDTH + 25, 175);
            }
            if (paircount_blue == 2) {
                g.drawLine(WIDTH + 27, 165, WIDTH + 25, 175);
                g.drawLine(WIDTH + 37, 165, WIDTH + 35, 175);
            }
            if (paircount_blue == 3) {
                g.drawLine(WIDTH + 27, 165, WIDTH + 25, 175);
                g.drawLine(WIDTH + 37, 165, WIDTH + 35, 175);
                g.drawLine(WIDTH + 47, 165, WIDTH + 45, 175);
            }
            if (paircount_blue == 4) {
                g.drawLine(WIDTH + 27, 165, WIDTH + 25, 175);
                g.drawLine(WIDTH + 37, 165, WIDTH + 35, 175);
                g.drawLine(WIDTH + 47, 165, WIDTH + 45, 175);
                g.drawLine(WIDTH + 57, 165, WIDTH + 55, 175);
            }
            if (paircount_blue > 4) {
                g.drawLine(WIDTH + 27, 165, WIDTH + 25, 175);
                g.drawLine(WIDTH + 37, 165, WIDTH + 35, 175);
                g.drawLine(WIDTH + 47, 165, WIDTH + 45, 175);
                g.drawLine(WIDTH + 57, 165, WIDTH + 55, 175);
                g.drawLine(WIDTH + 21, 166, WIDTH + 64, 174);
            }
            // Draw Computer Score
            if (paircount_red_tan == 1) {
                g.drawLine(WIDTH + 27, 415, WIDTH + 25, 425);
            }
            if (paircount_red_tan == 2) {
                g.drawLine(WIDTH + 27, 415, WIDTH + 25, 425);
                g.drawLine(WIDTH + 37, 415, WIDTH + 35, 425);
            }
            if (paircount_red_tan == 3) {
                g.drawLine(WIDTH + 27, 415, WIDTH + 25, 425);
                g.drawLine(WIDTH + 37, 415, WIDTH + 35, 425);
                g.drawLine(WIDTH + 47, 415, WIDTH + 45, 425);
            }
            if (paircount_red_tan == 4) {
                g.drawLine(WIDTH + 27, 415, WIDTH + 25, 425);
                g.drawLine(WIDTH + 37, 415, WIDTH + 35, 425);
                g.drawLine(WIDTH + 47, 415, WIDTH + 45, 425);
                g.drawLine(WIDTH + 57, 415, WIDTH + 55, 425);
            }
            if (paircount_red_tan > 4) {
                g.drawLine(WIDTH + 27, 415, WIDTH + 25, 425);
                g.drawLine(WIDTH + 37, 415, WIDTH + 35, 425);
                g.drawLine(WIDTH + 47, 415, WIDTH + 45, 425);
                g.drawLine(WIDTH + 57, 415, WIDTH + 55, 425);
                g.drawLine(WIDTH + 21, 416, WIDTH + 64, 424);
            }
        }

    } // end class pentepanel

    public class BackImage extends JComponent {
        private Image image;
        private String fileName;

        public BackImage(String s) {
            this.fileName = s;
            loadImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(image, 0, 0, this);
        }

        public void loadImage() {
            try {
                File myPic = new File(fileName);
                if (!myPic.exists()) {
                    JOptionPane.showMessageDialog(null, fileName + " File Not Found");
                    image = null;
                    return;
                }
                image = ImageIO.read(myPic);
            } catch (IOException ex) {
                String msg = "The error is\n" + ex.toString();
                JOptionPane.showMessageDialog(null, msg);
                image = null;
            }
        }
    }
}
// end of class pente
//----------------------------------------------------
