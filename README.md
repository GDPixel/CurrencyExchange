# Обмен валют
Моя реализация третьего проекта из роадмапа по JAVA, [ТЗ Обмен валюты](https://zhukovsd.github.io/java-backend-learning-course/projects/currency-exchange/)

REST API приложение для просмотра курсов валют, добавления новых валютных пар и расчёта конвертации.

## Цели проекта, или что я понял
* Знакомство с MVC
* Получить понимание REST API
* Понять как строиться вебприложение более низкого уровня на Servlet
* Зачем нужны и как взаимодействуют уровни DAO, DTO, Service
* SQL - создание таблиц, индексы, базовые команды
* Уметь использовать JDBC для CRUD операций в DAO
* Научиться ловить ошибки и валидировать данные вручную


## Стек
* **Java 23** & **Jakarta Servlet API**
* **SQLite** + **JDBC** + **HikariCP**
* **Jackson**
* **Lombok**
* **Maven** & **Apache Tomcat 11+**

## Возможности и эндпоинты
* **Валюты:**
    * `GET /currencies` — список всех валют
    * `GET /currency/{code}` — информация о валюте по коду (например, `USD`)
    * `POST /currencies` — добавление новой валюты (тело запроса x-www-form-urlencoded `name`, `code`, `sign`)
* **Обменные курсы:**
    * `GET /exchangeRates` — список всех обменных курсов
    * `GET /exchangeRate/{pair}` — курс для валютной пары (например, `USDRUB`)
    * `POST /exchangeRates` — добавление нового курса (тело запроса x-www-form-urlencoded `baseCurrencyCode`, `targetCurrencyCode`, `rate`)
    * `PATCH /exchangeRate/{pair}` — обновление существующего курса (тело запроса x-www-form-urlencoded `rate`)
* **Конвертация:**
    * `GET /exchange?from=USD&to=RUB&amount=100` — расчёт обмена (поддерживает прямой, обратный и кросс-курс через `USD`)

## Как запустить
1. Клонируйте репозиторий:
   ```bash
   git clone https://github.com/GDPixel/CurrencyExchange
   ```
2. Соберите `.war` файл:
   ```bash
   mvn clean package
   ```
3. Задеплойте собранный `target/currency-exchange.war` в **Tomcat 10+** (при первом запуске таблицы и стартовые валюты создадутся автоматически). Веб-интерфейс будет доступен по корневому адресу приложения.
