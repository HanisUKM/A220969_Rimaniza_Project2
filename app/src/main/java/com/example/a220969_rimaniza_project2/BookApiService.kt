
package com.example.a220969_rimaniza_project2

import com.google.gson.JsonElement
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Data models
data class BookResponse(
    val docs: List<Book> = emptyList()
)

data class Book(
    val key: String? = null,
    val cover_i: Int? = null,
    val title: String? = null,
    val author_name: List<String>? = null,
    val first_publish_year: Int? = null
)

data class BookWork(
    val description: JsonElement? = null
)

// API service
interface BookApiService {

    @GET("works/{id}.json")
    suspend fun work(
        @Path("id") id: String
    ): BookWork

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): BookResponse
}

// Retrofit instance
object RetrofitInstance {

    val api: BookApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BookApiService::class.java)
    }
}

// Book repository
class BookRepository {

    suspend fun search(query: String) =
        RetrofitInstance.api.search(query).docs
}
