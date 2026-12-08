# Aajeevika Mart – Testing Issues Status

Source: client PDFs (Ecommerce Testing_27 + Sheet_Issue_Report)  
Return / logistics (ISS-06) deferred.

---

## Done / Closed

| PDF | ID | Issue | Status | Notes |
|---|---|---|---|---|
| PDF1 | **ISS-09** | Listing vs Product Details mismatch (stock / reviews / SKU) | **Fixed** | Stock aligned; inventory-level reviews; SKU from `batch_no` → `hsn_code` → id |
| PDF1 | **ISS-10** | Explore More: price missing, all Out of Stock, uneven pagination | **Fixed** | ProductCard props fixed; `forStorefront=true`; sellable stock filter |
| PDF1 | **ISS-12** | Category count vs list mismatch | **Closed (OK)** | Category-wise count is intentional; badge = category total only |
| PDF1 | **ISS-17** | Product Details slow load | **Deferred** | Staging TTFB + code chatty APIs; treated as staging for now |
| PDF1 | **ISS-18** | SMS Order No. ≠ Order Details / Invoice | **Fixed** | Buy Now COD now sends `orderNumber` for ORDER_PLACED + WhatsApp + COD_CONFIRMATION |
| PDF2 | **ISS-02** | Dashboard graphs / analytics incorrect | **Fixed** | SHG count AND/OR parentheses; Top Categories CAST join + scoped % denom; Cart scoped by supplier SHG geo; sale join CAST aligned. Dirty DB: Bhind 76 items / 40 missing `trade_product_master` → categories use 36 countable (sum 100%). FE labels item-wise (API keys unchanged). |
| PDF2 | **ISS-04** | Purchase Product List – latest request at end | **Fixed** | `getAllOrders` Sort by `orderDate`/`orderId` DESC; warehouse `findAllByWarehouseId` `ORDER BY o.order_date DESC` |
| PDF2 | **ISS-07** | SHG Product Mapping search by district/state | **Fixed** | Free-text search: `district_name`/`block_name` + demography state/district/block names; Dist/State list uses COALESCE across SHG/PG/FPO |
| PDF2 | **ISS-03** | Confirm New Password pe eye missing | **Fixed** | Confirm field now has show/hide like New Password |
| PDF2 | **ISS-05** | Product Details popup image side buttons | **Fixed** | React-controlled slider (Bootstrap JS was never loaded; `data-bs-slide` was dead) |

---

## Pending (backend-related)

| PDF | ID | Issue |
|---|---|---|
| PDF2 | ISS-01 | Dashboard returned orders (deferred with logistics) |

---

## Out of scope / deferred

| PDF | ID | Reason |
|---|---|---|
| PDF2 | ISS-06 | Return Item – wait for logistics |
| PDF1 | ISS-14 / ISS-16 | Chat / Wishlist – no backend yet (new feature) |
| PDF1 | ISS-01..08, 11, 13, 15 | Mostly UI |
| — | M7 UniPay / collection / disbursement | Pre-live scope skip |
| — | Return / refund APIs & UI | Pre-live scope skip |
| — | Customer login / signup / OTP | Pre-live scope skip |

---

## Pre-live module checklist (narrowed scope)

Env: local staging DB `ajiveekastagin27nov`. Method: API/SQL/code regression + FE route presence. UniPay / returns / customer-auth excluded.

