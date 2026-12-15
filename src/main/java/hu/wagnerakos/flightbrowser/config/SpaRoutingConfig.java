package hu.wagnerakos.flightbrowser.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RequestPredicates.*;

@Configuration
public class SpaRoutingConfig {

    @Bean
    public RouterFunction<ServerResponse> spaFallback(@Value("classpath:/static/index.html") Resource indexHtml) {
        RequestPredicate spaRoute = GET("/**")
                .and(path(AppConstants.API_ROOT + "/**").negate())
                .and(accept(MediaType.TEXT_HTML))
                .and(request ->
                        // erőforrásfájlok kizárása: utolsó szegmens nem tartalmaz .-ot
                        request.uri().getPath().lastIndexOf(".") < request.uri().getPath().lastIndexOf("/")
                );

        return RouterFunctions.route()
                .resource(spaRoute, indexHtml)
                .build();
    }
}
