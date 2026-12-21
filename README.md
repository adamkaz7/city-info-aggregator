# City Info Aggregator

Aplikacja zwraca dane o mieście, pogodę na trzy dni, opis z Wikipedii i kurs waluty względem PLN. Projekt używa Javy 21, Spring Boot i OpenFeign.

## Jak działa

Gateway przyjmuje nazwę miasta i wysyła zapytania do trzech serwisów.

- **City Service** wyszukuje miasto w Nominatim i zwraca jego współrzędne oraz kod kraju.
- **Weather Service** pobiera pogodę z Open-Meteo na podstawie współrzędnych.
- **Info Service** pobiera opis z polskiej Wikipedii i kurs waluty z Frankfurtera.

Gateway łączy wyniki w jedną odpowiedź JSON z polami `city`, `weather`, `info` i `meta`. Używane API nie wymagają kluczy.

Aplikacja wykorzystuje Retry, Circuit Breaker oraz Fallback do obsługi problemów z dostępnością usług.

## Uruchomienie

Z katalogu głównego projektu wykonaj:

```bash
docker compose up --build
```

## Przykładowe zapytania

```http
GET http://localhost:8081/api/cities/Łódź
```

```http
GET http://localhost:8081/api/cities/Paris?units=imperial
```

Parametr `units` jest opcjonalny i przyjmuje wartości `metric` (domyślnie) lub `imperial`.

## Odpowiedzi

- `200 OK` – pełne informacje o mieście, `meta.degraded = false`.
- `206 Partial Content` – częściowa odpowiedź w przypadku niedostępności części danych, `meta.degraded = true`.
- `400 Bad Request` – nieprawidłowe parametry zapytania.
- `404 Not Found` – nie znaleziono miasta.