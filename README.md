# BrownMilk — мобильное приложение кофейни

Приложение для заказа напитков и десертов. **Чистый Java** (без Kotlin).

## Как открыть в Android Studio
1. File → Open → папка `BrownMilk`
2. Дождитесь синхронизации Gradle
3. Run на эмуляторе / устройстве (API 26+)

## Админ
- Почта: `admin@coffee.ru`
- Пароль: `admin123`
- Секрет: `зерно`

## Структура (Java)
```
app/src/main/java/com/example/brownmilk/
  BrownMilkApp.java
  data/     — БД, Repository, Session, WeatherApi
  domain/   — Product, User, Catalog, Validator
  ui/       — Activity, ViewModel
```

Карточки товаров: картинка по центру (`fitCenter`), без обрезки.
В деталях товара картинка показывается целиком.