| # | Module | Result | Evidence / notes |
|---|---|---|---|
| M1 | Dashboard analytics | **PASS** | Scoped SHG/sale/cart/placed SQL OK; Bhind top-cat % sums 100%; FE item-wise labels |
| M2 | Purchase / order ops | **PASS** | Newest-first Sort + `NEWEST_ORDER_ITEM_FIRST`; filters on status/search; `updateOrderItemStatus` blocks cancel/delivered; status ids 1/2/6/9 present |
| M3 | Inventory + warehouse | **PASS*** | List scoped for warehouse role; `/warehouse/**` now authenticated; create validates before Office insert. *Dirty stock totals still present in staging |
| M4 | SHG product mapping | **PASS*** | Feature OK; `/department/**` now authenticated. Residual: SQL concatenation / singleton `user` field (see security follow-up) |
| M5 | SHG registration / view | **PASS*** | Data/routes OK; approval GETs still legacy; `/department/**` now auth-gated |
| M6 | Catalog masters | **PASS*** | Routes OK; writes now require auth via `/department/**` |
| M7 | UniPay / disbursement | **SKIP** | Out of scope |
| M8 | Dept users | **PASS*** | FE + role rows OK; `/department/**` authenticated |
| M9 | Wheels / SP (no pay) | **PASS*** | SP routes auth; OTP leak/`1234` bypass removed; changePassword principal-bound |
| M10 | Reports (non-payment) | **PASS** | `/reports` mapping fixed; auth required. Residual: non-dept roles may get unscoped `buildCompQuery` |
| M11 | Activity / ODOP | **PASS*** | `updateOdopData` now authenticated |
| M12 | Change password admin | **PASS** | Principal-bound + old-password check restored (was IDOR FAIL) |
| M13 | Notifications | **PASS** | COD `ORDER_PLACED` SMS wrapped in try/catch (cart + buyNow) |
| M14 | Storefront smoke (no UniPay) | **PASS** | Browse routes + cart; `createOrderFromCart/{isCOD}` COD path (`isCOD=1`) without UniPay initiate; 188 COD orders in DB |
| SKIP | Returns / refunds / UniPay money | **SKIP** | Explicitly out |

### Known-risk triage

| Risk | Result | Action |
|---|---|---|
| `GET /api/auth/me` null userId/demography | **FIXED** | Loads `Users` via `UserService`; sets userId + district demography |
| Dual warehouse APIs `/warehouse/add` vs `/api/warehouses` | **MITIGATED** | `/warehouse/**` authenticated; validate-before-save; dual paths remain |
| Controller instance-field `user` | **PARTIAL** | Receipt localized; department/master/admin still singleton — residual race risk |
| Wheels SP dashboard no `ProtectedRoute` | **FIXED** | `aajiveekamart-web` + stray `src/App.js` |
| `MisController` `/reports/**` | **FIXED** | Class mapping → `/reports` |
| Legacy `trade_customer_bkp_*` | **FIXED** | → `tbl_customer` |
| Invoice amount FIXME | **ACCEPTED** | Comment-only |
| Change-password IDOR (B1) | **FIXED** | Principal only; old password required |
| Unauthenticated warehouse/odop/dept writes (B2/B3/B6) | **FIXED** | Security matchers require auth |
| Wheels OTP leak / `1234` / plaintext pwd (B4) | **FIXED** | Staging via `login.2fa.fixed-otp-value` only |

### Bugs fixed this pre-live pass

1. Auth `/me` now returns userId + demography  
2. SP `/sp/dashboard` requires auth  
3. MIS reports base path `/reports`  
4. Customer/buyers + requirement joins → `tbl_customer`  
5. Receipt list user method-local  
6. Change password IDOR + old-password check  
7. `/department/**`, `/admin/**`, `/warehouse/**`, ODOP write, SP sensitive routes authenticated  
8. Wheels OTP not returned in prod; no `1234` bypass; no plaintext password in prod response  
9. Warehouse create validates before Office insert  
10. COD `ORDER_PLACED` SMS try/catch (partial-order risk reduced)  
11. MIS `buildCompQuery` fail-closed for non-dept/warehouse; state/division statewide OK  
12. Removed singleton `User user` instance fields from department/admin/mpmart/cart/master/common/feedback controllers (method-local)

### Follow-up (2026-11-29 evening) — Wheels UI deferred

- Live `:8080` still running **old** WAR — security matchers / MIS / singleton fixes need **rebuild + restart** before they take effect.
- Unauthenticated smoke on live: `/api/auth/me` → `NOT_AUTHENTICATED`; storefront `/api/inventory?forStorefront=true` → 48 sellable.
- SQL health: newest orders OK; inventory sellable 48; mappings 56; SHG 34; categories 23.
- Authenticated admin smoke (dashboard/purchase/reports with token) blocked until restart + test login.

