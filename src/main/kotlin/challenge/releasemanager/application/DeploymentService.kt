package challenge.releasemanager.application

import challenge.releasemanager.domain.Service

interface DeploymentService {
    fun registerDeployedServiceAndGetLatestSystemVersion(service: Service): Long
    fun getServicesWithVersionForSystemVersion(systemVersion: Long): List<Service>
}
