package cc.osmannyildiz.triviaslop.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cc.osmannyildiz.triviaslop.model.Question
import cc.osmannyildiz.triviaslop.model.TriviaCategory
import cc.osmannyildiz.triviaslop.viewmodel.GameStage
import cc.osmannyildiz.triviaslop.viewmodel.TriviaUiState

@Composable
fun TriviaApp(
    state: TriviaUiState,
    onRetryCategories: () -> Unit,
    onCategorySelected: (TriviaCategory) -> Unit,
    onAnswerSelected: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    onBackToCategories: () -> Unit,
) {
    val bgTransition = rememberInfiniteTransition(label = "bg")
    val bgRotation by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bgRotation",
    )

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFF3D00), Color(0xFFFF1744), Color(0xFF651FFF))
                    )
                )
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = 0.25f)
                    .rotate(bgRotation)
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFFFF00),
                                Color(0xFF00E5FF),
                                Color(0xFF76FF03),
                                Color(0xFFFFFF00),
                            )
                        )
                    )
            )

            when {
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage,
                    onRetry = onRetryCategories,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                )

                state.isLoadingCategories || state.isLoadingGame -> LoadingView(
                    modifier = Modifier.fillMaxSize(),
                )

                state.stage == GameStage.CategorySelection -> CategorySelectionView(
                    categories = state.categories,
                    onCategorySelected = onCategorySelected,
                    modifier = Modifier.fillMaxSize(),
                )

                state.stage == GameStage.InGame -> QuestionView(
                    question = state.questions[state.currentQuestionIndex],
                    questionIndex = state.currentQuestionIndex,
                    totalQuestions = state.questions.size,
                    timeLeftSeconds = state.timeLeftSeconds,
                    selectedAnswerIndex = state.selectedAnswerIndex,
                    isAnswerRevealed = state.isAnswerRevealed,
                    onAnswerSelected = onAnswerSelected,
                    modifier = Modifier.fillMaxSize(),
                )

                else -> ResultsView(
                    correctAnswers = state.correctAnswers,
                    wrongAnswers = state.wrongAnswers,
                    unansweredAnswers = state.unansweredAnswers,
                    totalTimeSpentSeconds = state.totalTimeSpentSeconds,
                    totalQuestions = state.questions.size,
                    onPlayAgain = onPlayAgain,
                    onBackToCategories = onBackToCategories,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun CategorySelectionView(
    categories: List<TriviaCategory>,
    onCategorySelected: (TriviaCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "TRIVIASLOP",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BrainRotTagline(text = "LOCK IN AND FARM DOPAMINE")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pick a category and it instantly goes turbo: 10 questions, 10 second clock.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
            )
        }

        items(categories) { category ->
            Button(
                onClick = { onCategorySelected(category) },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E5FF),
                    contentColor = Color(0xFF101010),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFFFF00), RoundedCornerShape(20.dp)),
            ) {
                Text(
                    text = "GO ${category.name.uppercase()}",
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun QuestionView(
    question: Question,
    questionIndex: Int,
    totalQuestions: Int,
    timeLeftSeconds: Int,
    selectedAnswerIndex: Int?,
    isAnswerRevealed: Boolean,
    onAnswerSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timerTransition = rememberInfiniteTransition(label = "timerPulse")
    val timerScale by timerTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "timerScale",
    )

    Column(
        modifier = modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ROUND ${questionIndex + 1} / $totalQuestions",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
            BrainRotTagline(text = if (timeLeftSeconds <= 3) "PANIC MODE" else "NO CAP TIMER")
            Text(
                text = "$timeLeftSeconds s",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.graphicsLayer(
                    scaleX = if (timeLeftSeconds <= 3) timerScale else 1f,
                    scaleY = if (timeLeftSeconds <= 3) timerScale else 1f,
                ),
            )
        }

        LinearProgressIndicator(
            progress = { timeLeftSeconds / 10f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = Color(0xFFFFEA00),
            trackColor = Color(0x66FFFFFF),
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = question.text,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF101010),
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.Bold,
            )
        }

        question.answers.forEachIndexed { index, answer ->
            val optionColor = when {
                !isAnswerRevealed -> Color(0xFFFFD740)
                index == question.correctIndex -> Color(0xFF00E676)
                selectedAnswerIndex == index -> Color(0xFFFF5252)
                else -> Color.White
            }

            Button(
                onClick = { onAnswerSelected(index) },
                enabled = !isAnswerRevealed,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = optionColor,
                    contentColor = Color(0xFF111111),
                    disabledContainerColor = optionColor,
                    disabledContentColor = Color(0xFF111111),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 6.dp),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ResultsView(
    correctAnswers: Int,
    wrongAnswers: Int,
    unansweredAnswers: Int,
    totalTimeSpentSeconds: Int,
    totalQuestions: Int,
    onPlayAgain: () -> Unit,
    onBackToCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scorePercent = if (totalQuestions == 0) 0 else (correctAnswers * 100) / totalQuestions
    val verdict = when {
        scorePercent >= 90 -> "ABSOLUTE CINEMA"
        scorePercent >= 70 -> "LOCKED IN"
        scorePercent >= 40 -> "MILD CHAOS"
        else -> "BRAIN LAG"
    }

    Column(
        modifier = modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "RUN COMPLETE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF111111),
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                StatRow(label = "Verdict", value = verdict)
                StatRow(label = "Score", value = "$scorePercent%")
                StatRow(label = "Correct", value = correctAnswers.toString())
                StatRow(label = "Wrong", value = wrongAnswers.toString())
                StatRow(label = "Unanswered", value = unansweredAnswers.toString())
                StatRow(label = "Time", value = formatElapsedTime(totalTimeSpentSeconds))
                StatRow(label = "Total", value = totalQuestions.toString())
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPlayAgain,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00E676),
                contentColor = Color(0xFF101010),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "RUN IT BACK",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBackToCategories,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD740),
                contentColor = Color(0xFF101010),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "NEW CHAOS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Text(
                text = message,
                color = Color(0xFFB00020),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFEA00),
                contentColor = Color(0xFF101010),
            ),
        ) {
            Text(text = "Retry")
        }
    }
}

@Composable
private fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cooking brain rot...",
                    color = Color(0xFF111111),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = "...")
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF343434),
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF111111),
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun BrainRotTagline(text: String) {
    AssistChip(
        onClick = {},
        label = {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = Color(0xFFFFFF00),
            labelColor = Color(0xFF101010),
        ),
    )
}

private fun formatElapsedTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
