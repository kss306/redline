package de.redline.backend.repository.config;

import de.redline.backend.entity.config.AppConfigBundleEntity;
import de.redline.backend.entity.config.AppConfigItemEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AppConfigRepositoryTest extends AbstractRepositoryTest {

    @Autowired private AppConfigBundleRepository appConfigBundleRepository;
    @Autowired private AppConfigItemRepository appConfigItemRepository;

    @Test
    void shouldPersistAppConfigBundle() {
        AppConfigBundleEntity bundle = AppConfigBundleEntity.builder()
                .bundleKey("system.features")
                .description("System-wide feature flags")
                .build();

        AppConfigBundleEntity saved = appConfigBundleRepository.save(bundle);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getBundleKey()).isEqualTo("system.features");
    }

    @Test
    void shouldFindBundleByKey() {
        appConfigBundleRepository.save(AppConfigBundleEntity.builder()
                .bundleKey("system.limits").description("System limits").build());

        assertThat(appConfigBundleRepository.findByBundleKey("system.limits")).isPresent();
        assertThat(appConfigBundleRepository.findByBundleKey("unknown.key")).isEmpty();
    }

    @Test
    void shouldPersistAppConfigItem() {
        AppConfigBundleEntity bundle = appConfigBundleRepository.save(AppConfigBundleEntity.builder()
                .bundleKey("system.features").build());

        AppConfigItemEntity item = AppConfigItemEntity.builder()
                .bundle(bundle)
                .itemKey("max.tenants")
                .itemValue("100")
                .description("Maximum number of tenants")
                .publiclyAccessible(false)
                .build();

        AppConfigItemEntity saved = appConfigItemRepository.save(item);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItemKey()).isEqualTo("max.tenants");
        assertThat(saved.isPubliclyAccessible()).isFalse();
    }

    @Test
    void shouldFindPublicItems() {
        AppConfigBundleEntity bundle = appConfigBundleRepository.save(AppConfigBundleEntity.builder()
                .bundleKey("system.ui").build());
        appConfigItemRepository.save(AppConfigItemEntity.builder()
                .bundle(bundle).itemKey("app.version").itemValue("1.0.0")
                .publiclyAccessible(true).build());
        appConfigItemRepository.save(AppConfigItemEntity.builder()
                .bundle(bundle).itemKey("internal.secret").itemValue("s3cr3t")
                .publiclyAccessible(false).build());

        assertThat(appConfigItemRepository.findByPubliclyAccessible(true)).hasSize(1);
        assertThat(appConfigItemRepository.findByPubliclyAccessible(false)).hasSize(1);
    }

    @Test
    void shouldEnforceUniqueItemKeyPerBundle() {
        AppConfigBundleEntity bundle = appConfigBundleRepository.save(AppConfigBundleEntity.builder()
                .bundleKey("system.settings").build());
        appConfigItemRepository.save(AppConfigItemEntity.builder()
                .bundle(bundle).itemKey("timeout.seconds").itemValue("30").build());

        assertThatThrownBy(() -> appConfigItemRepository.saveAndFlush(
                AppConfigItemEntity.builder()
                        .bundle(bundle).itemKey("timeout.seconds").itemValue("60").build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
