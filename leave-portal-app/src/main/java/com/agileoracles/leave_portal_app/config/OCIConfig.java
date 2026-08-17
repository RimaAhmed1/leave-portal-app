package com.agileoracles.leave_portal_app.config;

import com.oracle.bmc.ConfigFileReader;

import com.oracle.bmc.auth.AuthenticationDetailsProvider;
import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;

import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.ObjectStorageClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class OCIConfig {

    @Value("${oci.config-file}")
    private String configFile;

    @Value("${oci.profile:DEFAULT}")
    private String profile;

    @Bean
    public ObjectStorage objectStorage()
            throws IOException {

        ConfigFileReader.ConfigFile config =
                ConfigFileReader.parse(
                        configFile,
                        profile
                );

        AuthenticationDetailsProvider provider =
                new ConfigFileAuthenticationDetailsProvider(
                        config
                );

        return ObjectStorageClient
                .builder()
                .build(provider);
    }
}