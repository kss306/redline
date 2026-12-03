package de.redline.backend;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
    packages = "de.redline.backend",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

  @ArchTest
  static final ArchRule layer_dependencies_are_respected =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .withOptionalLayers(true)
          .layer("Controller").definedBy("de.redline.backend.controller..")
          .layer("Service").definedBy("de.redline.backend.service..")
          .layer("Repository").definedBy("de.redline.backend.repository..")
          .layer("Client").definedBy("de.redline.backend.client..")
          .layer("Entity").definedBy("de.redline.backend.entity..")
          .layer("DTO").definedBy("de.redline.backend.dto..")
          .layer("Mapper").definedBy("de.redline.backend.mapper..")
          .layer("Exception").definedBy("de.redline.backend.exception..")
          .layer("Config").definedBy("de.redline.backend.config..")
          .whereLayer("Controller").mayOnlyAccessLayers("Service", "DTO", "Exception")
          .whereLayer("Service").mayOnlyAccessLayers("Repository", "Client", "Mapper", "DTO", "Entity", "Exception")
          .whereLayer("Repository").mayOnlyAccessLayers("Entity")
          .whereLayer("Client").mayOnlyAccessLayers("DTO", "Exception")
          .whereLayer("Mapper").mayOnlyAccessLayers("Entity", "DTO")
          .whereLayer("Entity").mayNotAccessAnyLayer()
          .whereLayer("DTO").mayNotAccessAnyLayer()
          .whereLayer("Exception").mayNotAccessAnyLayer()
          .whereLayer("Config").mayNotAccessAnyLayer();

  @ArchTest
  static final ArchRule no_cycles =
      slices()
          .matching("de.redline.backend.(*)..")
          .should().beFreeOfCycles()
          .allowEmptyShould(true);
}
