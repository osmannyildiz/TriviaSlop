package cc.osmannyildiz.triviaslop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cc.osmannyildiz.triviaslop.data.NetworkModule
import cc.osmannyildiz.triviaslop.data.OpenTdbRepository
import cc.osmannyildiz.triviaslop.model.Question
import cc.osmannyildiz.triviaslop.model.TriviaCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GameStage {
    CategorySelection,
    InGame,
    GameOver,
}

data class TriviaUiState(
    val isLoadingCategories: Boolean = false,
    val isLoadingGame: Boolean = false,
    val categories: List<TriviaCategory> = emptyList(),
    val selectedCategory: TriviaCategory? = null,
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val timeLeftSeconds: Int = 10,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val unansweredAnswers: Int = 0,
    val totalTimeSpentSeconds: Int = 0,
    val stage: GameStage = GameStage.CategorySelection,
    val errorMessage: String? = null,
)

class TriviaViewModel(
    private val repository: OpenTdbRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingCategories = true,
                    errorMessage = null,
                    stage = GameStage.CategorySelection,
                )
            }

            runCatching { repository.fetchCategories() }
                .onSuccess { categories ->
                    _uiState.update {
                        it.copy(
                            isLoadingCategories = false,
                            categories = categories,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingCategories = false,
                            errorMessage = throwable.message ?: "Failed to load categories",
                        )
                    }
                }
        }
    }

    fun startGame(category: TriviaCategory) {
        viewModelScope.launch {
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    isLoadingGame = true,
                    errorMessage = null,
                    selectedCategory = category,
                    stage = GameStage.CategorySelection,
                )
            }

            runCatching {
                repository.fetchQuestions(categoryId = category.id, amount = 10)
            }.onSuccess { questions ->
                _uiState.update {
                    it.copy(
                        isLoadingGame = false,
                        questions = questions,
                        currentQuestionIndex = 0,
                        selectedAnswerIndex = null,
                        isAnswerRevealed = false,
                        timeLeftSeconds = 10,
                        correctAnswers = 0,
                        wrongAnswers = 0,
                        unansweredAnswers = 0,
                        totalTimeSpentSeconds = 0,
                        stage = GameStage.InGame,
                    )
                }
                startQuestionTimer()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoadingGame = false,
                        errorMessage = throwable.message ?: "Failed to load questions",
                    )
                }
            }
        }
    }

    fun onAnswerSelected(answerIndex: Int) {
        val state = _uiState.value
        if (state.stage != GameStage.InGame || state.isAnswerRevealed) return

        timerJob?.cancel()
        val currentQuestion = state.questions[state.currentQuestionIndex]
        val isCorrect = answerIndex == currentQuestion.correctIndex

        _uiState.update {
            it.copy(
                selectedAnswerIndex = answerIndex,
                isAnswerRevealed = true,
                correctAnswers = it.correctAnswers + if (isCorrect) 1 else 0,
                wrongAnswers = it.wrongAnswers + if (isCorrect) 0 else 1,
            )
        }

        advanceAfterReveal()
    }

    fun restartGame() {
        val selectedCategory = _uiState.value.selectedCategory ?: return
        startGame(selectedCategory)
    }

    fun backToCategories() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                stage = GameStage.CategorySelection,
                questions = emptyList(),
                currentQuestionIndex = 0,
                selectedAnswerIndex = null,
                isAnswerRevealed = false,
                timeLeftSeconds = 10,
                correctAnswers = 0,
                wrongAnswers = 0,
                unansweredAnswers = 0,
                totalTimeSpentSeconds = 0,
                errorMessage = null,
            )
        }
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeftSeconds > 0 && !_uiState.value.isAnswerRevealed) {
                delay(1_000)
                _uiState.update { current ->
                    current.copy(
                        timeLeftSeconds = (current.timeLeftSeconds - 1).coerceAtLeast(0),
                        totalTimeSpentSeconds = current.totalTimeSpentSeconds + 1,
                    )
                }
            }

            val state = _uiState.value
            if (state.stage == GameStage.InGame && state.timeLeftSeconds == 0 && !state.isAnswerRevealed) {
                _uiState.update {
                    it.copy(
                        isAnswerRevealed = true,
                        unansweredAnswers = it.unansweredAnswers + 1,
                    )
                }
                advanceAfterReveal()
            }
        }
    }

    private fun advanceAfterReveal() {
        viewModelScope.launch {
            delay(1_000)
            val state = _uiState.value
            val isLastQuestion = state.currentQuestionIndex == state.questions.lastIndex

            if (isLastQuestion) {
                _uiState.update {
                    it.copy(
                        stage = GameStage.GameOver,
                        selectedAnswerIndex = null,
                        isAnswerRevealed = false,
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    currentQuestionIndex = it.currentQuestionIndex + 1,
                    selectedAnswerIndex = null,
                    isAnswerRevealed = false,
                    timeLeftSeconds = 10,
                )
            }

            startQuestionTimer()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = OpenTdbRepository(NetworkModule.openTdbApi)
                return TriviaViewModel(repository) as T
            }
        }
    }
}
