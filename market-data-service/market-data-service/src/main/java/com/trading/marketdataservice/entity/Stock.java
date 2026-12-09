package com.trading.marketdataservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.math.BigDecimal;

@Entity
@Table(name = "stocks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    @Id// this is id field for the stock entity, which serves as the primary key in the database table. It uniquely identifies each stock record and is used for efficient retrieval and management of stock data.
    @Column(nullable = false, unique = true)
    private String symbol;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false, precision = 15, scale = 2) //precision = 15, scale = 2 specifies the total number of digits (precision) and the number of digits to the right of the decimal point (scale) for the initialPrice field. This ensures that the price is stored with appropriate precision and scale in the database, allowing for accurate representation of stock prices.
    private BigDecimal initialPrice;

    @Column(nullable = false)
    private String exchange; // NSE, NASDAQ

    @Column(nullable = false)
    private String currency; // INR, USD, GBP

    private boolean active = true;
}