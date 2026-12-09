package com.trading.marketdataservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
// dto are for transferring data between different layers of the application. It defines the structure of the StockPrice data transfer object, which is used to encapsulate stock price information. The DTO class contains fields that represent the attributes of a stock price, along with annotations that generate boilerplate code such as getters, setters, and constructors.

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockPrice {

    private String symbol;
    private String companyName;
    private BigDecimal price;
    private BigDecimal change;
    private BigDecimal changePercent;
    private BigDecimal high;
    private BigDecimal low;
    private BigDecimal open;
    private long volume;
    private LocalDateTime timestamp;

}