package com.example.sudoku

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
Reachables that are default handled by normal sudoku rules:
- dominos
 */

/*
Backend grid should have
- Center digit
- Corner digits
- Middle digits
- Cell modifiers
- Cell connectivity

View Model grid should have
- Current highlight state
-
 */

/*
Will need an enum or struct for tracking what actions are done to use in an undo/redo stack
 */

class SudokuGrid {
    val cells = MutableList(9) { rindex ->
        MutableList<CellData>(9) {
            cindex -> CellData(rindex*9+cindex)
        }
    }

    var reachable_rules: Array<(row: Int, col: Int, reachable: MutableSet<Int>) -> Unit> = arrayOf()

    var knight_reachable_coord_modifiers = listOf<Pair<Int, Int>>(
        Pair(-1, -2), Pair(-1, 2), Pair(-2, -1), Pair(-2, 1),
        Pair(1, -2), Pair(1, 2), Pair(2, -1), Pair(2, 1)
    )

    var king_reachable_coord_modifiers = listOf<Pair<Int, Int>>(
        Pair(-1, -1), Pair(0, -1), Pair(1, -1), Pair(-1, 0),
        Pair(1, 0), Pair(-1, 1), Pair(0, 1), Pair(1, 1)
    )

    val lines = Array<MutableList<List<Int>>>(9){mutableListOf<List<Int>>()}

    fun GetCellID(row: Int, col: Int): Int {
        return 9 * row + col
    }

    fun GetCell(id: Int): CellData {
        return cells[id/9][id%9]
    }

    fun GetCell(row: Int, col: Int): CellData {
        return cells[row][col]
    }

    fun GetRowColFromID(id: Int): Pair<Int, Int> {
        return Pair(id/9, id%9)
    }

    fun GetReachableCells(row: Int, col: Int): MutableSet<Int> {
        val reachable = mutableSetOf<Int>()
        for (rule in reachable_rules) {
            rule(row, col, reachable)
        }
        return reachable
    }


    fun CellInBounds(row: Int, col: Int): Boolean {
        return row in 0..<9 && col in 0..<9
    }

    fun GetRowReachable(row: Int, col: Int): List<Int> {
        val reachable = mutableListOf<Int>()
        for (i in 0..<9) {
            if (i != col) {
                reachable.add(GetCellID(row, i))
            }
        }
        return reachable
    }

    fun GetColumnReachable(row: Int, col: Int): List<Int> {
        val reachable = mutableListOf<Int>()
        for (i in 0..<9) {
            if (i != row) {
                reachable.add(GetCellID(i, col))
            }
        }
        return reachable
    }


    fun GetLTRExtendedDiagonalReachable(row: Int, col: Int): List<Int> {
        var diag_offset = 1
        val reachable = mutableListOf<Int>()
        var upper_in_bounds = CellInBounds(row-diag_offset, col-diag_offset)
        var lower_in_bounds = CellInBounds(row-diag_offset, col-diag_offset)
        while (upper_in_bounds || lower_in_bounds) {
            if (upper_in_bounds) {
                reachable.add(GetCellID(row-diag_offset, col-diag_offset))
            }
            if (lower_in_bounds) {
                reachable.add(GetCellID(row+diag_offset, col+diag_offset))
            }
            diag_offset++
            upper_in_bounds = CellInBounds(row-diag_offset, col-diag_offset)
            lower_in_bounds = CellInBounds(row-diag_offset, col-diag_offset)
        }
        return reachable
    }

    fun GetRTLExtendedDiagaonalReachable(row: Int, col: Int): List<Int> {
        var diag_offset = 1
        val reachable = mutableListOf<Int>()
        var upper_in_bounds = CellInBounds(row-diag_offset, col+diag_offset)
        var lower_in_bounds = CellInBounds(row+diag_offset, col-diag_offset)
        while (upper_in_bounds || lower_in_bounds) {
            if (upper_in_bounds) {
                reachable.add(GetCellID(row-diag_offset, col+diag_offset))
            }
            if (lower_in_bounds) {
                reachable.add(GetCellID(row+diag_offset, col-diag_offset))
            }
            diag_offset++
            upper_in_bounds = CellInBounds(row-diag_offset, col+diag_offset)
            lower_in_bounds = CellInBounds(row+diag_offset, col-diag_offset)
        }
        return reachable
    }

