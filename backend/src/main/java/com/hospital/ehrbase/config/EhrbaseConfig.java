package com.hospital.ehrbase.config;

import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClient;
import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClientConfig;
import org.ehrbase.openehr.sdk.client.openehrclient.defaultrestclient.DefaultRestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Configuration for EHRBase REST client
 * 
 * Configures connection to EHRBase server with:
 * - Base URL
 * - RestTemplate for direct REST API calls
 * - OpenEhrClient for compositions (SDK)
 * 
 * @author Ulises BGZ
 */
@Configuration
public class EhrbaseConfig {

    @Value("${ehrbase.url}")
    private String ehrbaseUrl;

    @Value("${ehrbase.auth.username}")
    private String username;

    @Value("${ehrbase.auth.password}")
    private String password;

    /**
     * Create RestTemplate bean for making direct REST API calls to EHRBase
     * Used for EHR creation to have full control over request format
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    /**
     * Create OpenEHR client bean (for composition operations)
     * This client uses the SDK for complex composition handling
     */
    @Bean
    public OpenEhrClient openEhrClient() throws URISyntaxException {
        OpenEhrClientConfig config = new OpenEhrClientConfig(new URI(ehrbaseUrl));
        DefaultRestClient client = new DefaultRestClient(config);
        return client;
    }

    /**
     * Get EHRBase base URL
     */
    public String getEhrbaseUrl() {
        return ehrbaseUrl;
    }

    /**
     * Get authentication username
     */
    public String getUsername() {
        return username;
    }
}
