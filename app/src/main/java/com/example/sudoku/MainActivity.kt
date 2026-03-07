package com.example.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.sudoku.ui.theme.SudokuTheme
import kotlin.math.min

class MainActivity : ComponentActivity() {

    val vm by viewModels<SudokuViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuTheme {
                Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        val controls_height = (maxHeight * 0.28f).coerceIn(220.dp, 360.dp)
                        val header_padding = 16.dp
                        Column(modifier = Modifier.fillMaxSize().background(Color.LightGray)) {
                            HeaderBar(modifier = Modifier.fillMaxWidth().padding(header_padding))
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp), contentAlignment = Alignment.TopCenter) {
                                Column(Modifier.fillMaxSize()) {
                                    MechanicsStrip(Modifier.fillMaxWidth().padding(bottom = 8.dp)) //need to make this
                                    BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                        val grid_size = min(this.maxWidth, this.maxHeight)
                                        Box(Modifier.size(grid_size)) {
                                            SudokuGridUI(vm, Modifier.matchParentSize(), onCellTap = {cell_id -> vm.onAction(ActionType.GRID_CELL_SELECT, cell_id)})
                                            SudokuGridOverlay(vm, Modifier.matchParentSize())
                                        }
                                    }
                                }
                            }
                            ControlsPanel(modifier = Modifier.fillMaxWidth().height(controls_height).padding(16.dp), onAction = vm::onAction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderBar(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text("Puzzle Title", fontSize = 16.sp, lineHeight = 16.sp)
            Text("by Puzzle Creator", fontSize = 12.sp, lineHeight = 12.sp)
            Text("Mechanic1, Mechanic2, Mechanic3", fontSize = 8.sp, lineHeight = 8.sp)
        }
        Box(modifier = Modifier.background(Color.Yellow).padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text("12:00")
        }
    }
}

//@Preview
@Composable
fun MechanicsStrip(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth()) {
        Row(horizontalArrangement = spacedBy(12.dp)) {
            Text("badge1")
            Text("badge2")
            //mini badges
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.End) {
            //killer cage calculator and other badges
            Text("badge3")
            Text("badge4")
        }
    }
}

@Composable
fun KeypadGrid(modifier: Modifier = Modifier, onKey: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(9) { i ->
            val n = i + 1
            KeypadKey(
                label = n.toString(),
                selected = (n == 1), // example: highlight 1
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                onClick = { onKey(n) }
            )
        }
    }
}

@Composable
fun KeypadKey(modifier: Modifier = Modifier, selected: Boolean = false, enabled: Boolean = true,
              label: String, note: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (selected) Color(0xFFF2F2F2) else Color(0xFF4A4A4A)
    val foreground = if (selected) Color(0xFF111111) else Color(0xFFE9E9E9)
    val noteColor = if (selected) Color(0xFF2A2A2A) else Color(0xFFBDBDBD)

    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(10.dp)
    ) {
        Text(text = label, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Center)
        )

        if (note != null) {
            Text(text = note, color = noteColor, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

/*
Board lines
Mechanic graphics
Cell Coloring
 */
@Composable
fun SudokuGridUnderlay() {

}
//@Preview
@Composable
fun SudokuGridUI(vm: SudokuViewModel, modifier: Modifier = Modifier, onCellTap: (Int) -> Unit) {
    Layout(modifier = modifier, content = {
        repeat(81) { index ->
            val selected = index in vm.selected_cells
            val highlighted = index in vm.reachable_highlighted_cells
            val background = when {
                selected -> Color(0x66FFFFFF)
                highlighted -> Color(0x220000FF)
                else -> Color.Transparent
            }
            Box(modifier = Modifier
                .background(background)
                .border(1.dp, Color.Black)
                .clickable{onCellTap(index)},
                contentAlignment = Alignment.Center
            ) {
                Text("$index", color = Color.Black)
            }
        }
    }) {
        measurables, constraints ->
        val size = min(constraints.maxWidth, constraints.maxHeight)
        val cell = size / 9
        val placeables = measurables.map { measurable ->
            measurable.measure(Constraints.fixed(cell, cell))
        }
        layout(size, size) {
            var i = 0
            for (r in 0..<9) {
                for ( c in 0..<9) {
                    placeables[i++].place(x = c*cell, y = r*cell)
                }
            }
        }
    }
}

@Composable
fun SudokuGridOverlay(vm: SudokuViewModel, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cell_size = size.width / 9f

        for (id in vm.reachable_highlighted_cells) {
            val rc = vm.sudoku_grid.CellIdToCoords(id)
            drawRect(color = Color(0x2200FF00),
                topLeft = Offset(rc.c * cell_size, rc.r * cell_size),
                size = Size(cell_size, cell_size)
            )
        }

        for (id in vm.selected_cells) {
            val rc = vm.sudoku_grid.CellIdToCoords(id)
            drawRect(color = Color.White,
                topLeft = Offset(rc.c * cell_size, rc.r * cell_size),
                size = Size(cell_size, cell_size),
                style = Stroke(width = 4f)
            )
        }
    }
}

//val id = vm.sgrid.value.GetRowColFromID(index)
//Text("${vm.sgrid.value.cells[id.first][id.second].main_digit}", textAlign = TextAlign.Center)

//@Preview
@Composable
fun ControlsPanel(modifier: Modifier = Modifier, onAction: (ActionType, Int) -> Unit) {
   Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
       val tool_size = 54.dp
       Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
           KeypadKey(label = "Pause", modifier = Modifier.size(tool_size)) { onAction(ActionType.PAUSE, 0) }
           KeypadKey(label = "Undo", modifier = Modifier.size(tool_size)) { onAction(ActionType.UNDO, 0)  }
           KeypadKey(label = "Redo", modifier = Modifier.size(tool_size)) { onAction(ActionType.REDO, 0)  }
           KeypadKey(label = "Settings", modifier = Modifier.size(tool_size)) { onAction(ActionType.SETTINGS, 0)  }
           KeypadKey(label = "Help", modifier = Modifier.size(tool_size)) { onAction(ActionType.HELP, 0)  }
           KeypadKey(label = "Stamps", modifier = Modifier.size(tool_size)) { onAction(ActionType.TOGGLE_STAMPS, 0)  }
       }
       Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
           KeypadGrid(modifier = Modifier.fillMaxWidth(), onKey = {digit -> onAction(ActionType.KEYPAD_PRESS, digit)}) //add onEvent
           Row(horizontalArrangement = spacedBy(12.dp)) {
               KeypadKey(label = "Erase", modifier = Modifier.size(tool_size)) { onAction(ActionType.ERASE, 0)  }
               KeypadKey(label = "Multiselect", modifier = Modifier.size(tool_size)) { onAction(ActionType.TOGGLE_MULTISELECT, 0)  }
               KeypadKey(label = "Ortho Line", modifier = Modifier.size(tool_size)) { onAction(ActionType.TOGGLE_ORTHO_LINE_DRAW, 0)  }
               KeypadKey(label = "Color Select", modifier = Modifier.size(tool_size)) { onAction(ActionType.TOGGLE_COLOR_SELECT, 0)  }
           }
       }
   }
}

