package challenge.releasemanager.infrastructure.api

import challenge.releasemanager.api.DeploymentApi
import challenge.releasemanager.application.DeploymentService
import challenge.releasemanager.model.ServiceApiModel
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
internal class DeploymentController(
    private val deploymentService: DeploymentService,
    private val serviceMapper: ServiceMapper
) : DeploymentApi {

    override fun reportDeploymentOfService(serviceApiModel: ServiceApiModel): ResponseEntity<Long> {
        val newSystemVersion =
            deploymentService.registerDeployedServiceAndGetLatestSystemVersion(serviceMapper.toDomain(serviceApiModel))
        return ResponseEntity.ok(newSystemVersion)
    }

    override fun getServicesWithVersionBySystemVersion(systemVersion: Long): ResponseEntity<List<ServiceApiModel>> {
        val serviceDtosForSystemVersion = deploymentService.getServicesWithVersionForSystemVersion(systemVersion)
        val serviceApiModelsForSystemVersion =
            serviceDtosForSystemVersion.sortedBy { it.name }.map(serviceMapper::toApi)
        return ResponseEntity.ok(serviceApiModelsForSystemVersion)
    }
}
