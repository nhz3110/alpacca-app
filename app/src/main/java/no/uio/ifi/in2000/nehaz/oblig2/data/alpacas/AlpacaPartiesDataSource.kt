    package no.uio.ifi.in2000.nehaz.oblig2.data.alpacas

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.nehaz.oblig2.model.alpacas.PartyResponse
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET

private const val BASE_URL = "https://in2000-proxy.ifi.uio.no/alpacaapi/v2/"
private val retrofit = Retrofit.Builder()
    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
    .baseUrl(BASE_URL)
    .build()

interface AlpacaPartiesApiService {
    @GET("alpacaparties")
    suspend fun getParties(): PartyResponse
}

object AlpacaPartiesApi {
    val retrofitService : AlpacaPartiesApiService by lazy {
        retrofit.create(AlpacaPartiesApiService::class.java)
    }
}