    fun GetOrthogonalCellsForFlag(cell: CellData, flag: CellFlag): List<Int> {
        val adjacent = mutableListOf<Int>()
        for (cc in cell.connected_cells) {
            val neighbor = GetCell(cc.neighbor_id)
            if (HasFlag(neighbor, flag)) {
                adjacent.add(cc.neighbor_id)
            }
        }
        return adjacent
    }

    fun GetNormalSudokuReachable(id: Int, reachable: MutableSet<Int>) {
        val row_col = GetRowColFromID(id)
        reachable.addAll(GetColumnReachable(row_col.first, row_col.second))
        reachable.addAll(GetRowReachable(row_col.first, row_col.second))

        //get reachable in box code
        val box_row_start = (id / 27) * 27
        val box_col_start = id % 9
        val box_start = box_row_start + box_col_start
        for (i in 0 until 3) {
            for (j in 0 until 3) {
                val curr_cell = box_start + 9 * i + j
                reachable.add(curr_cell)
            }
        }
    }

    fun GetLineReachable(row: Int, col: Int, line_type: CellFlag): MutableSet<Int> {
        val cell: CellData = GetCell(row, col)
        val result = mutableSetOf<Int>()
        if (HasFlag(cell, line_type)) {
            val cell_id = GetCellID(row, col)

            for (line in lines[line_type.ordinal]) {
                if (line.contains(cell_id)) {
                    result.addAll(line)
                }
            }
        }
        return result
    }

    fun GetDominoReachable(row: Int, col: Int, domino_type: CellFlag): List<Int> {
        val cell: CellData = GetCell(row, col)
        if (HasFlag(cell, domino_type)) {
            return GetOrthogonalCellsForFlag(cell, domino_type)
        }
        return listOf()
    }

    fun GetKnightReachable(row: Int, col: Int): List<Int> {
        val result = mutableListOf<Int>()
        for (coord in knight_reachable_coord_modifiers) {
            val new_row = row + coord.first
            val new_col = col + coord.second
           if (CellInBounds(new_row, new_col)) {
               result.add(GetCellID(new_row, new_col))
           }
        }
        return result
    }

    fun GetKingReachable(row: Int, col: Int): List<Int> {
        val result = mutableListOf<Int>()
        for (coord in king_reachable_coord_modifiers) {
            val new_row = row + coord.first
            val new_col = col + coord.second
            if (CellInBounds(new_row, new_col)) {
                result.add(GetCellID(new_row, new_col))
            }
        }
        return result
    }

    fun GetQueenReachable(row: Int, col: Int): List<Int> {
        val result = mutableListOf<Int>()
        result.addAll(GetLTRExtendedDiagonalReachable(row, col))
        result.addAll(GetRTLExtendedDiagaonalReachable(row, col))
        result.addAll(GetRowReachable(row, col))
        result.addAll(GetColumnReachable(row, col))
        return result
    }

    fun GetBishopReachable(row: Int, col: Int): List<Int> {
        val result = mutableListOf<Int>()
        result.addAll(GetLTRExtendedDiagonalReachable(row, col))
        result.addAll(GetRTLExtendedDiagaonalReachable(row, col))
        return result
    }

    /*
    COLLISIONS

    Calling pattern that I think will happen with reachable vs collision:
        Reachables will get used all the time for highlighting which cells are reachable
        Collisions only get checked when a main digit is placed in a cell
        The GetXXXDigitCollisions functions will always run when checking collisions
        The other collision functions would only run if checking that rule type is toggled on since
            these would only be checking possible collisions SPECIFIC TO THAT RULE
     */

    fun GetMainDigitCollisions(digit: Int, reachable: MutableSet<Int>): List<Int> {
        val result = mutableListOf<Int>()
        for (id in reachable) {
            if (GetCell(id).main_digit == digit) {
                result.add(id)
            }
        }
        return result
    }

    fun GetCornerDigitCollisions(digit: Int, reachable: MutableSet<Int>): List<Int> {
        val result = mutableListOf<Int>()
        for (id in reachable) {
            val corner_digits = GetCell(id).corner_digits
            if (corner_digits[digit]) {
                result.add(id)
            }
        }
        return result
    }

    fun GetCenterDigitCollisions(digit: Int, reachable: MutableSet<Int>): List<Int> {
        val result = mutableListOf<Int>()
        for (id in reachable) {
            val center_digits = GetCell(id).center_digits
            if (center_digits[digit]) {
                result.add(id)
            }
        }
        return result
    }

