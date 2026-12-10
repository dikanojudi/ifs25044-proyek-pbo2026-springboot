package org.delcom.ifs25044springbootcvlens.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

class WebConfigTest {

    @Test
    void registersUploadsResourceHandler(@TempDir Path dir) {
        WebConfig config = new WebConfig(new FileStorage(dir.toString()));
        ResourceHandlerRegistry registry =
                new ResourceHandlerRegistry(new GenericWebApplicationContext(), new MockServletContext());

        config.addResourceHandlers(registry);

        assertThat(registry.hasMappingForPattern("/uploads/**")).isTrue();
        assertThat(registry.hasMappingForPattern("/lain/**")).isFalse();
    }
}