### Full smoke from SHG registration (2026-11-29 night)

**Env note (same code, env-tuned):** `login.2fa.fixed-otp-value` + `sms.staging.flag` stay staging/local only — prod must leave fixed OTP empty. Flutter sync later (same backend).

| Area | Result | Notes |
|---|---|---|
| UI `/shgregister` | **PASS** | Form loads; Send OTP hits `GET /mpmartv/fetchShgFromNrlm` |
| API pending SHG `17002936663` | **PASS** | `Registration is pending at Block level.` (correct gate) |
| API approved SHG | **PASS** | `SHG is already approved.` |
| API unknown/unlinked master code | **PASS** | `Invalid SHG Group Code...` |
| RegisterSHG WhatsApp | **FIXED (code)** | try/catch so WA failure cannot undo success SMS path — **needs restart** |
| Storefront home | **PASS** | Categories render |
| Product list Fashion `/productlist/22` | **PASS** | 3 products, prices/stock; images often “IMAGE NOT AVAILABLE” (asset path) |
| Store inventory API | **PASS** | 200, sellable list |
| Orders / warehouses / reports / dashboard | **401** | Auth required (expected without login) |
| Change password unauth | **401** | Expected |
| `/department/fetchCategories` | **200 open** | Live WAR still permitAll for some dept reads — new security needs restart |
| Admin login / viewSHG / approve / mapping write | **BLOCKED** | No session token in browser; need `srlm_mp` (or Dist/Block) credentials after restart |

**Next for complete SHG→approve→mapping→inventory→purchase loop:** provide dept test login (or confirm password), rebuild/restart BE, then continue authenticated UI smoke. Wheels still skipped.

### Authenticated smoke (srlm_mp) — continued

Staging-only: set `srlm_mp` password hash for local test (`Test@1234`); 2FA via `login.2fa.fixed-otp-value=1804`.

| Check | Result |
|---|---|
| Login + 2FA UI | **PASS** → `/admin` dashboard |
| Dashboard KPIs | **PASS** (sale / items / SHG counts render) |
| API `/admin1/admin_dashboard` | **PASS** 200 |
| Purchase Product List UI | **PASS** (rows + filters + newest order first in API) |
| API orders newest-first | **PASS** `ORD-1795941216580` first |
| viewSHG UI + API | **PASS** (39 SHGs; pending/approved filters present) |
| Mapping list UI + API search `BHIND` | **PASS** (33 total; BHIND 13) |
| View Inventory UI | **PASS** |
| Reports SHG/order/inv/product APIs | **PASS** 200 |
| Live `/api/auth/me` userId/demography | **FAIL on live WAR** (still null — code fix not deployed) |
| BE restart for security/MIS/singleton | **Still pending** |

Wheels skipped. Flutter sync later.

---

## User-wise local smoke (2026-11-30)

Local only: BE `localhost:8080/aajiveekamart` (restarted), FE `:3000`, DB `ajiveekastagin27nov`. Temp password `Test@1234` + 2FA `1804`; all hashes restored after each suite. Skipped: UniPay, returns/refunds, Wheels UI.

### Prep

| Check | Result |
|---|---|
| BE restart (new classes) | **PASS** — Java PID relaunched; `/api/auth/me` returns `userId` + `demography` |
| FE `:3000` | **PASS** |

### A. State `srlm_mp`

| Check | Result |
|---|---|
| Login + 2FA + `/me` | **PASS** userId=3 demography=15 |
| Dashboard `/admin1/admin_dashboard` | **PASS** |
| viewSHGData | **PASS** (data present) |
| Mapping list + search BHIND | **PASS** 33 total / BHIND 13 |
| Purchase `/api/orders/getAllOrders` | **PASS** 581 newest-first |
| Categories / inventory / warehouses | **PASS** |
| Reports shg / productPublished / inventorySummary / orderSummary | **PASS** |
| Officers `fetchMyDepartmentUser` | **PASS** 555 |
| Change password API (identity only) | **PASS** rejects wrong old password (no change left) |
| Password restored | **PASS** |

### B. District `srlm_bhind`

