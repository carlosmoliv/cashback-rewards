package com.carlosoliveira.cashbackrewards.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import org.junit.jupiter.api.DisplayName;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@DisplayName("Architecture rules")
@AnalyzeClasses(
		packages = "com.carlosoliveira.cashbackrewards",
		importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

	private static final String DOMAIN = "..domain..";
	private static final String APPLICATION = "..application..";
	private static final String ADAPTER = "..adapter..";

	@ArchTest
	@DisplayName("domain does not depend on Spring")
	void domainHasNoSpringDependencies(JavaClasses classes) {
		noClasses()
				.that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat().resideInAPackage("org.springframework..")
				.allowEmptyShould(true)
				.because("the domain must be pure Java, with no framework dependencies")
				.check(classes);
	}

	@ArchTest
	@DisplayName("domain does not depend on JPA")
	void domainHasNoJpaDependencies(JavaClasses classes) {
		noClasses()
				.that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat().resideInAPackage("jakarta.persistence..")
				.allowEmptyShould(true)
				.because("JPA entities belong in adapter/out/persistence, not in the domain")
				.check(classes);
	}

	@ArchTest
	@DisplayName("dependencies flow inward: adapter -> application -> domain")
	void layersOnlyDependInward(JavaClasses classes) {
		layeredArchitecture()
				.consideringOnlyDependenciesInLayers()
				.withOptionalLayers(true)
				.layer("Adapter").definedBy(ADAPTER)
				.layer("Application").definedBy(APPLICATION)
				.layer("Domain").definedBy(DOMAIN)
				.whereLayer("Adapter").mayNotBeAccessedByAnyLayer()
				.whereLayer("Application").mayOnlyBeAccessedByLayers("Adapter")
				.whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Adapter")
				.because("dependencies flow inward: adapter -> application -> domain")
				.check(classes);
	}
}
