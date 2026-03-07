package com.example.sudoku

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel

data class CellRender(
    var main_digit: Int = 0,
    var corner_digit_mask: Int = 0,
    var center_digit_mask: Int = 0,
    var flags: Int = 0,
    var color_mask: Int = 0
)
class SudokuViewModel : ViewModel() {
    val sudoku_grid = SudokuGrid()
    val render_grid = mutableStateListOf<CellRender>().apply{ repeat(81){ add(CellRender()) } }

    val selected_cells = mutableStateListOf<Int>()
    val reachable_highlighted_cells = mutableStateListOf<Int>()
    var multiselect_mode = mutableStateOf(false)
    var ortho_line_drawing_mode = mutableStateOf(false)
    var border_line_drawing_mode = mutableStateOf(false)

    fun onAction(type: ActionType, cell_id: Int) {
        when (type) {
            ActionType.GRID_CELL_SELECT -> {
                if (!multiselect_mode.value) {
                    selected_cells.clear()
                }
                selected_cells.add(cell_id)
                reachable_highlighted_cells.addAll(sudoku_grid.GetReachableCells(selected_cells))
            }
            ActionType.KEYPAD_PRESS -> {

            }
            else -> {}
        }
    }

    fun SetMainDigit(cell_id: Int, digit: Int) {
        sudoku_grid.cells[cell_id].main_digit = digit
        val old = render_grid[cell_id]
        render_grid[cell_id] = old.copy(main_digit = digit)
    }

    fun ToggleCornerDigit(cell_id: Int, digit: Int) {
        val curr_mask = sudoku_grid.cells[cell_id].corner_digit_mask
        val bit_mask = 1 shl (digit-1)
        val new_mask = curr_mask xor bit_mask
        sudoku_grid.cells[cell_id].corner_digit_mask = new_mask
        render_grid[cell_id].corner_digit_mask = new_mask
    }

    fun ToggleCenterDigit(cell_id: Int, digit: Int) {
        val curr_mask = sudoku_grid.cells[cell_id].center_digit_mask
        val bit_mask = 1 shl (digit-1)
        val new_mask = curr_mask xor bit_mask
        sudoku_grid.cells[cell_id].center_digit_mask = new_mask
        render_grid[cell_id].center_digit_mask = new_mask
    }

    fun onToolAction(type: ActionType) {
        when (type) {
            ActionType.ERASE -> {

            }
            ActionType.UNDO -> {
                //pop from deque front
            }
            ActionType.REDO -> {
                //add to deque front
            }
            ActionType.PAUSE -> {
                //bring up pause menu
            }
            ActionType.HELP -> {
                //bring up help menu
            }
            ActionType.SETTINGS -> {
                //bring up settings menu
            }
            ActionType.TOGGLE_STAMPS -> {

            }
            ActionType.TOGGLE_MULTISELECT -> {
                multiselect_mode.value = !multiselect_mode.value
            }
            ActionType.TOGGLE_ORTHO_LINE_DRAW -> {
                ortho_line_drawing_mode.value = !ortho_line_drawing_mode.value
            }
            ActionType.TOGGLE_BORDER_LINE_DRAW -> {
                border_line_drawing_mode.value = !border_line_drawing_mode.value
            }
            ActionType.TOGGLE_COLOR_SELECT -> {

            }
            else -> {}
        }

    }

}