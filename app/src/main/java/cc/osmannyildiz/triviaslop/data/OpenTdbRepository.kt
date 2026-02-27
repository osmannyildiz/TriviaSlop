package cc.osmannyildiz.triviaslop.data

import android.text.Html
import cc.osmannyildiz.triviaslop.model.Question
import cc.osmannyildiz.triviaslop.model.TriviaCategory

class OpenTdbRepository(
    private val apiService: OpenTdbApiService,
) {
    suspend fun fetchCategories(): List<TriviaCategory> {
        return apiService.getCategories().trivia_categories.map {
            TriviaCategory(id = it.id, name = decodeText(it.name))
        }
    }

    suspend fun fetchQuestions(categoryId: Int, amount: Int = 10): List<Question> {
        val easyResponse = apiService.getQuestions(
            amount = amount,
            categoryId = categoryId,
            difficulty = "easy",
        )
        val response = if (easyResponse.response_code == 0 && easyResponse.results.size == amount) {
            easyResponse
        } else {
            apiService.getQuestions(amount = amount, categoryId = categoryId)
        }

        if (response.response_code != 0) {
            throw IllegalStateException("OpenTDB returned error code ${response.response_code}")
        }

        return response.results.mapIndexed { index, question ->
            val decodedCorrect = decodeText(question.correct_answer)
            val decodedAnswers = (question.incorrect_answers + question.correct_answer)
                .map(::decodeText)
                .shuffled()

            Question(
                id = index,
                text = decodeText(question.question),
                answers = decodedAnswers,
                correctIndex = decodedAnswers.indexOf(decodedCorrect),
            )
        }
    }

    private fun decodeText(raw: String): String {
        return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
    }
}
