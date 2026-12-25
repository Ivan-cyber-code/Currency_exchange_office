package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.CurrencyNotFoundException;
import exeption.ExchangeNotFoundException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import model.Exchange;
import service.CurrencyService;
import service.ExchangeService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    private final ExchangeRatesServlet exchangeRatesServlet = new ExchangeRatesServlet();
    private final ObjectMapper mapper = new ObjectMapper();
    private final CurrencyService currencyService = new CurrencyService();
    private final ExchangeService exchangeService = new ExchangeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String baseCurrencyCode = req.getParameter("from");
        String targetCurrencyCode = req.getParameter("to");
        String amountString = req.getParameter("amount");

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, amountString) || !exchangeRatesServlet.isCurrenciesValidCode(baseCurrencyCode, targetCurrencyCode) || !exchangeRatesServlet.isRateValid(amountString)) {
            ResponseUtils.sendError(resp, mapper, 400, "error: invalid body request");
            return;
        }
        Currency baseCurrency;
        Currency targetCurrency;
        BigDecimal amount = new BigDecimal(amountString);

        try {
            baseCurrency=currencyService.getCurrencyCode(baseCurrencyCode);
            targetCurrency=currencyService.getCurrencyCode(targetCurrencyCode);
        } catch (CurrencyNotFoundException e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: currencies not found");
            return;
        }
        Exchange exchange = null;
        try {
            exchange = exchangeService.getExchange(baseCurrency,targetCurrency,amount);
        } catch (ExchangeNotFoundException e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: exchange not found");
        }
        resp.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(resp.getWriter(), exchange);

    }
}