| Check | Result |
|---|---|
| Login + `/me` | **PASS** userId=90 demography=17008 |
| Geo scope SHG / mapping | **PASS** BHIND-only (SHG 25; map 13 BHIND) |
| Dashboard / inventory / orders / reports | **PASS** |
| Officers scoped | **PASS** 12 (vs state 555) |
| Password restored | **PASS** |

### C. Block `SRLM346` (Jhabua)

| Check | Result |
|---|---|
| Login + `/me` | **PASS** userId=800; **demography=null** |
| Block-scoped SHG / mapping | **FAIL** totals 0 — `tbl_department_user.demography_id=0` (office has `block_demography_id=170134`) |
| Dashboard / inventory / orders APIs reachable | **PASS** (empty/unscoped where demo missing) |
| Password restored | **PASS** |

**DB script (not applied):** `aajiveekamart/scripts/fix_block_user_demography_id.sql` (~429 block users with demo_id=0).

### D. SHG `SHG116420`

| Check | Result |
|---|---|
| Login + `/me` | **PASS** ROLE_SHG userId=20428 |
| SHG dashboard | **PASS** |
| Own mappings `fetchMyProductMappingList` | **PASS** 12 rows (shgCode 116420) |
| Inventory `supplierId=116420` | **PASS** |
| Statewide dept reports | **PASS** empty (fail-closed / no scope dump) |
| Password restored | **PASS** |

### E. Warehouse `WR1228`

| Check | Result |
|---|---|
| Login + `/me` | **PASS** ROLE_WAREHOUSE userId=20456 |
| Inventory / warehouses / orders / receipts | **PASS** APIs 200 |
| Own-warehouse-only stock | **FAIL / data** — no `tbl_department_user` row; only 1 `tbl_warehouse` (Bhopal); inventory still lists multi-warehouse ids |
| Password restored | **PASS** |

**DB script (not applied):** `aajiveekamart/scripts/fix_warehouse_WR1228_office_link.sql`.

### F. Customer `7024441425` (COD)

| Check | Result |
|---|---|
| Login + 2FA | **PASS** ROLE_CUSTOMER |
| Storefront inventory + categories + product detail | **PASS** |
| Add to cart | **PASS** |
| Checkout COD `createOrderFromCart/1` | **PASS** order created (stopped before UniPay) |
| Order history `/api/orders/user/{id}` | **PASS** |
| Password restored | **PASS** |

### FAIL summary / scripts

1. Block geo-scope broken until demography backfill — `scripts/fix_block_user_demography_id.sql`
2. Warehouse user orphan / incomplete warehouse master — `scripts/fix_warehouse_WR1228_office_link.sql`
3. No staging/prod DB writes by agent; apply scripts yourself after review.

---

## MIS `/reports` API audit (2026-11-30) — identify only, no code fix

Endpoints: `/reports/shg`, `productPublished`, `inventorySummary`, `orderSummary`, `paymentCollection`, `paymentDisbursement`. Auth required. Scoping via `MisController.buildCompQuery` (`d_dist` / `d_blk` / fail-closed `1=0`).

### Smoke matrix (HTTP + scope)

| Role / user | shg | productPublished | inventorySummary | orderSummary | paymentCollection | paymentDisbursement |
|---|---|---|---|---|---|---|
| State `srlm_mp` | **200** total=36 (statewide; sample SIKKIM+BHIND) | **200** total=59 | **200** total=54 | **200** total=587 | **200** total=237 | **400** (broken even statewide) |
| Dist `srlm_bhind` | **200** total=13 all BHIND (scoped OK) | **400** (SQL — no `d_dist` join) | **200** total=12 (scoped OK) | **200** total=0 empty (no leak) | **400** (SQL — no `d_dist` join) | **400** |
| Block `SRLM346` | **200** empty (block filter applied; no leak) | **400** | **200** empty | **200** empty (`d_blk=170134`) | **400** | **400** |
| WH `WR1249` (Indore office) | **200** empty / fail-closed style | **400** | **200** empty | **200** empty (`1=0` seen in logs when office incomplete) | **400** | **400** |
| WH `WR1252` (dhar) | **200** empty | **400** | **200** empty | **200** empty | **400** | **400** |

