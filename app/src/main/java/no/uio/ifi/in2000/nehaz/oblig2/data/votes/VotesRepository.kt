package no.uio.ifi.in2000.nehaz.oblig2.data.votes

import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.DistrictVotes

class VotesRepository(
    private val individualVotesDataSource: IndividualVotesDataSource,
    private val aggregatedVotesDataSource: AggregatedVotesDataSource
) {
    suspend fun getAllVotes(): List<DistrictVotes> {
        val individualVotes = individualVotesDataSource.getVotes()
        val aggregatedVotes = aggregatedVotesDataSource.getVotes()
        return individualVotes + aggregatedVotes
    }

    suspend fun getVotesByDistrict(district: District): List<DistrictVotes> {
        return when (district) {
            District.DISTRICT_1, District.DISTRICT_2 ->
                individualVotesDataSource.getVotes().filter {it.district == district}
            District.DISTRICT_3 -> aggregatedVotesDataSource.getVotes()
        }
    }
}

