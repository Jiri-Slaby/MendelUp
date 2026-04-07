package cz.mendelup.communication

import cz.mendelup.model.FacilityListResponse
import cz.mendelup.model.MenuResponse
import cz.mendelup.model.NewsResponse
import cz.mendelup.model.WarningsResponse

interface IMendeluRemoteRepository : IBaseRemoteRepository {
    suspend fun getFacilities(): CommunicationResult<FacilityListResponse>
    suspend fun getMenu(id: Int): CommunicationResult<MenuResponse>
    suspend fun getNews(): CommunicationResult<NewsResponse>
    suspend fun getWarnings(): CommunicationResult<WarningsResponse>
}
