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
            CurrencyDTO currencyDTO = new CurrencyDTO(
                    currency.getId(),
                    currency.getCode(),
                    currency.getFullName(),
                    currency.getSign());
            currencyDTOs.add(currencyDTO);
        }

        return currencyDTOs;
    }

    public CurrencyDTO getByCode(String code) {
        var currency = currencyDAO.findByCode(code)
                .orElseThrow(() -> new CurrencyNotFoundException("Валюта " + code + " не найдена"));

        return new CurrencyDTO(
                currency.getId(),
                currency.getCode(),
                currency.getFullName(),
                currency.getSign());
    }

    public CurrencyDTO create(String code, String name, String sign) {
        Currency currency = new Currency();
        currency.setFullName(name);
        currency.setCode(code);
        currency.setSign(sign);
        currency = currencyDAO.save(currency);
        return new CurrencyDTO(
                currency.getId(),
                currency.getCode(),
                currency.getFullName(),
                currency.getSign());
    }
}
