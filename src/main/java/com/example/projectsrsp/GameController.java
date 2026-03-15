package com.example.projectsrsp;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

public class GameController {
    @FXML private GridPane grid;
    @FXML private Label timerLabel;
    @FXML private Label minesLabel;
    @FXML private ComboBox<String> difficultyBox;

    private int ROWS = 9, COLS = 9, MINES = 10;
    private int seconds = 0, flagsPlaced = 0;
    private Timeline timer;
    private Button[][] buttons;
    private MinesweeperLogic logic;

    private final Image mineImg = new Image(getClass().getResourceAsStream("/mine.png"));
    private final Image hitmineImg = new Image(getClass().getResourceAsStream("/hitmine.png"));
    private final Image flagImg = new Image(getClass().getResourceAsStream("/flag.png"));

    @FXML
    public void initialize() {
        newGame();
    }

    private void createGrid() {
        grid.getChildren().clear();
        buttons = new Button[ROWS][COLS];
        Cell[][] board = logic.getBoard();

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Button btn = new Button();
                btn.setPrefSize(40, 40);
                int row = r, col = c;

                btn.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY) openCell(row, col);
                    else if (e.getButton() == MouseButton.SECONDARY) toggleFlag(row, col);
                });

                buttons[r][c] = btn;
                grid.add(btn, c, r);
            }
        }
    }

    private void openCell(int r, int c) {
        Cell cell = logic.getBoard()[r][c];
        if (cell.isOpen || cell.isFlagged) return;

        cell.isOpen = true;
        Button btn = buttons[r][c];

        if (cell.value == 9) {
            btn.setGraphic(getIcon(hitmineImg));
            btn.setStyle("-fx-background-color: red;");
            gameOver(false);
            return;
        }

        updateButtonStyle(btn, cell);

        if (cell.value == 0) {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int nr = r + i, nc = c + j;
                    if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS) openCell(nr, nc);
                }
            }
        }

        if (logic.checkWin()) gameOver(true);
    }

    private void toggleFlag(int r, int c) {
        Cell cell = logic.getBoard()[r][c];
        if (cell.isOpen) return;

        cell.isFlagged = !cell.isFlagged;
        buttons[r][c].setGraphic(cell.isFlagged ? getIcon(flagImg) : null);
        flagsPlaced += cell.isFlagged ? 1 : -1;
        updateMinesLabel();
    }

    private void gameOver(boolean win) {
        stopTimer();
        if (!win) showAllMines();
        ButtonType newGameButton = new ButtonType("Жаңа ойың", ButtonBar.ButtonData.OK_DONE);
        ButtonType exitButton = new ButtonType("Шығу", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(win ? "Жеңіс!" : "Ойын бітті");
        alert.setHeaderText(win ? "Құттықтаймыз!" : "Сіз жарылдыңыз");

        alert.getButtonTypes().setAll(newGameButton, exitButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == newGameButton) {
                newGame();
            }else{
                exitGame();
            }
        });
    }

    private void showAllMines() {
        Cell[][] board = logic.getBoard();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c].value == 9) buttons[r][c].setGraphic(getIcon(mineImg));
            }
        }
    }

    private void updateButtonStyle(Button btn, Cell cell) {
        btn.setMouseTransparent(true);
        if (cell.value > 0 && cell.value < 9) {
            btn.setText(String.valueOf(cell.value));

            String color = switch (cell.value) {
                case 1 -> "blue";
                case 2 -> "green";
                case 3 -> "red";
                case 4 -> "darkblue";
                default -> "maroon";
            };
            btn.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-background-color: #eee;");
        } else if (cell.value == 0) {
            btn.setStyle("-fx-background-color: #ddd;");
        }
    }

    @FXML
    private void newGame() {
        if (difficultyBox != null && difficultyBox.getValue() != null) setDifficulty(difficultyBox.getValue());
        logic = new MinesweeperLogic(ROWS, COLS, MINES);
        flagsPlaced = 0;
        updateMinesLabel();
        createGrid();
        startTimer();
    }

    private void setDifficulty(String level) {
        switch (level) {
            case "Medium" -> { ROWS = 16; COLS = 16; MINES = 40; }
            case "Hard" -> { ROWS = 16; COLS = 30; MINES = 99; }
            default -> { ROWS = 9; COLS = 9; MINES = 10; }
        }
    }

    private ImageView getIcon(Image img) {
        ImageView iv = new ImageView(img);
        iv.setFitWidth(20); iv.setFitHeight(20);
        return iv;
    }

    private void startTimer() {
        stopTimer();
        seconds = 0;
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> timerLabel.setText("Уақыт: " + ++seconds)));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }

    private void stopTimer() { if (timer != null) timer.stop(); }
    private void updateMinesLabel() { minesLabel.setText("Миналар: " + (MINES - flagsPlaced)); }
    @FXML private void exitGame() { System.exit(0); }
}