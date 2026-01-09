import java.awt.*;
import java.util.Comparator;
import java.util.List;

public class AIMove implements Comparable<AIMove>, Comparator<AIMove> {

    int whichPlayerStone;
    int currentPlayersTurn;
    int emptyEdges;
    int score;
    AllAIMoves.Direction direction;
    String type;
    Point startingPoint;
    Point placementPoint;
    List<Point> lineSizeList;
    int pairCountRed;
    int pairCountBlue;
    final int blue = 1;
    final int red = -1;
    final String capture = "capture";
    final String line = "line";
    final String counter = "counter";
    final String redLoss = "redLoss";
    final int highPriorty = 13;
    final int rankZero = 110;
    final int rankOne = 100;
    final int rankTwo = 90;
    final int rankThree = 80;
    final int rankFour = 70;
    final int rankFive = 60;
    final int invalidScore = 999;
    boolean moveIsBlue3TwoEnd;

    boolean moveIsBlue4OneEnd;
    boolean moveIsBlue4TwoEnd;
    boolean moveIsBlue4ThreeEnd;
    boolean counterBool;
    boolean redLossBool;

    int bonus = 0;

    final int defaultRedOneEnd = 1;
    final int defaultRed = 2;
    final int defaultBlue = 1;

    final int blueRow2OneEnd = 3;//TBBE
    final int blueRow3OneEnd = 1;//TBBBE
    final int blueRow4OneEnd = 14;//TBBBBE  BLUE wins!!!

    final int blueRow2TwoEnd = 7;//EBBE
    final int blueRow3TwoEnd = 11;//EBBBE
    final int blueRow4TwoEnd = 2;// EBBBBE BLUE 4 in a row UNCAPPED

    final int blueRow2ThreeEnd = 7;//EBEBE
    final int blueRow3ThreeEnd = 11;//EBBEB
    final int blueRow4ThreeEnd = 14;// EBBBEBE

    final int redRow2OneEnd = 3;//BTTE
    final int redRow3OneEnd = 5; //BTTTE
    final int redRow4OneEnd = 15; //BTTTTE Computer wins!!!

    final int redRow2TwoEnd = 8;// ETTE give computer 4 in a row uncapped
    final int redRow3TwoEnd = 13;// ETTTE give computer 4 in a row uncapped// Computer MIGHT win!!!
    final int redRow4TwoEnd = 15;// ETTTTE give computer 4 in a row uncapped// Computer wins!!!

    final int redCaptureDefault = 10;
    final int redCapture2 = 11; //capture 1
    final int redCapture3 = 12;
    final int redCapture4 = 13;//
    final int redCapture5 = 15;// 5th Capture

    final int blueCaptureDefault = 9;
    final int blueCapture2 = 10; //1 capture
    final int blueCapture3 = 11;
    final int blueCapture4 = 13;
    final int blueCapture5 = 14;// 5th Capture

    final int counterRow3 = 12; //capture counter 3 stones
    final int counterRow4 = 14; //capture counter 4 stones

    public AIMove(AllAIMoves.Direction directionIn, int whichPlayerStoneIn, int currentPlayersTurnIn, Point startingPointIn, Point placementPointIn, String typeIn, int emptyEdgesIn, int pairCountRedIn, int pairCountBlueIn, List<Point> lineSizeListIn) {
        this.whichPlayerStone = whichPlayerStoneIn;
        this.currentPlayersTurn = currentPlayersTurnIn;
        this.type = typeIn;
        this.direction = directionIn;
        this.emptyEdges = emptyEdgesIn;
        this.startingPoint = startingPointIn;
        this.placementPoint = placementPointIn;
        this.pairCountRed = pairCountRedIn;
        this.pairCountBlue = pairCountBlueIn;
        this.lineSizeList = lineSizeListIn;
        this.score = newAiScore();

        this.counterBool = type.equals(counter);
        this.redLossBool = type.equals(redLoss);
        this.moveIsBlue3TwoEnd = isMoveIsBlue3TwoEnd();
        this.moveIsBlue4OneEnd = isMoveIsBlue4OneEnd();
        this.moveIsBlue4TwoEnd = isMoveIsBlue4TwoEnd();
        this.moveIsBlue4ThreeEnd = isMovesBlue4ThreeEnd();
    }

    public void updateAIMove(AIMove o) {
        this.whichPlayerStone = o.whichPlayerStone;
        this.type = o.type;
        this.currentPlayersTurn = o.currentPlayersTurn;
        this.lineSizeList = o.lineSizeList;
        this.emptyEdges = o.emptyEdges;
        this.startingPoint = o.startingPoint;
        this.placementPoint = o.placementPoint;
        this.pairCountRed = o.pairCountRed;
        this.pairCountBlue = o.pairCountBlue;
        this.score = o.score;

        this.counterBool = o.counterBool;
        this.redLossBool = o.redLossBool;
        this.moveIsBlue3TwoEnd = o.moveIsBlue3TwoEnd;
        this.moveIsBlue4TwoEnd = o.moveIsBlue4TwoEnd;
        this.moveIsBlue4ThreeEnd = o.moveIsBlue4ThreeEnd;
        this.moveIsBlue4OneEnd = o.moveIsBlue4OneEnd;
    }

    public boolean replaceMove(AIMove o) {
        return calculateValue(this) < calculateValue(o);
    }

    public int calculateValue(AIMove moveIn) {
        if (moveIn.score > highPriorty) return rankZero;
        if (moveIn.moveIsBlue4ThreeEnd) return rankOne;
        if (moveIn.moveIsBlue4OneEnd) return rankTwo;
        if (moveIn.counterBool) return rankThree;
        if (moveIn.redLossBool) return rankFour;
        if (moveIn.moveIsBlue4TwoEnd) return rankFive;
        return moveIn.score;
    }

