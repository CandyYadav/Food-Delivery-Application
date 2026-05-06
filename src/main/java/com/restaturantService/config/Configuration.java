package com.restaturantService.config;

import com.restaturantService.dto.OrderRequest;
import com.restaturantService.entity.Order;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class Configuration {
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
