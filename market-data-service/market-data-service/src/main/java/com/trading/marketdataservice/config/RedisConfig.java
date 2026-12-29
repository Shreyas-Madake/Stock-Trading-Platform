package com.trading.marketdataservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    // Redis is an in-memory data structure store that can be used as a database, cache, and message broker. It supports various data structures such as strings, hashes, lists, sets, and more. Redis is known for its high performance and low latency, making it suitable for real-time applications. In this configuration class, we are setting up a RedisTemplate bean that allows us to interact with Redis in our Spring Boot application. The RedisTemplate is configured with a connection factory and serializers for keys and values. The key serializer is set to StringRedisSerializer, which serializes keys as strings, and the value serializer is set to GenericJackson2JsonRedisSerializer, which serializes values as JSON using the Jackson library. This configuration enables us to store and retrieve data from Redis in a structured format.
// this all is nothing but a configuration class for Redis. It defines a bean for RedisTemplate, which is used to interact with Redis. The RedisTemplate is configured with a connection factory and serializers for keys and values. The key serializer is set to StringRedisSerializer, which serializes keys as strings, and the value serializer is set to GenericJackson2JsonRedisSerializer, which serializes values as JSON using the Jackson library. This configuration allows the application to store and retrieve data from Redis in a structured format.
    @Bean // bean is nothing but a way to tell the compiler that we are providing our own implementation of a method that is already defined in the parent class or interface. In this case, we are overriding methods from the WebSocketMessageBrokerConfigurer interface to customize the WebSocket configuration for our application.
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(
                new GenericJackson2JsonRedisSerializer());

        return template;
    }

}