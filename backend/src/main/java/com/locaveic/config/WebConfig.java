package com.locaveic.config;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import com.locaveic.security.AuthInterceptor;

import lombok.RequiredArgsConstructor;

/**
 * Configuração web:
 * 1) autenticação em /api/**;
 * 2) o mesmo contêiner serve a API e o frontend compilado (classpath:/static), com fallback para
 *    index.html nas rotas do React Router;
 * 3) CORS apenas para o servidor de desenvolvimento do Vite.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/health");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String caminho, Resource local) throws IOException {
                        if (caminho.startsWith("api/")) {
                            return null; // rotas da API inexistentes não devem devolver o index.html
                        }
                        Resource pedido = local.createRelative(caminho);
                        if (pedido.exists() && pedido.isReadable()) {
                            return pedido;
                        }
                        return new ClassPathResource("/static/index.html");
                    }
                });
    }
}
