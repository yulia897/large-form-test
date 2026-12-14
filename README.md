# Первый автотест — Large Form

UI-автотет формы https://the-internet.herokuapp.com/large_form (Java 21, Selenium, JUnit 5, Maven Wrapper).

## Запуск

Требуется только JDK 21 и Google Chrome. Maven и chromedriver скачиваются автоматически.

```
mvnw.cmd test
```

Первый запуск скачает Maven и зависимости, это может занять несколько минут.

## Передача email/пароля

Логин и пароль не зашиты в код — передаются параметрами при старте:

```
mvnw.cmd test -Dform.email=my@mail.com -Dform.password=MySecret123
```

Для проверки совпадения пароля и подтверждения можно дополнительно передать `-Dform.password.confirm=MySecret123` (или переменную `FORM_PASSWORD_CONFIRM`) — при несовпадении тест упадёт. По умолчанию подтверждение считается равным паролю.

или через переменные окружения `FORM_EMAIL` и `FORM_PASSWORD`. Если параметры не переданы, генерируются случайные значения.

## Дополнительно

- `-Dheadless=true` — запуск браузера в headless-режиме.
- `-Dbase.url=<url>` — переопределение адреса SUT.
- Логи пишутся одновременно в консоль и в файл `logs/test.log`.
