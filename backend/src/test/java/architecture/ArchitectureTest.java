package architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;


@AnalyzeClasses(packages = "es.udc.paproject.backend",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String BASE = "es.udc.paproject.backend";

    @ArchTest
    static final ArchRule arquitecturaEnCapas = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Controllers").definedBy(BASE + ".rest.controllers..")
            .layer("Dtos").definedBy(BASE + ".rest.dtos..")
            .layer("RestCommon").definedBy(BASE + ".rest.common..")
            .layer("Services").definedBy(BASE + ".model.services..")
            .layer("Entities").definedBy(BASE + ".model.entities..")
            .layer("Exceptions").definedBy(BASE + ".model.exceptions..")
            .whereLayer("Controllers").mayNotBeAccessedByAnyLayer()
            .whereLayer("Dtos").mayOnlyBeAccessedByLayers("Controllers")
            .whereLayer("Services").mayOnlyBeAccessedByLayers("Controllers", "RestCommon")
            .whereLayer("Entities").mayOnlyBeAccessedByLayers("Services", "Controllers", "Dtos")
            .whereLayer("Exceptions").mayOnlyBeAccessedByLayers(
                    "Services", "Controllers", "RestCommon", "Entities");

    @ArchTest
    static final ArchRule modeloNoDependeDeRest = noClasses()
            .that().resideInAPackage(BASE + ".model..")
            .should().dependOnClassesThat().resideInAPackage(BASE + ".rest..");

    @ArchTest
    static final ArchRule controllersNoAccedenADaos = noClasses()
            .that().resideInAPackage(BASE + ".rest..")
            .should().dependOnClassesThat().areAssignableTo(Repository.class);

    @ArchTest
    static final ArchRule restDependeDeInterfacesDeServicio = noClasses()
            .that().resideInAPackage(BASE + ".rest..")
            .should().dependOnClassesThat().areAnnotatedWith(Service.class);

    @ArchTest
    static final ArchRule sinCiclosEntrePaquetes = slices()
            .matching(BASE + ".(*).(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule controllersEnSuPaquete = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().resideInAPackage(BASE + ".rest.controllers..");

    @ArchTest
    static final ArchRule controllersTerminanEnController = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().haveSimpleNameEndingWith("Controller");

    @ArchTest
    static final ArchRule serviciosEnSuPaquete = classes()
            .that().areAnnotatedWith(Service.class)
            .should().resideInAPackage(BASE + ".model.services..");

    @ArchTest
    static final ArchRule serviciosTerminanEnImpl = classes()
            .that().areAnnotatedWith(Service.class)
            .should().haveSimpleNameEndingWith("Impl");

    @ArchTest
    static final ArchRule serviciosImplementanInterfaz = classes()
            .that().areAnnotatedWith(Service.class)
            .should().implement(com.tngtech.archunit.base.DescribedPredicate.describe(
                    "an interface of model.services",
                    (com.tngtech.archunit.core.domain.JavaClass c) ->
                            c.isInterface() && c.getPackageName().equals(BASE + ".model.services")));

    @ArchTest
    static final ArchRule daosEnPaqueteEntities = classes()
            .that().areInterfaces().and().areAssignableTo(Repository.class)
            .should().resideInAPackage(BASE + ".model.entities..");

    @ArchTest
    static final ArchRule daosTerminanEnDao = classes()
            .that().areInterfaces().and().areAssignableTo(Repository.class)
            .should().haveSimpleNameEndingWith("Dao");

    @ArchTest
    static final ArchRule excepcionesSonChecked = classes()
            .that().resideInAPackage(BASE + ".model.exceptions..")
            .should().beAssignableTo(Exception.class)
            .andShould().notBeAssignableTo(RuntimeException.class);

    @ArchTest
    static final ArchRule dtosTerminanEnDtoOConversor = classes()
            .that().resideInAPackage(BASE + ".rest.dtos..")
            .and().areTopLevelClasses()
            .should().haveSimpleNameEndingWith("Dto")
            .orShould().haveSimpleNameEndingWith("Conversor");

    /*/@ArchTest
    static final ArchRule clasesEmpiezanPorMayuscula = classes()
            .that().areTopLevelClasses()
            .should().haveNameMatching(".*\\.[A-Z][A-Za-z0-9]*");*/

    @ArchTest
    static final ArchRule sinSystemOutNiPrintStackTrace = NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    @ArchTest
    static final ArchRule sinExcepcionesGenericas = NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;

    @ArchTest
    static final ArchRule sinJavaUtilLogging = NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;
}
