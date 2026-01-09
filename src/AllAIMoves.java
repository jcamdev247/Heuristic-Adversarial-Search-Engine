import java.awt.*;
import java.util.*;
import java.util.List;

//https://www.youtube.com/watch?v=wxfb2JxEOtI
public class AllAIMoves {
    final int EMPTY = 0;

    final int blue = 1;
    final int red = -1;
    int whichPlayerTurn;
    // Global variable for neighbors of player stone choice
    // count of captures
    final String capture = "capture";
    final String line = "line";
    final String counter = "counter";
    final String redLoss = "redLoss";
    public int pairCountblue;
    public int pairCountRedTan;
    public int turnCount;

    // The board. 19 x 19 matrix
    int[][] stone;
    // add all offSets directions to an array of direction arrays.
    Direction[] allDirections = Direction.values();
    public ArrayList<AIMove> aiMoves;


    public AllAIMoves(int paircount_blueIn, int[][] boardStoneIn, int paircount_red_tanIn, int turnCount, int playerTurnIn) {
        this.stone = boardStoneIn;
        this.pairCountblue = paircount_blueIn;
        this.pairCountRedTan = paircount_red_tanIn;
        this.turnCount = turnCount;
        this.whichPlayerTurn = playerTurnIn;
        this.aiMoves = new ArrayList<>();

        if (turnCount != 0){

            for (int row = 0; row < 19; row++) {
                for (int column = 0; column < 19; column++) {
                    if (validMoveCheck(row, column) && stone[row][column] != EMPTY) {
                        aiCaptureCheck(row, column);
                        preventCapture(row, column);
                        aiStoneCount(row, column);
                    }
                }
            }
            evaluateCounterCapture();
            aiMoves.sort(AIMove::compareTo);

        }
    }

    //Boluwaji Akinsefunmi. (2023, January 23). Labeled Loops in Java. MasterCraft’s Blog. https://mastercraft.hashnode.dev/the-power-of-labeled-loops-in-java
    public void aiStoneCount(int row, int column) {
        Point startingPoint = new Point(row, column);
        Point placementPoint = new Point(0, 19);

        directionLoop:
        for (Direction direction : allDirections) {
            List<Point> currentLine = new ArrayList<>();
            currentLine.add(new Point(startingPoint));
            int dirCount = 1;
            int emptyEdges = 0;
            lineLoop:
            while (dirCount < 5 && emptyEdges < 2) {
                int newRow = row + direction.getDirection()[0] * dirCount;
                int newCol = column + direction.getDirection()[1] * dirCount;
                placementPoint = new Point(newRow, newCol);

                //exit direction if new row,col is out of bounds
                if (!validMoveCheck(newRow, newCol)) {
                    continue directionLoop;
                }

                //exit loop if new stone is other players
                if (stone[newRow][newCol] == -stone[row][column]) {
                    break;
                }

                //add to line, could replace with int and increment
                if (stone[newRow][newCol] == stone[row][column]) {
                    currentLine.add(placementPoint);
                    dirCount++;
                    continue;
                }

                if (stone[newRow][newCol] == EMPTY) { //found placement point
                    int loopCount = 1;
                    emptyEdges++;

                    extendedEmptyLoop:
                    //extended logic loop
                    while (currentLine.size() < 5 && emptyEdges < 2) {  //line size governs max traversal, line can't be larger than 4
                        int newRowExtended = newRow + direction.getDirection()[0] * loopCount;
                        int newColExtended = newCol + direction.getDirection()[1] * loopCount;

                        //boundary check
                        if (!validDirectionCheck(loopCount, newRowExtended, newColExtended, direction)) {
                            if (currentLine.size() > 3) {
                                emptyEdges = 2;
                            }
                            break;
                        }

                        //if next stone is
                        if (stone[newRowExtended][newColExtended] == stone[row][column]) {
                            int extendTrav = 1;
                            emptyEdges++;
                            Point newStone = new Point(newRowExtended, newColExtended);
                            currentLine.add(newStone);
                            while (stone[newRowExtended][newColExtended] == stone[row][column]) {

                                newRowExtended = newRowExtended + direction.getDirection()[0] * extendTrav;
                                newColExtended = newColExtended + direction.getDirection()[1] * extendTrav;

                                if (!validDirectionCheck(loopCount, newRowExtended, newColExtended, direction)) {
                                    if (currentLine.size() > 3) {
                                        emptyEdges = 2;
                                    }
                                    break lineLoop;
                                }

                                if (stone[newRowExtended][newColExtended] == EMPTY) {
                                    emptyEdges++;
                                    break extendedEmptyLoop;
                                }

                                if (stone[newRowExtended][newColExtended] == stone[row][column]) {
                                    currentLine.add(new Point(newRowExtended, newColExtended));
                                } else {
                                    break extendedEmptyLoop;
                                }

                                if (stone[newRowExtended][newColExtended] == -stone[row][column]) {
                                    if (currentLine.size() > 3) {
                                        emptyEdges = 2;
                                    }
                                    break lineLoop;
                                }
                                extendTrav++;
                            }
                        }

                        if (stone[newRowExtended][newColExtended] == -stone[row][column]) {
                            if (currentLine.size() > 3) {
                                emptyEdges = 2;
                            }
                            break;
                        }

                        //prevent emptyEdges from exceeding
                        if (stone[newRowExtended][newColExtended] == EMPTY) {
                            emptyEdges++;
                        }
                        loopCount++;
                    }
                    emptyEdges = emptyEdges == 2 ? checkOppositePosition(direction, startingPoint, placementPoint, emptyEdges, currentLine) : emptyEdges;
                    createAIMove(direction, startingPoint, placementPoint, line, emptyEdges, currentLine);
                    continue directionLoop;
                }
                dirCount++;
            }
            if (emptyEdges > 0) {
                emptyEdges = checkOppositePosition(direction, startingPoint, placementPoint, emptyEdges, currentLine);
                createAIMove(direction, startingPoint, placementPoint, line, emptyEdges, currentLine);
            }
        }
    }

