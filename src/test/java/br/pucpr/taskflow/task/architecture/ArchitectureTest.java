package br.pucpr.taskflow.task.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Testes de arquitetura do Task Service.
 *
 * <p>As regras protegem a organização em Clean Architecture e Vertical Slice. O domínio
 * deve permanecer livre de frameworks, enquanto detalhes como MongoDB, Service Bus,
 * Quarkus e Jackson ficam restritos às camadas externas.</p>
 */
@AnalyzeClasses(
        packages = "br.pucpr.taskflow.task",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    @ArchTest
    static final ArchRule layered = layeredArchitecture()
            .consideringAllDependencies()
            .withOptionalLayers(true)
            .layer("Api").definedBy("..api..")
            .layer("Application").definedBy("..application..")
            .layer("Domain").definedBy("..domain..")
            .layer("Infrastructure").definedBy("..infrastructure..")
            .whereLayer("Api").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Api", "Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Api", "Application", "Infrastructure")
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule domainPure = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "jakarta.ws.rs..",
                    "io.quarkus..",
                    "io.smallrye..",
                    "com.azure..",
                    "io.quarkus.mongodb..",
                    "jakarta.persistence..",
                    "com.fasterxml.jackson.."
            );

    @ArchTest
    static final ArchRule slicesIndependent = slices()
            .matching("..application.features.(*)..")
            .should()
            .notDependOnEachOther();

    @ArchTest
    static final ArchRule noCycles = slices()
            .matching("br.pucpr.taskflow.task.(*)..")
            .should()
            .beFreeOfCycles();

    @ArchTest
    static final ArchRule resources = classes()
            .that()
            .resideInAPackage("..api..")
            .and()
            .haveSimpleNameEndingWith("Resource")
            .should()
            .bePublic();

    @ArchTest
    static final ArchRule handlers = classes()
            .that()
            .haveSimpleNameEndingWith("Handler")
            .should()
            .resideInAPackage("..application..");

    @ArchTest
    static final ArchRule repositoriesAreInterfacesInDomain = classes()
            .that()
            .resideInAPackage("..domain..")
            .and()
            .haveSimpleNameEndingWith("Repository")
            .should()
            .beInterfaces();
}