package com.trading.marketdataservice.service;

import com.trading.marketdataservice.dto.StockPrice;
import com.trading.marketdataservice.entity.Stock;
import com.trading.marketdataservice.repository.StockRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class MarketDataService {
    // this service is for to implement the business logic of the application. It acts as an intermediary between the controller and the repository layers, handling data processing, validation, and other operations before interacting with the database or returning responses to the controller.
    private final StockRepository stockRepository;
    private final Random random = new Random();
    private final RedisTemplate<String, Object> redisTemplate; // this is used to interact with Redis, a key-value store that can be used for caching and fast data retrieval. In this service, the RedisTemplate is used to cache stock price data, allowing for quick access to the latest stock prices without having to query the database repeatedly.

    private static final String PRICE_KEY_PREFIX = "stock:price";// this is a constant that defines the prefix for the Redis keys used to store stock price data. By using a consistent prefix, it becomes easier to manage and retrieve stock price data from Redis, as all related keys will share the same prefix.
    private final KafkaTemplate<String, Object> kafkaTemplate; // this is used to send messages to Kafka topics. In this service, the KafkaTemplate is used to publish updated stock price data to a Kafka topic, allowing other services or applications to consume the data and react to changes in stock prices in real-time.
    private final SimpMessagingTemplate messagingTemplate;// this is used to send messages to WebSocket clients. In this service, the SimpMessagingTemplate is used to broadcast updated stock price data to all connected clients in real-time, allowing them to receive the latest stock prices without having to refresh their pages or make additional requests.
    private static final String PRICE_UPDATED_TOPIC = "stock.price.updated";// this is a constant that defines the topic name for broadcasting stock price updates via WebSocket. Clients can subscribe to this topic to receive real-time updates whenever stock prices change.
    /**
     * ConcurrentHashMap - for thread Safety
     */
    private final Map<String, StockPrice> stockPrices =
            new ConcurrentHashMap<>();

    /**
     * Initialize Stock prices
     *
     * @PostConstruct -> runs when context is ready
     */
    @PostConstruct
    public void initializePrices() {
        log.info("Loading stock data....");

        List<Stock> stocks = stockRepository.findByActiveTrue();

        if (stocks.isEmpty()) {
            log.warn("No active stocks found!");
            return;
        }

        stocks.forEach(stock -> {
            StockPrice stockPrice = new StockPrice();
            stockPrice.setSymbol(stock.getSymbol());
            stockPrice.setCompanyName(stock.getCompanyName());
            stockPrice.setPrice(stock.getInitialPrice());
            stockPrice.setOpen(stock.getInitialPrice());
            stockPrice.setHigh(stock.getInitialPrice());
            stockPrice.setLow(stock.getInitialPrice());
            stockPrice.setChange(BigDecimal.ZERO);
            stockPrice.setChangePercent(BigDecimal.ZERO);
            stockPrice.setVolume(0L);
            stockPrice.setTimestamp(LocalDateTime.now());

            stockPrices.put(stock.getSymbol(), stockPrice);

            log.info("Loaded Stock: {} at {}",
                    stock.getSymbol(), stock.getInitialPrice());
        });

        log.info("Initialized {} stocks",
                stockPrices.size());
    }

    /**
     * Scheduled price update - every 2 seconds
     */
    @Scheduled(fixedRateString = "${market.price-update-interval}")
    public void updatePrices() {

        if (stockPrices.isEmpty()) {
            log.warn("No stocks loaded");
            return;
        }

        stockPrices.forEach((String symbol, StockPrice currentPrice) -> {
            BigDecimal oldPrice = currentPrice.getPrice();

            // +- 0.5 price movement
            double priceMovement = (random.nextDouble() - 0.5) * 0.5;

            BigDecimal priceChange = oldPrice
                    .multiply(BigDecimal.valueOf(priceMovement / 100))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal newPrice = oldPrice
                    .add(priceChange)
                    .setScale(2, RoundingMode.HALF_UP);

            // Prevent negative price
            if (newPrice.compareTo(BigDecimal.valueOf(1)) < 0) {
                newPrice = BigDecimal.valueOf(1);
            }

            BigDecimal changeAmount = newPrice
                    .subtract(currentPrice.getOpen())
                    .setScale(1, RoundingMode.HALF_UP);

            BigDecimal changePercent = changeAmount
                    .divide(currentPrice.getOpen(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);

            // Update high/low
            BigDecimal newHigh = newPrice.compareTo(currentPrice.getHigh()) > 0
                    ? newPrice : currentPrice.getHigh();

            BigDecimal newLow = newPrice.compareTo(currentPrice.getLow()) < 0
                    ? newPrice : currentPrice.getLow();

            currentPrice.setPrice(newPrice);
            currentPrice.setChange(changeAmount);
            currentPrice.setChangePercent(changePercent);
            currentPrice.setHigh(newHigh);
            currentPrice.setLow(newLow);
            currentPrice.setTimestamp(LocalDateTime.now());

            // 1. Cache in Redis
            redisTemplate.opsForValue().set(
                    PRICE_KEY_PREFIX + symbol, currentPrice);

            // 2. Broadcast via WebSocket -> all clients
            messagingTemplate.convertAndSend(
                    "/topic/prices/" + symbol, currentPrice);

            // Publish to Kafka
            Map<String, Object> priceUpdatedEvent = new HashMap<>();
            priceUpdatedEvent.put("symbol", symbol);
            priceUpdatedEvent.put("price", newPrice);
            priceUpdatedEvent.put("timestamp",
                    LocalDateTime.now().toString());

            kafkaTemplate.send(PRICE_UPDATED_TOPIC, symbol, priceUpdatedEvent);

        });

        log.debug("Prices updated for {} stocks",
                stockPrices.size());
    }

    /**
     * Get current price from Redis
     */
    public StockPrice getPrice(String symbol) {
        Object cached = redisTemplate.opsForValue()
                .get(PRICE_KEY_PREFIX + symbol);

        if (cached != null) {
            return (StockPrice) cached;
        }

        // Fallback

        StockPrice price = stockPrices.get(
                symbol.toUpperCase());

        if (price == null) {
            throw new RuntimeException(
                    "Stock not found: " + symbol);
        }
        return price;
    }
    /**
     * Get all active stock prices
     * @return
     */
    public List<StockPrice> getAllPrices() {
        return stockPrices.values().stream().toList();
    }

    /**
     * Get all stocks
     */
    public List<Stock> getAllStocks() {
        return stockRepository.findByActiveTrue();
    }

}