    public int checkOppositePosition(Direction directionIn, Point startingPointIn, Point endPointIn, int emptyEdgesIn, List<Point> currentLineIn) {
        //only pass in empty 2s, verify if they're really 1 or 3

        Direction oppDirection = getOppositeDirection(directionIn);
        int dirCount = 1;
        int emptySpace = 1;
        while (dirCount < 3) {
            int startRow = startingPointIn.x + oppDirection.getDirection()[0] * dirCount;
            int startColumn = startingPointIn.y + oppDirection.getDirection()[1] * dirCount;

            if (!validMoveCheck(startRow, startColumn)) {
                if (emptySpace > 1) {
                    return 2;
                }
                return 1;
            } else if (stone[startRow][startColumn] == -stone[startingPointIn.x][startingPointIn.y]) {
                if (emptySpace > 1) {
                    return 2;
                }
                return 1;
            }
            emptySpace++;
            dirCount++;
        }
        return 2;
    }

    public void evaluateCounterCapture() {
        for (AIMove aiMove : aiMoves) { //loop through all movies
            if (aiMove.moveIsBlue3TwoEnd || aiMove.moveIsBlue4TwoEnd) { //only counter Blue line 4, might expand to line 3
                pointLoop:
                for (Point linePoint : aiMove.lineSizeList) { //move through list of line and see which can be removed

                    directionLoop:
                    for (Direction direction : allDirections) {//add line
                        Point placementPoint = null;
                        Point startingPoint = null;
                        List<Point> counterLine = new ArrayList<>();
                        int dirCount = 0;
                        int blueCount = 0;
                        pathLoop:
                        while (dirCount < 4) {
                            int newRow = linePoint.x + direction.getDirection()[0] * (dirCount);
                            int newColumn = linePoint.y + direction.getDirection()[1] * (dirCount);

                            if (!validMoveCheck(newRow, newColumn)) {
                                continue directionLoop;
                            }

                            if (stone[newRow][newColumn] == blue) {
                                counterLine.add(new Point(newRow, newColumn));
                                blueCount++;
                                dirCount++;
                                continue;
                            }

                            if (stone[newRow][newColumn] == red) {
                                counterLine.add(new Point(newRow, newColumn));
                                startingPoint = new Point(newRow, newColumn);
                                break;
                            }

                            if (stone[newRow][newColumn] == EMPTY) {
                                counterLine.add(new Point(newRow, newColumn));
                                placementPoint = new Point(newRow, newColumn);
                                break;
                            }
                        }

                        int oppDirCount = 1;
                        oppPathLoop:
                        while (oppDirCount < 4) {
                            Direction oppDirection = getOppositeDirection(direction);
                            int newRow = linePoint.x + oppDirection.getDirection()[0] * (oppDirCount);
                            int newColumn = linePoint.y + oppDirection.getDirection()[1] * (oppDirCount);

                            if (!validMoveCheck(newRow, newColumn)) {
                                continue directionLoop;
                            }

                            if (stone[newRow][newColumn] == blue) {
                                counterLine.add(new Point(newRow, newColumn));
                                blueCount++;
                                oppDirCount++;
                                continue;
                            }

                            if (stone[newRow][newColumn] == red) {
                                counterLine.add(new Point(newRow, newColumn));
                                startingPoint = new Point(newRow, newColumn);
                                break;
                            }

                            if (stone[newRow][newColumn] == EMPTY) {
                                counterLine.add(new Point(newRow, newColumn));
                                placementPoint = new Point(newRow, newColumn);
                                break;
                            }
                        }

                        if ((startingPoint == null || placementPoint == null) || blueCount != 2) {
                            continue;
                        }

                        if (stone[startingPoint.x][startingPoint.y] == red && stone[placementPoint.x][placementPoint.y] == EMPTY) {
                            int counterType;
                            counterType = aiMove.moveIsBlue4TwoEnd ? 2 : 1;
                            createAIMove(direction,
                                    startingPoint,
                                    placementPoint,
                                    counter,
                                    counterType,
                                    counterLine);
                        }
                        continue pointLoop;
                    }
                }
            }
        }
    }

