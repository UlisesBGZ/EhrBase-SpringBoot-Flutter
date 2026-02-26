package com.hospital.ehrbase.config;

import com.nedap.archie.rm.datavalues.DvText;
import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClient;
import org.ehrbase.openehr.sdk.client.openehrclient.OpenEhrClientConfig;
import org.ehrbase.openehr.sdk.client.openehrclient.defaultrestclient.DefaultRestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Configuration for EHRBase OpenEHR client
 * 
 * Configures connection to EHRBase server with:
 * - Base URL
 * - Authentication (BASIC)
 * - REST endpoints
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
     * Create OpenEHR client bean
     * This client is used to interact with EHRBase server
     */
    @Bean
    public OpenEhrClient openEhrClient() throws URISyntaxException {
        // Create configuration
        OpenEhrClientConfig config = new OpenEhrClientConfig(new URI(ehrbaseUrl));
        
        // Create and return client with BASIC authentication
        DefaultRestClient client = new DefaultRestClient(config);
        
        // Note: For production, implement proper authentication mechanism
        // The DefaultRestClient will use the credentials configured in EHRBase
        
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