    public boolean isMoveIsBlue3TwoEnd() {
        return (this.whichPlayerStone == blue) && (this.type.equals("line") && (this.lineSizeList.size() == 3) && (this.emptyEdges == 2) && (this.score == 11));
    }

    private boolean isMoveIsBlue4OneEnd() {
        return (this.whichPlayerStone == blue) && (this.type.equals("line") && (this.lineSizeList.size() == 4) && (this.emptyEdges == 1) && (this.score == 14));
    }

    public boolean isMoveIsBlue4TwoEnd() {
        return (this.whichPlayerStone == blue) && (this.type.equals("line") && (this.lineSizeList.size() == 4) && (this.emptyEdges == 2) && (this.score == 2));
    }

    public boolean isMovesBlue4ThreeEnd() {
        return this.whichPlayerStone == blue && this.type.equals(line) && this.lineSizeList.size() == 4 && this.emptyEdges == 3 && this.score == 14;
    }

    //https://stackoverflow.com/questions/76035021/what-are-the-benefits-of-enhanced-switch
    //https://www.geeksforgeeks.org/enhancements-for-switch-statement-in-java-13/

    public int newAiScore() {
        return switch (this.whichPlayerStone) {
            case red -> getRedScores();
            case blue -> getBlueScores();
            default -> invalidScore;
        };
    }

    public int getRedScores() {
        return switch (this.type) {
            case line -> getRedLineScores();
            case capture -> getRedCaptureScores();
            case counter -> getRedCounterScores();
            default -> invalidScore;
        };
    }

    public int getRedCounterScores() {
        return switch (this.emptyEdges) {
            case 1 -> {
                if (pairCountRed > 3) {
                    yield getRedCaptureScores();
                } else {
                    yield counterRow3;
                }
            }
            case 2 -> {
                if (pairCountRed > 4) {
                    yield getRedCaptureScores();
                } else {
                    yield counterRow4;
                }
            }
            default -> invalidScore;
        };
    }

    public int getBlueScores() {
        return switch (this.type) {
            case line -> getBlueLineScores();
            case capture -> getBlueCaptureScores();
            case redLoss -> 0;
            case counter -> 14;
            default -> invalidScore;
        };
    }

    public int getRedLineScores() {
        return switch (this.emptyEdges) {
            case 1 -> getRedLineScoresOneEnd();
            case 2 -> getRedLineScoresTwoEnd();
            case 3 -> getRedLineScoresThreeEnd();
            default -> invalidScore;
        };
    }

    private int getRedLineScoresOneEnd() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultRedOneEnd;
            case 2 -> redRow2OneEnd;
            case 3 -> redRow3OneEnd;
            case 4, 5, 6, 7, 8, 9, 10 -> redRow4OneEnd;
        };
    }

    private int getRedLineScoresTwoEnd() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultRed;
            case 2 -> redRow2TwoEnd;
            case 3 -> redRow3TwoEnd;
            case 4, 5, 6, 7, 8, 9, 10 -> redRow4TwoEnd;
        };
    }

    private int getRedLineScoresThreeEnd() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultRed;
            case 2 -> redRow2TwoEnd;
            case 3 -> redRow3TwoEnd;
            case 4, 5, 6, 7, 8, 9, 10 -> redRow4OneEnd;
        };
    }

    public int getBlueLineScores() {
        return switch (this.emptyEdges) {
            default -> invalidScore;
            case 1 -> getBlueLineScoresOneEnd();
            case 2 -> getBlueLineScoresTwoEnd();
            case 3 -> getBlueLineScoresThreeEdge();

        };
    }

    private int getBlueLineScoresOneEnd() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultBlue;
            case 2 -> blueRow2OneEnd;
            case 3 -> blueRow3OneEnd;
            case 4, 5, 6, 7, 8, 9, 10 -> blueRow4OneEnd;
        };
    }

    private int getBlueLineScoresTwoEnd() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultBlue;
            case 2 -> blueRow2TwoEnd;
            case 3 -> blueRow3TwoEnd;
            case 4 -> blueRow4TwoEnd;
            case 5, 6, 7, 8, 9, 10 -> blueRow4ThreeEnd;
        };
    }

    private int getBlueLineScoresThreeEdge() {
        return switch (this.lineSizeList.size()) {
            default -> invalidScore;
            case 1 -> defaultBlue;
            case 2 -> blueRow2ThreeEnd;
            case 3 -> blueRow3ThreeEnd;
            case 4, 5, 6, 7, 8, 9, 10 -> blueRow4ThreeEnd;
        };
    }

    public int getRedCaptureScores() {
        return switch (this.pairCountRed) {
            case 0 -> redCaptureDefault;
            case 1 -> redCapture2;
            case 2 -> redCapture3;
            case 3 -> redCapture4;
            case 4 -> redCapture5;
            default -> invalidScore;
        };
    }

    public int getBlueCaptureScores() {
        return switch (this.pairCountBlue) {
            case 0 -> blueCaptureDefault;
            case 1 -> blueCapture2;
            case 2 -> blueCapture3;
            case 3 -> blueCapture4;
            case 4 -> blueCapture5;
            default -> invalidScore;
        };
    }

    public Point getPlacementPoint() {
        return placementPoint;
    }

    @Override
    public int compareTo(AIMove o) {
        return Integer.compare(o.score, this.score);
    }

    public boolean samePlacementCheck(AIMove o2) {
        return this.placementPoint.getY() == o2.placementPoint.getY() && this.placementPoint.getX() == o2.placementPoint.getX();
    }

    @Override
    public int compare(AIMove o1, AIMove o2) {
        return Integer.compare(o2.score, o1.score);
    }
}

