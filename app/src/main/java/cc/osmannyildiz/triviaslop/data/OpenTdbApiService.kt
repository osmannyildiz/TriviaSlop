package cc.osmannyildiz.triviaslop.data

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenTdbApiService {
    @GET("api_category.php")
    suspend fun getCategories(): OpenTdbCategoryResponse

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int = 10,
        @Query("category") categoryId: Int,
        @Query("type") type: String = "multiple",
        @Query("difficulty") difficulty: String? = null,
    ): OpenTdbQuestionResponse
}

data class OpenTdbCategoryResponse(
    val trivia_categories: List<OpenTdbCategoryItem>,
)

data class OpenTdbCategoryItem(
    val id: Int,
    val name: String,
)

data class OpenTdbQuestionResponse(
    val response_code: Int,
    val results: List<OpenTdbQuestionItem>,
)

data class OpenTdbQuestionItem(
    val question: String,
    val correct_answer: String,
    val incorrect_answers: List<String>,
)
