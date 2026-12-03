package de.redline.backend.config;

import java.net.http.HttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class AiServiceConfig {

  @Bean
  public RestClient aiServiceRestClient(@Value("${ai.service.base-url}") String baseUrl) {

    // javas HttpClient versucht standardmäßig HTTP/2 Upgrade (h2c) auf plain HTTP
    // Uvicorn unterstützt kein h2c der Upgrade wird abgelehnt und der Request-Body geht verloren
    // Deshalb explizit HTTP/1.1 für die interne Kommunikation erzwingen

    var httpClient = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .build();
    return RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(new JdkClientHttpRequestFactory(httpClient))
        .build();
  }
}
