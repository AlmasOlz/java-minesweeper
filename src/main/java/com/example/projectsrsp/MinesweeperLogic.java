package com.example.projectsrsp;

import java.util.Random;

public class MinesweeperLogic {
    private final int rows, cols, mines;
    private final Cell[][] board;

    public MinesweeperLogic(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.board = new Cell[rows][cols];
        initializeBoard();
    }

    private void initializeBoard() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                board[r][c] = new Cell(r, c);
            }
        }
        generateMines();
        calculateNumbers();
    }

    private void generateMines() {
        Random rand = new Random();
        int placed = 0;
        while (placed < mines) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);
            if (board[r][c].value != 9) {
                board[r][c].value = 9;
                placed++;
            }
        }
    }

    private void calculateNumbers() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (board[r][c].value == 9) continue;
                int count = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int nr = r + i, nc = c + j;
                        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                            if (board[nr][nc].value == 9) count++;
                        }
                    }
                }
                board[r][c].value = count;
            }
        }
    }

    public boolean checkWin() {
        int openedCount = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (board[r][c].isOpen) openedCount++;
            }
        }
        return openedCount == (rows * cols - mines);
    }

    public Cell[][] getBoard() { return board; }
}