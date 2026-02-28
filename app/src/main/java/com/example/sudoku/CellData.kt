package com.example.sudoku

import androidx.compose.ui.graphics.Color

data class CellData(val newid: Int) {
    val id: Int = 0
    var main_digit: Int = newid
    val corner_digits = Array<Boolean>(9){false}
    val center_digits = Array<Boolean>(9){false}
    val colors = Array<Color>(9){Color.Transparent}
    //val modifier_table_indices = mutableListOf<List<Int>>() //first digit in array is the modifier number
    var flags: Int = 0
    val connected_cells = mutableListOf<ConnectedCell>()
}

data class ConnectedCell(val neighbor_id: Int, val connecting_modifier: CellFlag) {}

fun CellFlagToBits(modifier: CellFlag): Int {
    var result: Int = 1
    for (i in 0 until modifier.ordinal){
        result = result shl 1
    }
    return result
}

fun AddFlag(cell: CellData, flag: CellFlag) {
    cell.flags = cell.flags or CellFlagToBits(flag)
}

fun HasFlag(cell: CellData, flag: CellFlag): Boolean {
    return cell.flags xor CellFlagToBits(flag) != 0
}

enum class CellFlag {
    RENBAN,
    GERMAN_WHISPER,
    REGION_SUM,
    ENTROPIC,
    PARITY,
    ARROW_LINE,
    THERMO_LINE,
    BETWEEN_LINE,
    MAIN_DIAGONAL_LINE_LEFT_TO_RIGHT,
    MAIN_DIAGONAL_LINE_RIGHT_TO_LEFT,
    KILLER_CAGE, //directional
    WHITE_KROPKI, //directional
    BLACK_KROPKI, //directional
    X_PAIR,
    V_PAIR,
    SQUARE_EVEN,
    CIRCLE_ODD,
}

enum class DigitCollisionType {
    MAIN,
    CENTER,
    CORNER
}

data class DigitCollisions(val main_collisions: MutableList<Int> = mutableListOf(), val coc_collisions: MutableList<Int> = mutableListOf()) {}

//have arrays of objects like an array of renbans, list the cells that are part of it, and connect it to the cells to be checked by adding the object
// id to the cell like if cell 15, 16, 17 are part of a renban and 15 gets checked, cell 15 will have renban 0 in its data
//and renban 0 will have those 3 cells listed


/*
Renbans:
- Need to traverse entire line to find the current max/min extents to check if new digit is in range
- Need renban size to check the above range
- Intersecting lines make one renban

German Whispers:
- Need to traverse entire line until a digit is found to check if the new digit matches the high/low polarity
- Need to check adjacent cells for the 5 apart rule
- Intersection lines make one GW line

Dominos:
- Need adjacent cells
- One cell can be part of multiple dominos of the same type

Region Sum:
- If the puzzle spec doesnt give the region sum value
    - Need to traverse entire line to see if a sum has been found to compare newly finished sum section against
    - For hints it would also need to compare available digits to see if the current digits are compatible with new digits

Entropy/Polarity:
- Traverse entire line
 */