//dealing with remembered state for recompose
//setContent {
//    Column(Modifier.fillMaxSize()) {
//        val color = remember {
//            mutableStateOf(Color.Yellow)
//        }
//        ColorBox(Modifier.weight(1f).fillMaxSize()) {
//            color.value = it
//        }
//        Box(modifier = Modifier.background(color.value).weight(1f).fillMaxSize())
//    }
//}
//@Composable
//fun ColorBox(
//    modifier: Modifier = Modifier,
//    updateColor: (Color) -> Unit) {
//    Box(modifier = modifier
//        .background(Color.Red)
//        .clickable {
//            updateColor(Color(Random.nextFloat(), Random.nextFloat(), Random.nextFloat(), 1f))
//        }
//    )
//}

//Snackbar, coroutine, more states
//val snackbarHostState = remember { SnackbarHostState() }
//val textFieldState = remember { mutableStateOf("") }
//val coroutineScope = rememberCoroutineScope()
//Scaffold(
//snackbarHost = { SnackbarHost(snackbarHostState) },
//content = {innerPadding ->
//    Box(modifier = Modifier.padding(innerPadding)) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center,
//            modifier = Modifier.padding(16.dp).fillMaxSize()) {
//            TextField(
//                value = textFieldState.value,
//                label = {
//                    Text(text = "Enter your name")
//                },
//                onValueChange = {
//                    textFieldState.value = it
//                },
//                singleLine = true,
//                modifier = Modifier.fillMaxWidth()
//            )
//            Spacer(modifier = Modifier.height(16.dp))
//            Button(onClick = {
//                coroutineScope.launch {
//                    snackbarHostState.showSnackbar("Hello ${textFieldState.value}")
//                }
//            }) {
//                Text(text = "Please greet me")
//            }
//        }
//    }
//}
//)
/*

        val fontFamily = FontFamily(
            Font(R.font.inconsolata_light, FontWeight.Light),
            Font(R.font.inconsolata_black, FontWeight.Black),
            Font(R.font.inconsolata_bold, FontWeight.Bold),
            Font(R.font.inconsolata_extrabold, FontWeight.ExtraBold),
            Font(R.font.inconsolata_extralight, FontWeight.ExtraLight),
            Font(R.font.inconsolata_medium, FontWeight.Medium),
            Font(R.font.inconsolata_regular, FontWeight.Normal),
            Font(R.font.inconsolata_semibold, FontWeight.SemiBold)
        )
 */
