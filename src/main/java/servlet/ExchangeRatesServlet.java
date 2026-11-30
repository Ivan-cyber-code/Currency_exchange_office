package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.CurrencyNotFoundException;
import exeption.ExchangeRatesNotFoundExсeption;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import model.ExchangeRates;
import service.CurrencyService;
import service.ExchangeRatesService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private final CurrencyService currencyService = new CurrencyService();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRates> exchangeRatesList = exchangeRatesService.getAllExchangeRates();
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), exchangeRatesList);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String baseCurrencyCode = req.getParameter("baseCurrencyCode");
        String targetCurrencyCode = req.getParameter("targetCurrencyCode");
        String rateString = req.getParameter("rate");

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, rateString) || isCyrrenciesValidCode(baseCurrencyCode, targetCurrencyCode) || isRateNegative(new BigDecimal(rateString))) {
            ResponseUtils.sendError(resp, mapper, 400, "Error: One or more fields are invalid for creating exchangeRates");
            return;
        }

        try {
            Currency baseCurrency = currencyService.getCurrencyCode(baseCurrencyCode);
            Currency targetCurrency = currencyService.getCurrencyCode(targetCurrencyCode);
        } catch (CurrencyNotFoundException e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: one or both currenciws do not exist in the database");
            return;
        }

        try {
            exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
            ResponseUtils.sendError(resp, mapper, 409, "error: exchangeRates already exists");
        } catch (ExchangeRatesNotFoundExсeption e) {
            ExchangeRates newExchangeRates = exchangeRatesService.insertExchangeRates(baseCurrencyCode, targetCurrencyCode, new BigDecimal(rateString));
            mapper.writeValue(resp.getWriter(), newExchangeRates);
            ResponseUtils.sendError(resp, mapper, 200, "exchangeRates inserted successfully");
        }
    }

     boolean isRateNegative(BigDecimal bigDecimal) {
        return bigDecimal.compareTo(BigDecimal.ZERO) <= 0;
    }

     boolean isCyrrenciesValidCode(String baseCyrrencyCode, String targetCyrrencyCode) {
        return baseCyrrencyCode.equalsIgnoreCase(targetCyrrencyCode);
    }
}
