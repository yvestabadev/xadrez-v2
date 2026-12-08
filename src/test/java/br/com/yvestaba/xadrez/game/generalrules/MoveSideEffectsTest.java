package br.com.yvestaba.xadrez.game.generalrules;

import br.com.yvestaba.xadrez.game.Position;
import br.com.yvestaba.xadrez.game.pieces.Pawn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for the side effects of special moves: the existing tests only check that
 * a move is offered, not what happens to the board (or to castling rights) afterwards.
 */
class MoveSideEffectsTest {

    private PiecesMover piecesMover;

    @BeforeEach
    void setUp() {
        this.piecesMover = new PiecesMover();
    }

    @Test
    void enPassantCaptureRemovesTheCapturedPawn() {
        piecesMover.movePiece(new Position(4, 1), new Position(4, 3));
        piecesMover.movePiece(new Position(0, 6), new Position(0, 4));
        piecesMover.movePiece(new Position(4, 3), new Position(4, 4));
        piecesMover.movePiece(new Position(3, 6), new Position(3, 4)); // black pawn double step next to white pawn

        piecesMover.movePiece(new Position(4, 4), new Position(3, 5)); // en passant capture

        assertInstanceOf(Pawn.class, piecesMover.getPiece(new Position(3, 5)));
        assertNull(piecesMover.getPiece(new Position(3, 4)), "captured pawn must be removed from the board");
    }

    @Test
    void kingCannotCastleAfterHavingMoved() {
        piecesMover.movePiece(new Position(6, 0), new Position(7, 2));
        piecesMover.movePiece(new Position(0, 6), new Position(0, 5));
        piecesMover.movePiece(new Position(4, 1), new Position(4, 2));
        piecesMover.movePiece(new Position(0, 5), new Position(0, 4));
        piecesMover.movePiece(new Position(5, 0), new Position(4, 1));
        piecesMover.movePiece(new Position(0, 4), new Position(0, 3));

        piecesMover.movePiece(new Position(4, 0), new Position(5, 0)); // king leaves e1
        piecesMover.movePiece(new Position(7, 6), new Position(7, 5));
        piecesMover.movePiece(new Position(5, 0), new Position(4, 0)); // and comes back
        piecesMover.movePiece(new Position(7, 5), new Position(7, 4));

        var valid = piecesMover.validMoves(new Position(4, 0));
        assertFalse(valid.contains(new Position(6, 0)), "castling rights must be lost once the king has moved");
    }

    @Test
    void queenSideCastlingIsBlockedByKnightOnB1() {
        piecesMover.movePiece(new Position(3, 1), new Position(3, 3));
        piecesMover.movePiece(new Position(0, 6), new Position(0, 5));
        piecesMover.movePiece(new Position(2, 0), new Position(4, 2));
        piecesMover.movePiece(new Position(0, 5), new Position(0, 4));
        piecesMover.movePiece(new Position(3, 0), new Position(3, 1));
        piecesMover.movePiece(new Position(0, 4), new Position(0, 3));
        // knight still on b1 (1,0)

        var valid = piecesMover.validMoves(new Position(4, 0));
        assertFalse(valid.contains(new Position(2, 0)), "queen-side castling requires b1 to be empty");
    }
}
