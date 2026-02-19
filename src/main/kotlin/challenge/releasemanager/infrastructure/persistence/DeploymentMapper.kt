package challenge.releasemanager.infrastructure.persistence

import challenge.releasemanager.domain.Deployment
import challenge.releasemanager.jooq.tables.records.DeploymentsRecord
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper
internal abstract class DeploymentMapper {

    @Mapping(target = "service.name", source = "serviceName")
    @Mapping(target = "service.version", source = "serviceVersion")
    abstract fun toDomain(record: DeploymentsRecord): Deployment
}