    fun GetAllDigitCollisions(digit: Int, reachable: MutableSet<Int>): DigitCollisions {
        val result = DigitCollisions()
        result.main_collisions.addAll(GetMainDigitCollisions(digit, reachable))
        result.coc_collisions.addAll(GetCenterDigitCollisions(digit, reachable))
        result.coc_collisions.addAll(GetCornerDigitCollisions(digit, reachable))
        return result
    }

    fun GetRenbanCollisions(row: Int, col: Int, digit: Int): DigitCollisions {
        val cell = CellData(0)
        var result = DigitCollisions()
        if (HasFlag(cell, CellFlag.RENBAN)) {
            val reachable = GetLineReachable(0, 0, CellFlag.RENBAN)
            result = GetAllDigitCollisions(digit, reachable)
            var min_on_line = 10
            var max_on_line = 0
            for (id in reachable) {
                val rcell = GetCell(id)
                if (rcell.main_digit in 1..9) {
                    min_on_line = min(rcell.main_digit, min_on_line)
                    max_on_line = max(rcell.main_digit, max_on_line)
                }
            }
            //if no digits on the line, return
            if (min_on_line > max_on_line) {
                return result
            }
            //if one digit on the line, compare distance of that cell's digit with the length of the line
            if (min_on_line == max_on_line) {
                val line_diff = abs(min_on_line - reachable.size)
                val digit_diff = abs(min_on_line - digit)
                if (digit_diff > line_diff) {
                    result
                    return result
                }
            }

            /*
            if more than one digit on the line i.e. 7 and 5 on line of size 5:
            -   add a digit above 7
            -       make sure the distance between min and new digit is less than or equal to the line length
            -   add a digit below 5
            -       make sure the distance between max and new digit is less than or equal to the line length
            -   add a digit between 5 and 7
            -       return
             */
            if (digit in (min_on_line + 1)..<max_on_line) {
                return result
            }
            if (digit > max_on_line) {
                val digit_diff = abs(min_on_line - digit)
                if (digit_diff >= reachable.size) {
                    result.main_collisions.add(GetCellID(row, col))
                    return result
                }
            }
            if (digit < min_on_line) {
                val digit_diff = abs(max_on_line - digit)
                if (digit_diff >= reachable.size) {
                    result.main_collisions.add(GetCellID(row, col))
                    return result
                }
            }

            /*
            still need to check the DigitCollision functions for digit matching
             */
        }
        return result
    }

    fun GetGermanWhisperCollisions(row: Int, col: Int, reachable: MutableSet<Int>) {
        val new_digit = row
        val cell: CellData = GetCell(row, col)
        if (HasFlag(cell, CellFlag.GERMAN_WHISPER)) {
            if (new_digit == 5) {
                //break something since the rule failed
            }
        }
        //crawl across GW line looking for digits to check polarity
    }

    fun EntropyLinesRule(id: Int, reachable: MutableSet<Int>) {
        //crawl across line to find some currently set polarity to check if the new digit's polarity works

    }

    fun RegionSumRule(id: Int, reachable: MutableSet<Int>) {
        //crawl if we dont know the region sum value based on puzzle description

    }

    fun ArrowRule(id: Int, reachable: MutableSet<Int>) {
        //crawl comparing greater than/less than values
        //need access to the sum at some point
        //walk line to see if current digits can work for a possible sum based on current digits and length of arrow

    }

    fun ThermoRule(id: Int, reachable: MutableSet<Int>) {
        //crawl comparing greater than/less than values

    }

    fun SlowThermoRule(id: Int, reachable: MutableSet<Int>) {

        //crawl comparing greater than/less than values
    }

    fun BlackKropkiRule(id: Int, reachable: MutableSet<Int>) {
        //just check neighbor

    }

    fun WhiteKropkiRule(id: Int, reachable: MutableSet<Int>) {
        //just check neighbor

    }

    fun XVRule(id: Int, reachable: MutableSet<Int>) {
        //just check neighbor
    }

    fun SandwichRule(id: Int, reachable: MutableSet<Int>) {

    }

    fun BetweenLineRule(id: Int, reachable: MutableSet<Int>) {
        //crawl line

    }

    fun ParityLineRule(id: Int, reachable: MutableSet<Int>) {
        //crawl line

    }

    fun OddCircleRule(id: Int, reachable: MutableSet<Int>) {
        //self check

    }

    fun EvenSquareRule(id: Int, reachable: MutableSet<Int>) {
        //self check

    }

    fun KillerCageRule(id: Int, reachable: MutableSet<Int>) {
        //check whole cage so need access to whole cage

    }

}