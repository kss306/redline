package de.redline.backend.repository.config;

import de.redline.backend.entity.config.ConfigBundleEntity;
import de.redline.backend.entity.config.ConfigItemEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import de.redline.backend.repository.AbstractRepositoryTest;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ConfigRepositoryTest extends AbstractRepositoryTest {

    @Autowired private ConfigBundleRepository configBundleRepository;
    @Autowired private ConfigItemRepository configItemRepository;
    @Autowired private TenantRepository tenantRepository;

    private TenantEntity tenant;

    @BeforeEach
    void setUp() {
        tenant = tenantRepository.save(TenantEntity.builder()
                .name("Redline Germany GmbH").slug("redline-de").build());
    }

    @Test
    void shouldPersistConfigBundle() {
        ConfigBundleEntity bundle = ConfigBundleEntity.builder()
                .tenant(tenant)
                .bundleKey("booking.settings")
                .description("Booking configuration settings")
                .build();

        ConfigBundleEntity saved = configBundleRepository.save(bundle);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getBundleKey()).isEqualTo("booking.settings");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindBundleByTenantAndKey() {
        configBundleRepository.save(ConfigBundleEntity.builder()
                .tenant(tenant).bundleKey("vehicle.settings").build());

        assertThat(configBundleRepository.findByTenantAndBundleKey(tenant, "vehicle.settings")).isPresent();
        assertThat(configBundleRepository.findByTenantAndBundleKey(tenant, "unknown.key")).isEmpty();
    }

    @Test
    void shouldPersistConfigItem() {
        ConfigBundleEntity bundle = configBundleRepository.save(ConfigBundleEntity.builder()
                .tenant(tenant).bundleKey("booking.settings").build());

        ConfigItemEntity item = ConfigItemEntity.builder()
                .bundle(bundle)
                .tenant(tenant)
                .itemKey("max.booking.days")
                .itemValue("30")
                .dataType("INTEGER")
                .modifiedBy("admin")
                .build();

        ConfigItemEntity saved = configItemRepository.save(item);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItemKey()).isEqualTo("max.booking.days");
        assertThat(saved.getItemValue()).isEqualTo("30");
        assertThat(saved.getLastModifiedAt()).isNotNull();
    }

    @Test
    void shouldFindItemByBundleAndKey() {
        ConfigBundleEntity bundle = configBundleRepository.save(ConfigBundleEntity.builder()
                .tenant(tenant).bundleKey("station.settings").build());
        configItemRepository.save(ConfigItemEntity.builder()
                .bundle(bundle).tenant(tenant).itemKey("opening.time").itemValue("08:00").dataType("STRING").build());

        assertThat(configItemRepository.findByBundleAndItemKey(bundle, "opening.time")).isPresent();
        assertThat(configItemRepository.findByBundleAndItemKey(bundle, "unknown.key")).isEmpty();
    }

    @Test
    void shouldFindAllItemsByBundle() {
        ConfigBundleEntity bundle = configBundleRepository.save(ConfigBundleEntity.builder()
                .tenant(tenant).bundleKey("pricing.settings").build());
        configItemRepository.save(ConfigItemEntity.builder()
                .bundle(bundle).tenant(tenant).itemKey("vat.rate").itemValue("0.19").dataType("STRING").build());
        configItemRepository.save(ConfigItemEntity.builder()
                .bundle(bundle).tenant(tenant).itemKey("min.deposit").itemValue("150").dataType("INTEGER").build());

        assertThat(configItemRepository.findByBundle(bundle)).hasSize(2);
    }

    @Test
    void shouldEnforceUniqueItemKeyPerBundle() {
        ConfigBundleEntity bundle = configBundleRepository.save(ConfigBundleEntity.builder()
                .tenant(tenant).bundleKey("app.settings").build());
        configItemRepository.save(ConfigItemEntity.builder()
                .bundle(bundle).tenant(tenant).itemKey("theme").itemValue("dark").dataType("STRING").build());

        assertThatThrownBy(() -> configItemRepository.saveAndFlush(
                ConfigItemEntity.builder()
                        .bundle(bundle).tenant(tenant).itemKey("theme").itemValue("light").dataType("STRING").build()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