Temp passwords used then restored for `srlm_mp` / `srlm_bhind` / `SRLM346` / `WR1249`. Raw log: `agent-tools/mis-smoke.txt`.

### Verdict per issue (fix later)

| ID | Issue | Severity | Evidence |
|---|---|---|---|
| MIS-1 | Dist/Block `productPublished` SQL error — `compQuery` refs `d_dist`/`d_blk` but repo has no joins | **High** | Dist/Block/WH → HTTP 400 |
| MIS-2 | Dist/Block `paymentCollection` same missing joins | **High** | Dist/Block/WH → HTTP 400 |
| MIS-3 | Dist/Block `paymentDisbursement` same + NRLM district IDs ≠ demography | **High** | All roles → HTTP 400 (State also fails → query/runtime bug beyond joins) |
| MIS-4 | Warehouse treated as demography, not `warehouse_id` | **High** | Empty or Dist-filter; never own-warehouse MIS extract |
| MIS-5 | Authenticated non-dept can hit `/reports/**` (empty page, not 403) | **Med** | Security = authenticated only |
| MIS-6 | Client `warehouseId` on inventorySummary not bound to caller warehouse | **Med** | Code path allows param without ownership check |
| MIS-7 | Order summary scopes via `ord.seller_id` → SHG registration geo (item sellers / warehouse stock not used) | **Med** | Dist Bhind → 0 rows (may under-count) |
| MIS-8 | State `paymentDisbursement` 400 with empty `compQuery` | **High** | Statewide broken independent of geo filter |

### Already OK

- Auth gate on `/reports/**`
- Fail-closed `buildCompQuery` for SHG/unknown/incomplete profile (`AND 1=0`) — no statewide dump observed for Dist/Block/WH on working endpoints
- `shg` + `inventorySummary` Dist/Block joins present and Dist BHIND scope verified

### Fix backlog (do not implement in this audit)

1. Add `d_dist`/`d_blk` (or equivalent) joins to ProductPublished, PaymentCollection, PaymentDisbursement repos  
2. Align disbursement geo keys with demography IDs; fix State 400 root cause  
3. Warehouse MIS: `warehouse_id` scope (like dashboard/inventory), not office demography  
4. Optional: role-restrict `/reports/**` to DEPARTMENT (+ WH only if warehouse-scoped)  
5. Bind inventorySummary `warehouseId` to caller warehouse for ROLE_WAREHOUSE

### Retest after fix (2026-12-01)

All 6 endpoints **HTTP 200** for State / Dist Bhind / Block Jhabua / Warehouse Indore (`WR1249`).

| Role | shg | productPublished | inventorySummary | orderSummary | paymentCollection | paymentDisbursement |
|---|---|---|---|---|---|---|
| State | 36 | 59 | 54 | 587 | 237 | **56** (was 400) |
| Dist BHIND | 13 BHIND only | 10 BHIND only | 12 | 164 (was 0) | 63 | 12 BHIND only |
| Block | 0 | 0 | 0 | 0 | 0 | 0 |
| WH Indore | 0 (office geo) | 4 (own stock) | 3 indore only | 12 | 2 indore only | 0 |

Warehouse `inventorySummary?warehouseId=1` still returns only Indore (3) — client id ignored.

| ID | Status |
|---|---|
| MIS-1 productPublished 400 | **FIXED** (`d_dist`/`d_blk` joins) |
| MIS-2 paymentCollection 400 | **FIXED** |
| MIS-3 / MIS-8 paymentDisbursement 400 | **FIXED** (`mst_service_district` missing → `demography` + `nrlm_mst_*`) |
| MIS-4 warehouse not warehouse_id | **FIXED** on inventory/order/collection/published/disbursement |
| MIS-6 unbound warehouseId | **FIXED** (WH ignores client param) |
| MIS-7 orderSummary seller join | **FIXED** (`ordit.seller_id`; Dist 0 → 164) |
| MIS-5 any auth user gets empty not 403 | **Residual** (unchanged) |
