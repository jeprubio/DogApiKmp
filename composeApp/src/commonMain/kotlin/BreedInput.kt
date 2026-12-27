import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.delay

internal const val DEBOUNCE_TIME = 1_000L

@Composable
fun BreedInput(
    text: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText by remember { mutableStateOf(TextFieldValue(text)) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    OutlinedTextField(
        value = inputText,
        onValueChange = { inputText = it },
        label = { Text("Enter a breed") },
        modifier = modifier,
    )
    LaunchedEffect(inputText) {
        delay(DEBOUNCE_TIME)
        currentOnValueChange(inputText.text)
    }
}