    public void preventCapture(int rowIn, int columnIn) {
        if (stone[rowIn][columnIn] != blue) {
            return;
        }
        Point startingPoint = new Point(rowIn, columnIn);

        directionLoop:
        for (Direction direction : allDirections) {
            ArrayList<Point> currentLine = new ArrayList<>();
            Point placementPoint = new Point(-1, -1);
            currentLine.add(startingPoint);
            int redStone = 0;
            int emptySpaces = 0;
            int dirTrav = 1;
            while (dirTrav < 4) {
                if (validDirectionCheck(dirTrav, rowIn, columnIn, direction)) {
                    int currentValue = getNextStoneValue(dirTrav, rowIn, columnIn, direction);
                    if (currentValue == EMPTY && emptySpaces < 2) {
                        if (placementPoint.equals(new Point(-1, -1))) {
                            placementPoint = new Point(getNextStoneIndices(rowIn, 0, direction, dirTrav), getNextStoneIndices(columnIn, 1, direction, dirTrav));
                        }

                        currentLine.add(new Point(getNextStoneIndices(rowIn, 0, direction, dirTrav), getNextStoneIndices(columnIn, 1, direction, dirTrav)));
                        emptySpaces++;
                    } else if (currentValue == red && dirTrav < 3) {
                        redStone++;
                        currentLine.add(new Point(getNextStoneIndices(rowIn, 0, direction, dirTrav), getNextStoneIndices(columnIn, 1, direction, dirTrav)));
                    } else if (currentValue == blue) {
                        continue directionLoop;
                    }
                    if (!placementPoint.equals(new Point(-1, -1)) && redStone == 1 && emptySpaces == 2 && !currentLine.isEmpty() && stone[currentLine.getLast().x][currentLine.getLast().y] == EMPTY) {
                        createAIMove(direction, startingPoint, placementPoint, redLoss, 0, currentLine);
                    }
                } else {
                    continue directionLoop;
                }
                dirTrav++;
            }
        }
    }

    public void createAIMove(Direction directionIn, Point startingPointIn, Point placementPointIn, String typeIn, int emptyEdgesIn, List<Point> lineSizeListIn) {
        if (placementPointIn.y == 0) {
            return;
        }

        if (noFoundMove(directionIn, startingPointIn, placementPointIn, typeIn, emptyEdgesIn, lineSizeListIn)) {
            aiMoves.add(new AIMove(directionIn, stone[startingPointIn.x][startingPointIn.y], whichPlayerTurn, startingPointIn, placementPointIn, typeIn, emptyEdgesIn, pairCountRedTan, pairCountblue, lineSizeListIn));
        }

    }

    public boolean noFoundMove(Direction directionIn, Point startingPointIn, Point placementPointIn, String typeIn, int emptyEdgesIn, List<Point> lineSizeListIn) {
        AIMove tempMove = new AIMove(directionIn, stone[startingPointIn.x][startingPointIn.y], whichPlayerTurn, startingPointIn, placementPointIn, typeIn, emptyEdgesIn, pairCountRedTan, pairCountblue, lineSizeListIn);
        for (AIMove aiMove : aiMoves) {
            if (aiMove.samePlacementCheck(tempMove)) {
                if (aiMove.replaceMove(tempMove)) {
                    aiMove.updateAIMove(tempMove); // update if the new move is the target
                    return false;
                }
                return false;
            }
        }
        return true;
    }

