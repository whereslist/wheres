# Plan: Craigslist Redesign + Marketplace Backend Fields

## Scope

### New enums
- `DeliveryType`: PICKUP | DELIVERY | BOTH
- `ServiceMode`: REMOTE | ON_SITE | BOTH  ← replaces `boolean isRemote` everywhere

---

## Backend — Product (additive only, no breaking changes)

**New fields on `ProductEntity` + `Product` domain:**
- `Instant updatedAt` — set to `createdAt` on create, `Instant.now()` on every update
- `long viewCount` default 0 — incremented via dedicated endpoint
- `boolean negotiable` default false
- `DeliveryType deliveryType` nullable

**Files to change:**
1. `DeliveryType.java` — new enum
2. `ProductEntity.java` — add 4 fields
3. `Product.java` — add 4 fields + update constructor
4. `ProductResponseDTO.java` — add 4 fields
5. `ProductPresenter.java` — populate in `toResponseDTO()`
6. `CreateProductRequestDTO.java` — add `negotiable`, `deliveryType`
7. `UpdateProductRequestDTO.java` — add `negotiable`, `deliveryType`
8. `CreateProductUseCase.java` — set `updatedAt = createdAt`
9. `UpdateProductUseCase.java` — set `updatedAt = Instant.now()`
10. `ProductController.java` — add `POST /public/products/{slug}/view` (increments viewCount, returns void)

---

## Backend — Service (BREAKING: isRemote → ServiceMode)

**Fields changed/added on `ServiceEntity` + `Service` domain:**
- Remove `boolean isRemote`
- Add `ServiceMode mode` (REMOTE | ON_SITE | BOTH)
- Add `Instant updatedAt`
- Add `Integer experienceYears` nullable
- Add `Integer sessionDurationMinutes` nullable
- Add `boolean negotiable` default false

**Files to change:**
1. `ServiceMode.java` — new enum
2. `ServiceEntity.java` — remove `isRemote`, add 5 new fields
3. `Service.java` — same, update constructor
4. `ServiceResponseDTO.java` — remove `isRemote`, add 5 fields
5. `ServicePresenter.java` — populate new fields, replace `isRemote()`
6. `CreateServiceRequestDTO.java` — remove `isRemote`, add `mode` + new fields
7. `UpdateServiceRequestDTO.java` — same
8. `CreateServiceUseCase.java` — `dto.isRemote()` → `dto.mode()`
9. `UpdateServiceUseCase.java` — `dto.isRemote()` → `dto.mode()`, add `updatedAt`
10. `ServiceDocument.java` — remove `isRemote`, add `String mode`
11. `ServiceDocumentMapper.java` — update field
12. `ServiceSearchProvider.java` — read `"mode"` instead of `"remote"`
13. `DevServiceInitializer.java` — replace `isRemote` params with `ServiceMode`

**Search pipeline (3 files):**
14. `SearchResult.java` — rename `Boolean isRemote` → `String serviceMode`
15. `GeneralResponseDTO.java` (search) — same rename
16. `SearchPresenter.java` — update service factory call

---

## Frontend

**Models:**
- `service.model.ts` — add `ServiceMode`, remove `isRemote`, add new fields
- `product.model.ts` — add `DeliveryType`, `viewCount`, `negotiable`, `deliveryType`, `updatedAt`

**API:**
- `product.service.ts` — add `incrementView(slug: string): Observable<void>`

**Service forms (isRemote → mode):**
- `service-create.component.ts` — field `isRemote` toggle (2 opts) → `mode` toggle (3 opts: REMOTE/ON_SITE/BOTH)
- `service-edit.component.ts` — same

**Search card:**
- `service-search-card.component.ts/html` — `result.isRemote` → `result.serviceMode`

**Detail pages — Craigslist redesign:**
- `product-detail.component.ts` — call `incrementView()` on init + expose new fields
- `product-detail.component.html` — full rewrite (Craigslist layout)
- `product-detail.component.css` — full rewrite
- `service-detail.component.ts` — adapt to new `mode` field
- `service-detail.component.html` — full rewrite (Craigslist layout)
- `service-detail.component.css` — full rewrite

**i18n:**
- `en.json` + `pt.json` — add keys for `deliveryType.*`, `service.mode.*`, `product.views`, `product.negotiable`, etc.

---

## Craigslist layout spec

### Product detail
```
← Back   [SOLD]

Guitar Vintage                          R$ 1.200
─────────────────────────────────────────────────
📍 Crystal Cove, CA    •    👁 132 views    •    📅 15 jan 2025

[photos, max 50% width]    Condição: Usado
                           Entrega: Retirada / Envio
                           Negociável: Sim
                           Publicado por: @fred

─────────────────────────────────────────────────
Descrição
[text]

─────────────────────────────────────────────────
Contato
[phone]  [email]  [view seller →]
```
Key: price is LARGE and prominent. Layout grid: photos left, structured facts right. Separator lines between sections. No material cards, no rounded corners on sections.

### Service detail
```
← Back   [PAUSED]

Acoustic Guitar Lessons                 R$ 120/hora
─────────────────────────────────────────────────
📍 Greenwich Village, NY   •   5 anos exp.   •   60 min/sessão

[photos]    Modalidade: Presencial e Online
            Negociável: Sim

─────────────────────────────────────────────────
Sobre o serviço
[text]

─────────────────────────────────────────────────
Prestador
[@aliasName]

─────────────────────────────────────────────────
Contato
[phone]  [email]  [view provider →]
```

---

## Execution order
1. New enums (DeliveryType, ServiceMode)
2. Backend Product fields + endpoint
3. Backend Service fields (breaking migration)
4. Backend Search pipeline update
5. Frontend models
6. Frontend forms (service-create, service-edit)
7. Frontend search card
8. Frontend detail pages (Craigslist redesign)
9. i18n
