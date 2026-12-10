package com.skylineground.shared.config.uuid;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UuidGeneratorTest {

    private static final int UUID_VERSION_7 = 7;
    private static final int RFC_4122_VARIANT = 2;

    @Mock
    private Supplier<UUID> uuidV7Generator;

    @InjectMocks
    private UuidGenerator uuidGenerator;

    @Test
    void shouldReturnGeneratedUuid() {
        UUID expected = UUID.fromString("0193b4f0-6c2a-7d3e-8f41-2a9c5b7e1d04");

        when(uuidV7Generator.get()).thenReturn(expected);

        UUID actual = uuidGenerator.generate();

        assertThat(actual).isEqualTo(expected);
        assertThat(actual.version()).isEqualTo(UUID_VERSION_7);
        assertThat(actual.variant()).isEqualTo(RFC_4122_VARIANT);
        verify(uuidV7Generator).get();
    }
}
