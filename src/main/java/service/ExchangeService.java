package service;

import exeption.ExchangeRatesNotFoundExсeption;
import model.Currency;
import model.Exchange;
import model.ExchangeRates;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeService {
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();

    public Exchange getExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRates exchangeRates;
        Exchange exchange;
        try {
            return calculateExchangeRateScenarioA(baseCurrency,targetCurrency,amount);
        } catch (ExchangeRatesNotFoundExсeption e) {
            try {
                return calculateExchangeRateScenarioB(baseCurrency,targetCurrency,amount);
            } catch (ExchangeRatesNotFoundExсeption a) {
                return calculateExchangeRateScenarioC(baseCurrency,targetCurrency,amount);
            }
        }
    }

    private Exchange calculateExchangeRateScenarioC(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        List<ExchangeRates> exchangeRatesTargetCurrencyBaseCurrency = exchangeRatesService.getTargetCurrencyExchangeRates(baseCurrency);
        List<ExchangeRates> exchangeRatesTargetCurrencyTargetCurrency = exchangeRatesService.getTargetCurrencyExchangeRates(targetCurrency);
        List<ExchangeRates> exchangeRatesforScenarioC = exchangeRatesService.getExchangeRatesforScanarioC(exchangeRatesTargetCurrencyBaseCurrency, exchangeRatesTargetCurrencyTargetCurrency);
        return createdExchangByScanarioC(baseCurrency, targetCurrency, amount, exchangeRatesforScenarioC);
    }

    private Exchange calculateExchangeRateScenarioB(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRates exchangeRatesReverse = exchangeRatesService.getExchangeRatesByCode(targetCurrency.getCode(),baseCurrency.getCode());
        return createExchangeReverse(baseCurrency,targetCurrency,amount, exchangeRatesReverse);
    }

    private BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        return  rate.multiply(amount);
    }

    private Exchange calculateExchangeRateScenarioA(Currency baseCurrency, Currency targetCurrency, BigDecimal amount) {
        ExchangeRates exchangeRates = exchangeRatesService.getExchangeRatesByCode(baseCurrency.getCode(), targetCurrency.getCode());
        return createExchange(baseCurrency,targetCurrency,amount, exchangeRates);
    }

    private Exchange createExchange(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRates exchangeRates) {
        return new Exchange(baseCurrency, targetCurrency, exchangeRates.getRate(), amount, convert(amount, exchangeRates.getRate()));
    }

    private Exchange createExchangeReverse(Currency baseCurrency, Currency targetCurrency, BigDecimal amount, ExchangeRates exchangeRates) {
        return new Exchange(baseCurrency, targetCurrency, BigDecimal.ONE.divide(exchangeRates.getRate()), amount, convert(amount, exchangeRates.getRate()));
    }
}
