package com.example.sudoku

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel

class SudokuViewModel : ViewModel() {
    var sgrid = mutableStateOf(SudokuGrid())
    var selected_highlighted_cells = mutableStateListOf<Int>()
    var reachable_highlighted_cells = mutableStateListOf<Int>()

}