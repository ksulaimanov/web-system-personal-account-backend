# API Contract: Смена Email (Settings)

**Версия:** 1.1  
**Дата:** 2026-03-30  
**Scope:** Только спецификация контракта и правил. Реализация сервиса/контроллера/UI не входит.

---

## Общие правила

### Авторизация
Оба endpoint'а требуют валидную сессию. Сессия передаётся автоматически через HttpOnly cookie:

```
Cookie: SESSION_ID=<session_id>
```

Cookie устанавливается сервером при логине (`httpOnly=true`, `sameSite=Lax`, `path=/`).  
Отсутствие или невалидная сессия → `401 unauthorized`.

### Формат error-response (единый для всех ошибок)

```json
{
  "error": "error_code",
  "message": "Human-readable description"
}
```

### Формат успешного response

```json
{}
```

---

## Endpoint 1 — Инициация смены email

### `POST /api/auth/change-email/init`

Шаг 1 из 2. Re-auth пользователя по текущему паролю + запрос на смену email.  
После успеха backend отправляет OTP на `newEmail`.

#### Request

```json
{
  "currentPassword": "string",
  "newEmail": "user@example.com"
}
```

| Поле              | Тип    | Обязательное | Валидация                        |
|-------------------|--------|:------------:|----------------------------------|
| `currentPassword` | string | ✅           | Непустая строка                  |
| `newEmail`        | string | ✅           | Валидный email-формат (RFC 5322) |

#### Response — Success `200`

```json
{}
```

#### Response — Ошибки

| HTTP | `error`               | Условие                                              |
|------|-----------------------|------------------------------------------------------|
| 401  | `unauthorized`        | Сессия отсутствует / невалидна / истекла             |
| 401  | `unauthorized`        | `currentPassword` не совпадает с текущим паролем     |
| 400  | `validation_error`    | `currentPassword` пустой или отсутствует             |
| 400  | `validation_error`    | `newEmail` невалидный формат или отсутствует         |
| 400  | `email_already_used`  | `newEmail` уже зарегистрирован в системе             |

> **Правило 401 для пароля:** неверный пароль возвращает `401 unauthorized` (не `400`), чтобы не раскрывать существование аккаунта.

##### Примеры error-response

```json
// 401 — неверный пароль
{
  "error": "unauthorized",
  "message": "Invalid credentials"
}

// 400 — невалидный email
{
  "error": "validation_error",
  "message": "newEmail must be a valid email address"
}

// 400 — email занят
{
  "error": "email_already_used",
  "message": "This email address is already in use"
}
```

---

## Endpoint 2 — Подтверждение OTP

### `POST /api/auth/change-email/confirm`

Шаг 2 из 2. Подтверждение смены email по OTP, отправленному на `newEmail`.  
После успеха email пользователя обновляется.

#### Request

```json
{
  "newEmail": "user@example.com",
  "otp": "123456"
}
```

| Поле       | Тип    | Обязательное | Валидация                        |
|------------|--------|:------------:|----------------------------------|
| `newEmail` | string | ✅           | Валидный email-формат (RFC 5322) |
| `otp`      | string | ✅           | Непустая строка, 6 цифр          |

#### Response — Success `200`

```json
{}
```

#### Response — Ошибки

| HTTP | `error`              | Условие                                              |
|------|----------------------|------------------------------------------------------|
| 401  | `unauthorized`       | Сессия отсутствует / невалидна / истекла             |
| 400  | `validation_error`   | `newEmail` невалидный формат или отсутствует         |
| 400  | `validation_error`   | `otp` пустой, отсутствует или не 6 цифр              |
| 400  | `invalid_otp`        | OTP не совпадает                                     |
| 400  | `otp_expired`        | OTP истёк по времени                                 |
| 400  | `too_many_attempts`  | Превышено количество попыток ввода OTP               |

##### Примеры error-response

```json
// 400 — неверный OTP
{
  "error": "invalid_otp",
  "message": "The OTP code is incorrect"
}

// 400 — OTP истёк
{
  "error": "otp_expired",
  "message": "The OTP code has expired"
}

// 400 — слишком много попыток
{
  "error": "too_many_attempts",
  "message": "Too many failed attempts. Please restart the process"
}
```

---

## Flow-диаграмма

```
Client                          Backend
  |                                |
  |-- POST /change-email/init ---->|
  |   {currentPassword, newEmail}  |
  |                                |-- verify SESSION_ID (Redis)
  |                                |-- verify password
  |                                |-- check email not taken
  |                                |-- send OTP to newEmail
  |<-- 200 {} --------------------|
  |                                |
  |-- POST /change-email/confirm ->|
  |   {newEmail, otp}              |
  |                                |-- verify SESSION_ID (Redis)
  |                                |-- validate OTP
  |                                |-- update email
  |<-- 200 {} --------------------|
```

---

## Зафиксированные решения

| Вопрос                         | Решение                          |
|--------------------------------|----------------------------------|
| Email уже занят                | `400` + `email_already_used`     |
| Успешный response              | `200` + `{}`                     |
| Формат ошибки                  | `{"error": "code", "message": "..."}` |
| Авторизация                    | Session cookie `SESSION_ID` (httpOnly, Redis) |
| Неверный пароль                | `401 unauthorized`               |
| Размещение endpoint'ов         | `/api/auth/`                     |
