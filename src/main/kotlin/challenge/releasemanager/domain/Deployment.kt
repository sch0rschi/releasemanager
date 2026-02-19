package challenge.releasemanager.domain

data class Deployment(
    val systemVersion: Long,
    val service: Service
)