    public void aiCaptureCheck(int row, int column) {
        int currentTurn = stone[row][column];
        for (Direction direction : allDirections) {
            for (int dirCount = 0; dirCount < 4; dirCount++) {
                int newRow = row + direction.getDirection()[0] * dirCount;
                int newCol = column + direction.getDirection()[1] * dirCount;

                if (!validMoveCheck(newRow, newCol)) {
                    continue;
                }

                if (stone[newRow][newCol] == -stone[row][column]) {
                    List<Point> captureLine = new ArrayList<>();
                    for (int offset = 1; offset <= 2; offset++) {
                        int nextRow = row + direction.getDirection()[0] * offset;
                        int nextCol = column + direction.getDirection()[1] * offset;

                        if (!validMoveCheck(nextRow, nextCol)) {
                            continue;
                        }

                        if (stone[nextRow][nextCol] == (currentTurn * -1)) {
                            captureLine.add(new Point(nextRow, nextCol));
                        }

                        if (captureLine.size() == 2) {
                            int thirdRow = row + direction.getDirection()[0] * 3;
                            int thirdCol = column + direction.getDirection()[1] * 3;

                            if (!validMoveCheck(thirdRow, thirdCol)) {
                                continue;
                            }

                            // if (stone[thirdRow][thirdCol] == EMPTY || stone[thirdRow][thirdCol] > 1)
                            if (stone[thirdRow][thirdCol] == EMPTY) {
                                Point startingPoint = new Point(row, column);
                                Point placementPoint = new Point(thirdRow, thirdCol);
                                createAIMove(direction, startingPoint, placementPoint, capture, 0, captureLine);
                            }
                        }
                    }
                }
            }
        }
    }

    public void endGameBonusCalculation() {
      HashMap<Point, Integer> endState = new HashMap<>();

      for (AIMove move : aiMoves){
          endState.put(move.placementPoint,move.score);
      }


    }

    //old endGame
    //  aiMoveBonusArray = new HashMap<>();
    //        Set<Point> previouslyCheckedPoints = new HashSet<>();
    //
    //        for (AIMove aiMove : aiMoves) {
    //            if (aiMove.score > 3) {
    //                int bonusRanking = 0;
    //
    //                for (Direction direction : allDirections) {
    //                    for (int traversal = 1; traversal < 3; traversal++) {
    //
    //                        int currentArrayX = getNextStoneIndices(0, aiMove.placementPoint.x, direction, traversal);
    //                        int currentArrayY = getNextStoneIndices(1, aiMove.placementPoint.x, direction, traversal);
    //                        Point currentArrayPoint = new Point(currentArrayX, currentArrayY);
    //
    //                        if (!previouslyCheckedPoints.contains(currentArrayPoint)) {
    //                            for (AIMove move : aiMoves) {
    //                                if (currentArrayPoint.equals(move.placementPoint) && !aiMove.equals(move)) {
    //                                    bonusRanking++;
    //                                }
    //                            }
    //                            previouslyCheckedPoints.add(currentArrayPoint);
    //                        }
    //                    }
    //                }
    //                aiMoveBonusArray.put(aiMove, bonusRanking);
    //            }
    //        }
    //        return aiMoveBonusArray;

    private Direction getOppositeDirection(Direction dirIn) {
        return switch (dirIn) {
            case upVertically -> Direction.downVertically;
            case downVertically -> Direction.upVertically;
            case upLeft -> Direction.downRight;
            case downRight -> Direction.upLeft;
            case upRight -> Direction.downLeft;
            case downLeft -> Direction.upRight;
            case leftHorizontally -> Direction.rightHorizontally;
            case rightHorizontally -> Direction.leftHorizontally;
        };
    }

    public enum Direction {
        upVertically(new int[]{-1, 0}),
        downVertically(new int[]{1, 0}),
        rightHorizontally(new int[]{0, 1}),
        leftHorizontally(new int[]{0, -1}),
        upLeft(new int[]{-1, -1}),
        downRight(new int[]{1, 1}),
        upRight(new int[]{-1, 1}),
        downLeft(new int[]{1, -1});

        private final int[] direction;

        Direction(int[] dirIN) {
            this.direction = dirIN;
        }

        public int[] getDirection() {
            return direction.clone();
        }
    }

    public boolean validMoveCheck(int row, int column) {
        return (row < stone.length && row > -1 && column < stone.length && column > 0);
    }

    public boolean validDirectionCheck(int iteration, int row, int col, Direction direction) {
        return (validMoveCheck(row + direction.getDirection()[0] * iteration, col + direction.getDirection()[1] * iteration));
    }

    public int getNextStoneValue(int iteration, int row, int col, Direction direction) {
        return stone[row + direction.getDirection()[0] * iteration][col + direction.getDirection()[1] * iteration];
    }

    public int getNextStoneIndices(int index, int rowColumn, Direction direction, int iteration) {
        return (index + direction.getDirection()[rowColumn] * iteration);
    }
}

