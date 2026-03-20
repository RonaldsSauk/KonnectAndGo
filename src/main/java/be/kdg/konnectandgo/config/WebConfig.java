package be.kdg.konnectandgo.config;

import be.kdg.konnectandgo.security.ProfileCompletionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ProfileCompletionInterceptor profileCompletionInterceptor;

    public WebConfig(ProfileCompletionInterceptor profileCompletionInterceptor) {
        this.profileCompletionInterceptor = profileCompletionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(profileCompletionInterceptor);
    }
}