# Общая структура приложения
Банковское приложение состоит из сервисов:
1. ui
2. gateway
3. accounts
4. transfer
5. cash
6. notification
7. consul
8. keycloak
## Сервисы
Ui, accounts, transfer, cash предоставляют интерфейс и апи для обработки операций.
Сервис notifications выводит сообщения об операциях в лог.
Gateway используется для обращения ui к остальным сервисам. Consul обеспечивет  service discovery и external configuration.
За аутентификацию отвечает keycloak.

## Сборка и запуск
Приложение собирается и запускется в докер контейнерах командой `docker compose up -d` из корня проекта.
Consul и keycloak импортируют конфигурации из `./configurations`. 
В keycloak созданы три пользователя - `green`, `blue` и `red` с паролями `123` для тестирования.

## Доступ к админ-панелям
Логин и пароль в keycloak и consul - `admin` - `admin`.
- Consul: http://localhost:8500/
- Keycloak: http://localhost:8880/ 