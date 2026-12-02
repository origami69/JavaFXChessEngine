package com.example.demo;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class GameEngine implements PieceListener  {

    private final ChessBoard board;
    private Piece[][] logic;
    private boolean whiteTurn = true;
    private boolean inCheck = false;
    private final int boardSize;
    private int[] blackKing;
    private int[] whiteKing;
    private HashMap<String, int[][]> whiteJumpers = new HashMap<String, int[][]>(16);
    private HashMap<String, int[][]> blackJumpers = new HashMap<String, int[][]>(16);
    private final int[][] movementVectorSet =
            {{-1, 0}, {1, 0},
            {0, -1}, {0, 1},
            {-1, -1}, {-1, 1},
            {1, -1}, {1, 1}};
    private int x;
    private int y;
    public GameEngine(ChessBoard board){
        this.board = board;
        this.boardSize = board.SIZE;
        logic = new Piece[board.SIZE][board.SIZE];
    }

    //show the set of possible moves here
    @Override
    public void onPieceClicked(int x, int y) {
        this.x = x;
        this.y = y;
    }
    // this will handle the conditions
    //QueueF<Piece> holder = new QueueF<Piece>(boardSize);
    @Override
    public Boolean setOnMouseReleased(double getX, double getY) {
        //thi will make sure that the piece will move in the proper turn for example
        // a black piece will only turn when isWhite is false
        if (logic[y][x] == null) {
            return false;
        }
        if(logic[y][x].getWhite() == whiteTurn) {
            //TODO: check the queue first since this will tell us if a piece has given us check
            Tile temp = board.getTileAt(getX, getY);
            if (temp == null) {
                return false;
            }
            int theX = temp.getX();
            int theY = temp.getY();

            //if this is null this means the kill moves is the moveset
            if(logic[y][x].killMoves != null){
                //these moves only  travel
                if (!logic[y][x].getSlide()) {
                    if(logic[theY][theX] == null){
                        for(int[] moveSet : logic[y][x].generalMoves) {
                            if((x + moveSet[0]) == theX && (y + moveSet[1]) == theY) {
                                return theSuperFunction(theX, theY);
                            }
                        }
                    }else{
                        for(int[] kills : logic[y][x].killMoves){
                            if((x + kills[0]) == theX && (y + kills[1]) == theY) {
                                if (logic[theY][theX].getWhite() != whiteTurn) {
                                    return theSuperFunction(theX, theY);
                                }
                                return false;
                            }
                        }
                    }
                    return false;
                }else{
                    if(logic[theY][theX] == null){
                        for(int[] moveSet : logic[y][x].generalMoves){
                            //this looks for a moveset that matches our current destination move based on the start
                            int temp1 = x + moveSet[0];
                            int temp2 = y + moveSet[1];
                            while((temp1 < boardSize && temp1 > -1) && (temp2 < boardSize && temp2 > -1)) {
                                if(logic[temp2][temp1] != null){
                                    break;
                                } else if (temp1 == theX && temp2 == theY) {
                                    return theSuperFunction(theX, theY);
                                }
                                temp1 = temp1 + moveSet[0];
                                temp2 = temp2 + moveSet[1];
                            }
                        }
                    }else{
                        for(int[] kills : logic[y][x].killMoves){
                            //this looks for a moveset that matches our current destination move based on the start
                            int temp1 = x + kills[0];
                            int temp2 = y + kills[1];
                            while((temp1 < boardSize && temp1 > -1) && (temp2 < boardSize && temp2 > -1)) {
                                if (temp1 == theX && temp2 == theY) {
                                    if(logic[theY][theX].getWhite() != whiteTurn){
                                        return theSuperFunction(theX, theY);
                                    }
                                    return false;
                                }else if(logic[temp2][temp1] != null){
                                    break;
                                }
                                temp1 = temp1 + kills[0];
                                temp2 = temp2 + kills[1];
                            }
                        }
                    }
                }
            }else{
                if (!logic[y][x].getSlide()) {
                    for(int[] moveSet : logic[y][x].generalMoves) {
                        if((x + moveSet[0]) == theX && (y + moveSet[1]) == theY) {
                            if (logic[theY][theX] == null || logic[theY][theX].getWhite() != whiteTurn) {
                                return theSuperFunction(theX, theY);
                            }
                            return false;
                        }
                    }
                    return false;
                }else{
                    for(int[] moveSet : logic[y][x].generalMoves){
                        //this looks for a moveset that matches our current destination move based on the start
                        int temp1 = x + moveSet[0];
                        int temp2 = y + moveSet[1];
                        while((temp1 < boardSize && temp1 > -1) && (temp2 < boardSize && temp2 > -1)) {
                            if (temp1 == theX && temp2 == theY) {
                                if(logic[theY][theX] == null || logic[theY][theX].getWhite() != whiteTurn){
                                    return theSuperFunction(theX, theY);
                                }
                                return false;
                            } else if(logic[temp2][temp1] != null){
                               break;
                            }
                            temp1 = temp1 + moveSet[0];
                            temp2 = temp2 + moveSet[1];
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void addPiece(int x, int y, Piece thePiece) {
        if(!thePiece.getSlide()){
            // we will need this for checking jump pieces
            Map<String, int[][]> enemyJumpers = thePiece.getWhite() ? blackJumpers : whiteJumpers;
            if(!enemyJumpers.containsKey(thePiece.getName())){
                if(thePiece.killMoves == null){
                    enemyJumpers.put(thePiece.getName(), thePiece.generalMoves);
                }else{
                    enemyJumpers.put(thePiece.getName(), thePiece.killMoves);
                }
                if(Objects.equals(thePiece.getName(), "king")){
                    if(thePiece.getWhite()){
                        whiteKing = new int[]{x, y};
                    }else{
                        blackKing = new int[]{x, y};
                    }
                }
            }
        }
        logic[y][x] = thePiece;
    }
    public void movePiece(int x1, int y1, int x2, int y2) {
        Piece piece = logic[y1][x1];

        if (piece == null) {
            System.out.println("ERROR: No logic piece at " + x1 + "," + y1);
            return;
        }

        logic[y2][x2] = piece;
        logic[y1][x1] = null;
    }
    public void hasGivenCheck(){
        // we need to check if we have our opponents king in check
        //usually we should track the kings movements but im feeling lazy so i will do a search
        if(whiteTurn){
            inCheck = !isKingSafe(blackKing[0], blackKing[1], false);
        }else{
            inCheck = !isKingSafe(whiteKing[0], whiteKing[1], true);
        }
    }
    public boolean isKingSafe(int xVal, int yVal, boolean amIWhite){
        for(int[] movements : movementVectorSet){
            int temp1 = xVal + movements[0];
            int temp2 = yVal + movements[1];
            while((temp1 < boardSize && temp1 > -1) && (temp2 < boardSize && temp2 > -1)){
                if(logic[temp2][temp1] != null){
                    if(logic[temp2][temp1].getWhite() != amIWhite){
                        if(logic[temp2][temp1].getSlide()){
                            if(logic[temp2][temp1].killMoves == null &&  Arrays.stream(logic[temp2][temp1].generalMoves)
                                    .anyMatch(move -> Arrays.equals(move, movements))){
                                return false;
                            }else{
                                if(Arrays.stream(logic[temp2][temp1].killMoves)
                                        .anyMatch(move -> Arrays.equals(move, movements))){
                                    return false;
                                }
                            }
                        }
                    }
                    break;
                }
                temp1 += movements[0];
                temp2 += movements[1];
            }
        }
        Map<String, int[][]> enemyJumpers = amIWhite ? blackJumpers : whiteJumpers;
        for(Map.Entry<String, int[][]> entry : enemyJumpers.entrySet()) {
            String key = entry.getKey();
            int[][] value = entry.getValue();
            int temp1;
            int temp2;
            for(int[] val : value) {
                temp1 = xVal + val[0];
                temp2 = yVal + val[1];
                if((temp1 < boardSize && temp1 > -1) && (temp2 < boardSize && temp2 > -1)){
                    if(logic[temp2][temp1] != null && logic[temp2][temp1].getWhite() != amIWhite && Objects.equals(logic[temp2][temp1].getName(), key)){
                        return false;
                    }
                }
            }
        }
        return true;
    }
    // i need god
    public boolean theSuperFunction(int theX, int theY) {
        Piece save1 = logic[y][x];
        Piece save2 = logic[theY][theX];
        movePiece(x,y,theX,theY);
        if(!extraRulesDestination(save1, theX, theY)){
            logic[y][x] = save1;
            logic[theY][theX] = save2;
            return false;
        }
        if(inCheck){
            if(whiteTurn){
                if(isKingSafe(whiteKing[0], whiteKing[1], true)){
                    inCheck = false;
                    hasGivenCheck();
                    board.movePiece(y, x, theY, theX);
                    whiteTurn = !whiteTurn;
                    //play a sound effect
                    board.flipScreen(whiteTurn);
                    return true;
                }
            }else{
                if(isKingSafe(blackKing[0], blackKing[1], false)){
                    inCheck = false;
                    hasGivenCheck();
                    board.movePiece(y, x, theY, theX);
                    whiteTurn = !whiteTurn;
                    //play a sound effect
                    board.flipScreen(whiteTurn);
                    return true;
                }
            }
            logic[y][x] = save1;
            logic[theY][theX] = save2;
            return false;
        }
        if(whiteTurn){
            if(!isKingSafe(whiteKing[0], whiteKing[1], true)){
                logic[y][x] = save1;
                logic[theY][theX] = save2;
                return false;
            }
        }else if(!isKingSafe(blackKing[0], blackKing[1], false)){
            logic[y][x] = save1;
            logic[theY][theX] = save2;
            return false;
        }
        hasGivenCheck();
        board.movePiece(y, x, theY, theX);
        whiteTurn = !whiteTurn;
        //play a sound effect
        board.flipScreen(whiteTurn);
        return true;
    }
    //make extra rules here
    // i depend on that array for isKingSafe in each pieces general and killer moves so dont remove it first and then check
    //also use whiteking or blackking arrays if you are not moving the king

    public boolean extraRulesDestination(Piece thePiece, int destinationX, int destinationY){
        if(Objects.equals(thePiece.getName(), "pawn")){
            // the first move for pawn will always have
            if(whiteTurn){
                if(!isKingSafe(whiteKing[0], whiteKing[1], true)){
                    return false;
                }
            }else{
                if(!isKingSafe(blackKing[0], blackKing[1], false)){
                    return false;
                }
            }
            if(thePiece.generalMoves.length != 1){
                //this means the pawn must use its normal move first these rules are supposed to be custom made
                thePiece.generalMoves = new int[][]{thePiece.generalMoves[0]};
            }
            return true;
        }else if(Objects.equals(thePiece.getName(), "king")){
            if(isKingSafe(destinationX, destinationY, whiteTurn)){
                if(whiteTurn){
                    whiteKing = new int[]{destinationX, destinationY};
                }else{
                    blackKing = new int[]{destinationX, destinationY};
                }
                inCheck = false;
                return true;
            }
            return false;
        }
        return true;
    }
}
