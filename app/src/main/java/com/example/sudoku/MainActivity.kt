package com.example.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sudoku.ui.theme.SudokuTheme

class MainActivity : ComponentActivity() {

    var vm = SudokuViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val vm by viewModels<SudokuViewModel>()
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
        setContent {
            SudokuTheme {
                Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.fillMaxSize().background(Color.LightGray).padding(innerPadding)) {
                        Row(modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Box(modifier = Modifier.weight(1.5f).background(Color.Red), contentAlignment = Alignment.TopStart) {
                                Column() {
                                    Text("Puzzle Title", fontSize = 16.sp, lineHeight = 16.sp)
                                    Text("by Puzzle Creator", fontSize = 12.sp, lineHeight = 12.sp)
                                    Text("Mechanic1, Mechanic2, Mechanic3", fontSize = 8.sp, lineHeight = 8.sp)
                                }
                            }
                            Box(modifier = Modifier.background(Color.Yellow).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                                Text("12:00")
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().height(25.dp)) {
                            Box(modifier = Modifier.weight(1.5f).background(Color.Blue), contentAlignment = Alignment.CenterStart) {
                                Row() {
                                    Text("M1")
                                    Text("M2")
                                    Text("M3")
                                    Text("M4")
                                }
                            }
                            Box(modifier = Modifier.background(Color.Green), contentAlignment = Alignment.CenterEnd) {
                                Text("KillerCage")
                            }
                        }
                        BoxWithConstraints(modifier = Modifier.fillMaxSize().align(Alignment.CenterHorizontally).background(Color.DarkGray)) {
                            Column(modifier = Modifier.width(this.maxWidth*0.95f).background(Color.Magenta).align(Alignment.TopCenter)) {
                                Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color.Black)) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(9),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(81) { index ->
                                            Box(
                                                modifier = Modifier.aspectRatio(1f)
                                                    .background(Color.LightGray)
                                                    .border(1.dp, Color.Black).fillMaxWidth(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val id = vm.sgrid.value.GetRowColFromID(index)
                                                Text("${vm.sgrid.value.cells[id.first][id.second].main_digit}", textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(25.dp))
                                KeypadGrid {  }
                                /*
                            Box(
                                modifier = Modifier.fillMaxWidth().weight(1f).background(Color.Cyan).align(Alignment.End)
                            ) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(6),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(24) { index ->
                                        Box(
                                            modifier = Modifier.aspectRatio(1f)
                                                .background(Color.LightGray)
                                                .border(1.dp, Color.Black).fillMaxWidth(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${index}", textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                                }
                                 */
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeypadKey(modifier: Modifier = Modifier, selected: Boolean = false, enabled: Boolean = true, label: String, note: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (selected) Color(0xFFF2F2F2) else Color(0xFF4A4A4A)
    val foreground = if (selected) Color(0xFF111111) else Color(0xFFE9E9E9)
    val noteColor = if (selected) Color(0xFF2A2A2A) else Color(0xFFBDBDBD)

    Box(
        modifier = modifier
            .aspectRatio(1f)                // <- makes it a square
            .clip(shape)
            .background(background)
            .then(
                if (enabled) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(10.dp)
    ) {
        Text(
            text = label,
            color = foreground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Center)
        )

        if (note != null) {
            Text(
                text = note,
                color = noteColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun KeypadGrid(
    modifier: Modifier = Modifier,
    onKey: (Int) -> Unit = {}
) {
    // 3x3 like the picture (1..9)
    LazyVerticalGrid(
        columns = GridCells.Fixed(6),
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(24) { i ->
            val n = i + 1
            KeypadKey(
                label = n.toString(),
                selected = (n == 1), // example: highlight 1
                modifier = Modifier.size(40.dp),
                onClick = { onKey(n) }
            )
        }
    }
}

@Composable
fun SudokuGridUI(grid: SudokuGrid) {
    val thick = 2.dp
    val thin = 1.dp

    Column() {
        for (r in 0 until 9) {
            Row {
                for (c in 0 until 9) {
                    val cell_id = grid.GetCellID(r, c)
                    val top = if (r == 0 || r % 3 == 0) thick else thin
                    val left = if (c == 0 || c % 3 == 0) thick else thin
                    val bottom = if (r == 8) thick else 0.dp
                    val right = if (c == 8) thick else 0.dp
                }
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
