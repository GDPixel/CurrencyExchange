package org.example.dao;

import org.example.exception.DatabaseException;
import org.example.exception.ExchangeRateAlreadyExistException;
import org.example.model.Currency;
import org.example.model.ExchangeRate;
import org.example.util.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRateDao {

    private static final String SAVE_SQL = """
            INSERT INTO exchange_rates (base_currency_id, target_currency_id, rate)
            VALUES (?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE exchange_rates
            SET base_currency_id = ?,
                target_currency_id = ?,
                rate = ?
            WHERE id = ?
            """;

    private static final String BASE_SELECT_SQL = """
            SELECT
                er.id AS er_id,
                er.rate AS er_rate,
                bc.id AS base_id,
                bc.code AS base_code,
                bc.full_name AS base_name,
                bc.sign AS base_sign,
                tc.id AS target_id,
                tc.code AS target_code,
                tc.full_name AS target_name,
                tc.sign AS target_sign
            FROM exchange_rates er
            JOIN currencies bc ON er.base_currency_id = bc.id
            JOIN currencies tc ON er.target_currency_id = tc.id
            """;

    private static final String FIND_ALL_SQL = BASE_SELECT_SQL;

    private static final String FIND_BY_BASE_AND_TARGET_IDS = BASE_SELECT_SQL + """
            WHERE base_id = ? AND target_id = ?
            """;

    private static final String FIND_BY_CODE_PAIR = BASE_SELECT_SQL + """
            WHERE base_code = ? AND target_code = ?
            """;

    //TODO: дублирование нужно куда-то вынести константы из ДАО
    private static final int SQLITE_CONSTRAINT_UNIQUE = 2067;
    private static final String UNIQUE_CONSTRAINT_MESSAGE = "UNIQUE";

    public List<ExchangeRate> findAll() {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        try (var connection = DataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(FIND_ALL_SQL);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                exchangeRates.add(builtExchangeRate(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
        return exchangeRates;
    }

    public Optional<ExchangeRate> findByBaseAndTargetIds(Long baseCurrencyId, Long targetCurrencyId) {
        try (var connection = DataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_BASE_AND_TARGET_IDS);
            preparedStatement.setLong(1, baseCurrencyId);
            preparedStatement.setLong(2, targetCurrencyId);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(builtExchangeRate(resultSet));
            } else {
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public Optional<ExchangeRate> findByCodePair(String baseCurrencyCode, String targetCurrencyCode) {
        try (var connection = DataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_CODE_PAIR);
            preparedStatement.setString(1, baseCurrencyCode);
            preparedStatement.setString(2, targetCurrencyCode);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(builtExchangeRate(resultSet));
            } else {
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public ExchangeRate save(ExchangeRate exchangeRate) {
        try (var connection = DataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(SAVE_SQL, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setLong(1, exchangeRate.getBaseCurrency().getId());
            preparedStatement.setLong(2, exchangeRate.getTargetCurrency().getId());
            preparedStatement.setBigDecimal(3, exchangeRate.getRate());
            preparedStatement.executeUpdate();

            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            if (generatedKeys.next()) {
                exchangeRate.setId(generatedKeys.getLong(1));
            }

            return exchangeRate;

        } catch (SQLException e) {
            if (e.getErrorCode() == SQLITE_CONSTRAINT_UNIQUE || e.getMessage().contains(UNIQUE_CONSTRAINT_MESSAGE)) {
                throw new ExchangeRateAlreadyExistException("Валютная пара с таким кодом уже существует");
            } else {
                throw new DatabaseException(e);
            }
        }
    }

    public void update(ExchangeRate exchangeRate) {
        try (var connection = DataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_SQL);
            preparedStatement.setLong(1, exchangeRate.getBaseCurrency().getId());
            preparedStatement.setLong(2, exchangeRate.getTargetCurrency().getId());
            preparedStatement.setBigDecimal(3, exchangeRate.getRate());
            preparedStatement.setLong(4, exchangeRate.getId());

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private ExchangeRate builtExchangeRate(ResultSet resultSet) throws SQLException {
        Currency baseCurrency = new Currency(
                resultSet.getLong("base_id"),
                resultSet.getString("base_code"),
                resultSet.getString("base_name"),
                resultSet.getString("base_sign")
        );

        Currency targetCurrency = new Currency(
                resultSet.getLong("target_id"),
                resultSet.getString("target_code"),
                resultSet.getString("target_name"),
                resultSet.getString("target_sign")
        );

        return new ExchangeRate(
                resultSet.getLong("er_id"),
                baseCurrency,
                targetCurrency,
                resultSet.getBigDecimal("er_rate")
        );
    }
}
