package cl.duoc.vitairos.data.remote

import retrofit2.http.GET


interface ExternalQuoteApi {
    @GET("api/random")
    suspend fun getRandomQuote(): List<QuoteDto>
}
