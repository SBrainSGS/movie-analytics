package com.sbrain.movieanalytics.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class TmdbConfig {
    Dotenv dotenv = Dotenv.load();
    private final String baseUrl =  dotenv.get("TMDB_API_URL");

    @Bean
    public RestClient tmdbRestClient(){
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
