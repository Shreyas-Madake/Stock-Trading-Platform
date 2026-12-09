package com.trading.marketdataservice.repository;

import com.trading.marketdataservice.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, String> {

    boolean existsBySymbol(String symbol);

    Optional<Stock> findBySymbol(String symbol);

    Stock save(Stock stock);

    Optional<Stock> findById(String stockId);
}
