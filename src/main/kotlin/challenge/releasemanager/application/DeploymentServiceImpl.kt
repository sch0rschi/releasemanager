package challenge.releasemanager.application

import challenge.releasemanager.domain.Service
import jakarta.transaction.Transactional

@org.springframework.stereotype.Service
internal class DeploymentServiceImpl(
    private val deploymentRepository: DeploymentRepository
) : DeploymentService {

    @Transactional
    override fun registerDeployedServiceAndGetLatestSystemVersion(service: Service): Long {
        return deploymentRepository.saveDeployedServiceAndGetLatestSystemVersion(service)
    }

    @Transactional
    override fun getServicesWithVersionForSystemVersion(systemVersion: Long): List<Service> {
        val deploymentsForSystemVersion = deploymentRepository.findAllDeploymentsForSystemVersion(systemVersion)
        return deploymentsForSystemVersion.map { deployment -> deployment.service }
    }
}
