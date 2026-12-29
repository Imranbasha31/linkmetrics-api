# Architecture

![ShortLink API architecture](architecture.svg)

## Request flow

1. **Client** sends a request (browser, Postman or curl).
2. **Controller** (`ShortLinkController`) receives it and validates the input DTO.
3. **Service** (`ShortLinkService`) applies the business rules: URL format,
   custom-alias availability, reserved words, expiry and click counting.
4. **Repositories** (Spring Data JPA) read and write the `short_links` and
   `click_events` tables.
5. **Base62Codec** converts the generated database ID into the short code,
   so every code is unique without collision checks.

## Layers

| Layer | Classes | Responsibility |
|---|---|---|
| Controller | `ShortLinkController`, `GlobalExceptionHandler` | HTTP endpoints, error JSON |
| DTO | `CreateLinkRequest`, `LinkResponse`, `StatsResponse` | Request/response shapes |
| Service | `ShortLinkService` | Business rules |
| Repository | `ShortLinkRepository`, `ClickEventRepository` | Database access |
| Model | `ShortLink`, `ClickEvent` | JPA entities |
| Util | `Base62Codec` | ID to short-code conversion |

Interactive version: https://gitdiagram.com/Imranbasha31/linkmetrics-api
