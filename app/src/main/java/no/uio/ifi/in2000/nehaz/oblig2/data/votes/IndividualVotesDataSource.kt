package no.uio.ifi.in2000.nehaz.oblig2.data.votes

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.DistrictVotes
import retrofit2.http.GET
import retrofit2.http.Path
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

interface AlpacaApiService {
    @GET("{district}")
    suspend fun getVotes(@Path("district") district: String): List<ApiVote>

    @GET("district3")
    suspend fun getAggregatedVotes(): ApiAggregatedVotesResponse

    companion object {
        fun create(): AlpacaApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl("https://in2000-proxy.ifi.uio.no/alpacaapi/v2/")
                .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
                .build()

            return retrofit.create(AlpacaApiService::class.java)
        }
    }
}

@Serializable
class ApiVote(
    @SerialName("id") val id: String
)

class IndividualVotesDataSource(private val apiService: AlpacaApiService) {
    suspend fun getVotes(): List<DistrictVotes> {
        val district1Votes = fetchAndTransformVotes("district1", District.DISTRICT_1)
        val district2Votes = fetchAndTransformVotes("district2", District.DISTRICT_2)
        return district1Votes + district2Votes
    }

    private suspend fun fetchAndTransformVotes(endpoint: String, district: District): List<DistrictVotes> {
        return try {
            val response = apiService.getVotes(endpoint)

            response.groupingBy { it.id}
                .eachCount()
                .map{(partyId, count) ->
                    DistrictVotes(
                        district = district,
                        alpacaPartyId = partyId,
                        numberOfVotesForParty = count
                    )
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
}




