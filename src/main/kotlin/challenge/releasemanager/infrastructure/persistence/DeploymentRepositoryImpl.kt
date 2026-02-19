package challenge.releasemanager.infrastructure.persistence

import challenge.releasemanager.application.DeploymentRepository
import challenge.releasemanager.application.SystemVersionNotFoundException
import challenge.releasemanager.domain.Deployment
import challenge.releasemanager.domain.Service
import org.springframework.stereotype.Repository

@Repository
internal class DeploymentRepositoryImpl(
    private val deploymentJooqRepository: DeploymentJooqRepository
) : DeploymentRepository {

    override fun saveDeployedServiceAndGetLatestSystemVersion(service: Service): Long {
        return deploymentJooqRepository.saveDeployedServiceAndGetLatestSystemVersion(service)
    }

    override fun findAllDeploymentsForSystemVersion(systemVersion: Long): List<Deployment> {
        return deploymentJooqRepository.findAllDeploymentsForSystemVersion(systemVersion)
                .ifEmpty { throw SystemVersionNotFoundException(systemVersion) }
    }

}
