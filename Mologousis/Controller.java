package Mologousis;

import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

public class Controller {

    @FXML
    private Label movesLabel;

    @FXML
    private Label timeLabel;

    @FXML
    private Label resultLabel;

    @FXML
    private Button btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8;

    private static final int SIZE = 3;

    // Ο πίνακας κατάστασης: το 0 είναι η κενή θέση
    private int[][] board = new int[SIZE][SIZE];
    private Button[][] buttons = new Button[SIZE][SIZE];

    private int emptyRow;
    private int emptyCol;
    private int moves = 0;
    private int seconds = 0;
    private boolean gameOver = false;

    private Random random = new Random();
    private Timeline timeline;

    public void initialize() {
        buttons[0][0] = btn0;
        buttons[0][1] = btn1;
        buttons[0][2] = btn2;
        buttons[1][0] = btn3;
        buttons[1][1] = btn4;
        buttons[1][2] = btn5;
        buttons[2][0] = btn6;
        buttons[2][1] = btn7;
        buttons[2][2] = btn8;

        // Χρονόμετρο: κάθε 1 δευτερόλεπτο αυξάνει τον χρόνο
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            seconds++;
            timeLabel.setText("Χρόνος: " + seconds + " δευτ.");
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);

        newGame();
    }

    // ---------- Νέο παιχνίδι και ανακάτεμα ----------

    @FXML
    private void newGame() {
        // Βάζουμε τα πλακίδια στη σωστή σειρά 1..8 και το κενό στο τέλος
        int value = 1;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = value;
                value++;
            }
        }
        board[SIZE - 1][SIZE - 1] = 0;
        emptyRow = SIZE - 1;
        emptyCol = SIZE - 1;

        shuffle();

        moves = 0;
        seconds = 0;
        gameOver = false;
        movesLabel.setText("Κινήσεις: 0");
        timeLabel.setText("Χρόνος: 0 δευτ.");
        resultLabel.setText("");

        updateButtons();
        timeline.playFromStart();
    }

    // Ανακατεύουμε κάνοντας τυχαίες έγκυρες κινήσεις από τη λυμένη θέση.
    // Έτσι το παζλ είναι πάντα επιλύσιμο.
    private void shuffle() {
        int[] rowStep = {-1, 1, 0, 0};
        int[] colStep = {0, 0, -1, 1};

        for (int i = 0; i < 300; i++) {
            int d = random.nextInt(4);
            int newRow = emptyRow + rowStep[d];
            int newCol = emptyCol + colStep[d];

            if (newRow >= 0 && newRow < SIZE && newCol >= 0 && newCol < SIZE) {
                swapWithEmpty(newRow, newCol);
            }
        }

        // Αν κατά τύχη βγήκε ήδη λυμένο, ανακατεύουμε ξανά
        if (isSolved()) {
            shuffle();
        }
    }

    // ---------- Κίνηση πλακιδίου ----------

    @FXML
    private void onTileClick(ActionEvent event) {
        if (gameOver) {
            return;
        }

        Button clickedButton = (Button) event.getSource();

        int row = (GridPane.getRowIndex(clickedButton) == null) ? 0 : GridPane.getRowIndex(clickedButton);
        int col = (GridPane.getColumnIndex(clickedButton) == null) ? 0 : GridPane.getColumnIndex(clickedButton);

        // Το πλακίδιο κινείται μόνο αν είναι ακριβώς δίπλα στο κενό (όχι διαγώνια)
        boolean isNextToEmpty = Math.abs(row - emptyRow) + Math.abs(col - emptyCol) == 1;

        if (isNextToEmpty) {
            swapWithEmpty(row, col);
            moves++;
            movesLabel.setText("Κινήσεις: " + moves);
            updateButtons();
            checkWin();
        }
    }

    private void swapWithEmpty(int row, int col) {
        board[emptyRow][emptyCol] = board[row][col];
        board[row][col] = 0;
        emptyRow = row;
        emptyCol = col;
    }

    // ---------- Εμφάνιση ----------

    private void updateButtons() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Button b = buttons[r][c];
                if (board[r][c] == 0) {
                    b.setText("");
                    b.setStyle("-fx-background-color: #2c3e50;");
                } else {
                    b.setText(String.valueOf(board[r][c]));
                    b.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-background-color: #3498db; -fx-text-fill: white;");
                }
            }
        }
    }

    // ---------- Έλεγχος νίκης ----------

    private boolean isSolved() {
        int value = 1;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (r == SIZE - 1 && c == SIZE - 1) {
                    return board[r][c] == 0;
                }
                if (board[r][c] != value) {
                    return false;
                }
                value++;
            }
        }
        return true;
    }

    private void checkWin() {
        if (isSolved()) {
            gameOver = true;
            timeline.stop();
            resultLabel.setText("Συγχαρητήρια! Το παζλ λύθηκε σε " + moves + " κινήσεις και " + seconds + " δευτ.!");
        }
    }
}
