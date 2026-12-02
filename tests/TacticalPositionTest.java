package com.example.demo;

import com.example.demo.TacticalPosition.Square;
import com.example.demo.TacticalPosition.Threat;
import java.util.List;

public class TacticalPositionTest {
    static int checks;
    static final int[][] ROOK = {{1,0},{-1,0},{0,1},{0,-1}};
    static final int[][] BISHOP = {{1,1},{1,-1},{-1,1},{-1,-1}};
    static final int[][] QUEEN = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
    static final int[][] KNIGHT = {{1,2},{1,-2},{-1,2},{-1,-2},{2,1},{2,-1},{-2,1},{-2,-1}};

    static Square s(int x, int y) { return new Square(x,y); }
    static void check(boolean result, String message) {
        if (!result) throw new AssertionError(message);
        checks++;
    }
    static Piece piece(String name, boolean white) {
        Piece p = new Piece(name);
        p.setWhite(white);
        p.setIsSlide(List.of("rook", "bishop", "queen").contains(name));
        p.generalMoves = switch (name) {
            case "rook" -> ROOK;
            case "bishop" -> BISHOP;
            case "queen", "king" -> QUEEN;
            case "knight" -> KNIGHT;
            case "pawn" -> new int[][]{{0,white ? -1 : 1},{0,white ? -2 : 2}};
            default -> throw new IllegalArgumentException(name);
        };
        if (name.equals("pawn")) p.killMoves = new int[][]{{-1,white ? -1 : 1},{1,white ? -1 : 1}};
        return p;
    }
    static void add(TacticalPosition p, String name, boolean white, int x, int y) {
        p.put(s(x,y), piece(name,white));
    }
    static TacticalPosition start() {
        TacticalPosition p = new TacticalPosition(8);
        String[] back = {"rook","knight","bishop","queen","king","bishop","knight","rook"};
        for (int x=0;x<8;x++) {
            add(p,back[x],true,x,7); add(p,back[x],false,x,0);
            add(p,"pawn",true,x,6); add(p,"pawn",false,x,1);
        }
        return p;
    }
    static long perft(TacticalPosition p, boolean white, int depth) {
        if (depth == 0) return 1;
        long count=0;
        for (int y=0;y<8;y++) for (int x=0;x<8;x++) {
            Square from=s(x,y);
            for (Square to:p.legalMoves(from,white)) count+=perft(p.after(from,to),!white,depth-1);
        }
        return count;
    }
    public static void main(String[] args) {
        TacticalPosition p=start();
        check(perft(p,true,1)==20,"starting move count");
        check(perft(p,true,2)==400,"perft 2");
        check(perft(p,true,3)==8902,"perft 3");
        check(p.legalMoves(s(4,6),true).equals(List.of(s(4,4),s(4,5))),"pawn legal targets");
        check(p.legalMoves(s(4,1),true).isEmpty(),"wrong turn");
        check(!p.inCheck(true)&&!p.inCheck(false),"starting checks");
        check(p.analyze().whiteControl()[5][4]==2,"two white pawns control e3");
        check(p.analyze().blackControl()[2][4]==2,"two black pawns control e6");
        check(p.analyze().threats().isEmpty(),"no immediate starting threats");
        TacticalPosition preview=p.after(s(4,6),s(4,4));
        check(preview.at(s(4,4))==p.at(s(4,6)),"preview uses moved piece");
        check(p.at(s(4,4))==null && p.at(s(4,6))!=null,"preview leaves board unchanged");
        check(preview.analyze().whiteControl()[3][3]==1,"preview adds pawn attack");
        check(!preview.isLegal(s(4,4),s(4,2),true),"no second double pawn step");
        add(p,"knight",true,4,5);
        check(!p.isLegal(s(4,6),s(4,4),true),"blocked double pawn step");
        check(!p.isLegal(s(4,6),s(3,5),true),"no empty diagonal pawn move");
        check(!p.play(s(4,6),s(4,5),true),"cannot capture friendly piece");
        check(p.at(s(4,6))!=null,"rejected move leaves source unchanged");
        TacticalPosition q=new TacticalPosition(8);
        add(q,"king",true,4,7); add(q,"king",false,0,0);
        add(q,"rook",false,4,0); add(q,"bishop",true,4,5);
        check(!q.isLegal(s(4,5),s(5,4),true),"pinned bishop cannot move");
        check(q.attacksFrom(s(4,0)).contains(s(4,5)),"rook attacks first blocker");
        check(!q.attacksFrom(s(4,0)).contains(s(4,6)),"rook cannot attack beyond blocker");
        check(q.analyze().threats().contains(new Threat(s(4,0),s(4,5),false)),"enemy threat arrow");
        check(q.attacksFrom(s(4,5)).contains(s(5,4)),"pinned piece still controls square");
        q.put(s(4,5),null);
        check(q.inCheck(true),"discovered rook check");
        check(!q.isLegal(s(4,7),s(4,6),true),"king cannot stay on attacked file");
        check(!q.isLegal(s(4,0),s(4,7),false),"no king capture");
        TacticalPosition r=new TacticalPosition(8);
        add(r,"king",true,4,4); add(r,"king",false,7,0);
        add(r,"pawn",false,3,3);
        check(r.inCheck(true),"black pawn attacks downward");
        check(!r.isAttacked(s(3,4),false),"pawn push is not an attack");
        add(r,"rook",true,0,3);
        check(r.attacksFrom(s(0,3)).contains(s(3,3)),"rook can attack pawn");
        TacticalPosition cap=r.after(s(0,3),s(3,3));
        check(r.at(s(3,3)).getName().equals("pawn"),"preview capture preserves original victim");
        check(cap.at(s(3,3)).getName().equals("rook") && cap.at(s(0,3))==null,"preview capture occupancy");
        check(!cap.inCheck(true),"preview resolves check");
        check(r.play(s(0,3),s(3,3),true)&&!r.inCheck(true),"same capture accepted");
        TacticalPosition d=new TacticalPosition(8);
        add(d,"rook",true,0,0); add(d,"pawn",true,0,3);
        check(d.analyze().whiteControl()[3][0]==1,"friendly piece defended");
        check(d.analyze().whiteControl()[4][0]==0,"control stops at friendly piece");
        check(d.analyze().threats().isEmpty(),"friendly defense not an enemy threat");
        System.out.println("PASS: "+checks+" tactical and move-rule checks (including perft 1-3)");
    }
}
