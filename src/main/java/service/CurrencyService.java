package service;

import dao.CurrencyDAO;
import dto.CurrencyDTO;
import exception.CurrencyNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Currency;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class CurrencyService {
    private final CurrencyDAO currencyDAO;

    public List<CurrencyDTO> getAll() {
        var currencies = currencyDAO.findAll();

        List<CurrencyDTO> currencyDTOs = new ArrayList<>();
        for (var currency : currencies) {
            currencyDTOs.add(CurrencyDTO.from(currency));
        }

        return currencyDTOs;
    }

    public CurrencyDTO getByCode(String code) {
        var currency = currencyDAO.findByCode(code)
                .orElseThrow(() -> new CurrencyNotFoundException("Валюта " + code + " не найдена"));

        return CurrencyDTO.from(currency);
    }

    public CurrencyDTO create(String code, String name, String sign) {
        Currency currency = new Currency(code, name, sign);
        currency = currencyDAO.save(currency);
        return CurrencyDTO.from(currency);
    }
}
