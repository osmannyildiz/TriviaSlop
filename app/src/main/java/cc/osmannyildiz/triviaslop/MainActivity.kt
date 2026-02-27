package cc.osmannyildiz.triviaslop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.osmannyildiz.triviaslop.ui.TriviaApp
import cc.osmannyildiz.triviaslop.ui.theme.TriviaSlopTheme
import cc.osmannyildiz.triviaslop.viewmodel.TriviaViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TriviaViewModel by viewModels { TriviaViewModel.factory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TriviaSlopTheme(dynamicColor = false) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                TriviaApp(
                    state = state,
                    onRetryCategories = viewModel::loadCategories,
                    onCategorySelected = viewModel::startGame,
                    onAnswerSelected = viewModel::onAnswerSelected,
                    onPlayAgain = viewModel::restartGame,
                    onBackToCategories = viewModel::backToCategories,
                )
            }
        }
    }
}
