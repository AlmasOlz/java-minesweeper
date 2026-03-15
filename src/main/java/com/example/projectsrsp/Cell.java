package com.example.projectsrsp;

public class Cell {
    public final int row, col;
    public int value = 0;
    public boolean isOpen = false;
    public boolean isFlagged = false;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }
}