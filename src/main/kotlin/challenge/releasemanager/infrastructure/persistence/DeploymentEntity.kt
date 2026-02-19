package challenge.releasemanager.infrastructure.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.NotBlank

@Entity
@Table(name = "deployments")
internal class DeploymentEntity private constructor(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val systemVersion: Long? = null,

    @NotBlank
    val serviceName: String,

    @Column(nullable = false)
    val serviceVersion: Long

) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DeploymentEntity

        return systemVersion == other.systemVersion
    }

    override fun hashCode(): Int {
        return systemVersion?.hashCode() ?: 0
    }

}
