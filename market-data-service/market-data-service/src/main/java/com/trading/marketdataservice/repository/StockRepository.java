package com.trading.marketdataservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockRepository<Stock> extends JpaRepository<Stock, String> {

    List<Stock> findByActiveTrue();
}
