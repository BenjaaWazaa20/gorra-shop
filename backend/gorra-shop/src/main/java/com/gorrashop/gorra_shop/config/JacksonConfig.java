
package com.gorrashop.gorra_shop.config;

import org.bson.types.ObjectId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

@Configuration
public class JacksonConfig {

    @Bean
    public JacksonModule objectIdModule() {

        SimpleModule module = new SimpleModule();

        module.addSerializer(
            ObjectId.class,
            ToStringSerializer.instance
        );

        return module;
    }
}
