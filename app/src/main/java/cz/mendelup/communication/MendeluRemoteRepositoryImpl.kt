package cz.mendelup.communication

import cz.mendelup.model.FacilityListResponse
import cz.mendelup.model.MenuResponse
import cz.mendelup.model.NewsResponse
import cz.mendelup.model.WarningsResponse
import javax.inject.Inject

class MendeluRemoteRepositoryImpl @Inject constructor(private val api: MendeluAPI) :
    IMendeluRemoteRepository {

    override suspend fun getFacilities(): CommunicationResult<FacilityListResponse> {
        return processResponse {
            api.getFacilities()
        }
    }

    override suspend fun getMenu(id: Int): CommunicationResult<MenuResponse> {
        return processResponse {
            api.getMenu(id)
        }
    }

    override suspend fun getNews(): CommunicationResult<NewsResponse> {
        return processResponse {
            api.getNews()
        }
    }

    override suspend fun getWarnings(): CommunicationResult<WarningsResponse> {
        return processResponse {
            api.getWarnings()
        }
    }
}
