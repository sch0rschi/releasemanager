package challenge.releasemanager.infrastructure.api

import challenge.releasemanager.domain.Service
import challenge.releasemanager.model.ServiceApiModel
import org.mapstruct.Mapper

@Mapper
internal abstract class ServiceMapper {

    abstract fun toDomain(apiModel: ServiceApiModel): Service

    abstract fun toApi(service: Service): ServiceApiModel
}
