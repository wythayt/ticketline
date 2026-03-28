package ticketline.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class MediaConfig implements WebMvcConfigurer {

    @Value("${storage.media.base-path:./storage/media}")
    private String mediaBasePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Path.of(mediaBasePath).toAbsolutePath().normalize();

        registry.addResourceHandler("/media/**")
            .addResourceLocations(
                "file:" + dir + "/",
                "classpath:/static/media/"
            );
    }
}
