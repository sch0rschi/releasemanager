package challenge.releasemanager.infrastructure.persistence

import challenge.releasemanager.domain.Deployment
import challenge.releasemanager.domain.Service
import challenge.releasemanager.jooq.tables.references.DEPLOYMENTS
import org.jooq.DSLContext
import org.jooq.impl.DSL.coalesce
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.inline
import org.jooq.impl.DSL.max
import org.jooq.impl.DSL.name
import org.jooq.impl.DSL.select
import org.jooq.impl.DSL.selectOne
import org.springframework.stereotype.Repository

private const val SYSTEM_VERSION = "sv"

@Repository
internal class DeploymentJooqRepository(
    private val dsl: DSLContext,
    private val deploymentMapper: DeploymentMapper,
) {

    fun saveDeployedServiceAndGetLatestSystemVersion(service: Service): Long {

        val latestSystemVersionForService = select(max(DEPLOYMENTS.SYSTEM_VERSION))
            .from(DEPLOYMENTS)
            .where(DEPLOYMENTS.SERVICE_NAME.eq(service.name))

        val isCurrentlyDeployedAtThisVersion = selectOne().from(DEPLOYMENTS).where(
            DEPLOYMENTS.SERVICE_NAME.eq(service.name),
            DEPLOYMENTS.SERVICE_VERSION.eq(service.version),
            DEPLOYMENTS.SYSTEM_VERSION.eq(latestSystemVersionForService)
        )

        val latestSystemVersionCase = name("latestSystemVersion").`as`(
            select(max(DEPLOYMENTS.SYSTEM_VERSION).`as`(SYSTEM_VERSION))
                .from(DEPLOYMENTS)
                .whereExists(isCurrentlyDeployedAtThisVersion)
        )

        val newlyDeployedSystemVersionCase = name("deployedSystemVersion").`as`(
                dsl.insertInto(DEPLOYMENTS)
                    .columns(DEPLOYMENTS.SERVICE_NAME, DEPLOYMENTS.SERVICE_VERSION)
                    .select(
                        select(
                            inline(service.name),
                            inline(service.version)
                        ).whereNotExists(isCurrentlyDeployedAtThisVersion)
                    ).returningResult(DEPLOYMENTS.SYSTEM_VERSION.`as`(SYSTEM_VERSION))
            )

        return dsl.with(latestSystemVersionCase).with(newlyDeployedSystemVersionCase).select(
            coalesce(
                field(
                    select(latestSystemVersionCase.field(SYSTEM_VERSION, Long::class.java))
                        .from(latestSystemVersionCase)
                ),
                field(
                    select(newlyDeployedSystemVersionCase.field(SYSTEM_VERSION, Long::class.java))
                        .from(newlyDeployedSystemVersionCase)
                )
            )
        ).fetchSingle().value1()
    }

    fun findAllDeploymentsForSystemVersion(systemVersion: Long): List<Deployment> {
        val latestPerServiceUpTo = select(max(DEPLOYMENTS.SYSTEM_VERSION)).from(DEPLOYMENTS)
            .where(DEPLOYMENTS.SYSTEM_VERSION.le(systemVersion)).groupBy(DEPLOYMENTS.SERVICE_NAME)

        return dsl.selectFrom(DEPLOYMENTS).where(
            DEPLOYMENTS.SYSTEM_VERSION.`in`(latestPerServiceUpTo)
        ).fetch().map(deploymentMapper::toDomain)
    }

}
