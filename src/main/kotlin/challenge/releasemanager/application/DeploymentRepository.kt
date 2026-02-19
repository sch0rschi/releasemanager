package challenge.releasemanager.application

import challenge.releasemanager.domain.Deployment
import challenge.releasemanager.domain.Service

interface DeploymentRepository {
    fun saveDeployedServiceAndGetLatestSystemVersion(service: Service): Long
    fun findAllDeploymentsForSystemVersion(systemVersion: Long): List<Deployment>
}
