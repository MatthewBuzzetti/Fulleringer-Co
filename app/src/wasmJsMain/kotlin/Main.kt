import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.kotlinkeep.core.ui.GameTheme
import com.example.kotlinkeep.feature.navigation.AppRoot

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "game") {
        GameTheme {
            AppRoot()
        }
    }
}
