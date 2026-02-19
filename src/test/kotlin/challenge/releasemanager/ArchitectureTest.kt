import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.library.Architectures
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition

@AnalyzeClasses(packages = ["challenge.releasemanager"])
class ArchitectureTest {

    @ArchTest
    val onionArchitecture: ArchRule =
        Architectures.layeredArchitecture()
            .consideringOnlyDependenciesInLayers()

            .layer("Domain").definedBy("..domain..")
            .layer("Application").definedBy("..application..")
            .layer("Infrastructure").definedBy("..infrastructure..")

            .whereLayer("Domain").mayNotAccessAnyLayer()
            .whereLayer("Application").mayOnlyAccessLayers("Domain")
            .whereLayer("Infrastructure").mayOnlyAccessLayers("Application", "Domain")

    @ArchTest
    val infrastructurePackagesMustBeIndependent: ArchRule =
        SlicesRuleDefinition
            .slices()
            .matching("..infrastructure.(*)..")
            .should().notDependOnEachOther()

}
