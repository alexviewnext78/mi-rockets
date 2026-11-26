# Launch Creation Endpoint Specification

## 1. Overview

This specification defines the first launch endpoint: creating a scheduled launch for a specific rocket. A launch has a schedule, a per-passenger price, and a minimum passenger threshold. Its maximum passenger count is determined by the selected rocket's seat capacity.

The proposed HTTP contract is `POST /launches`. The repository currently has no launch domain, launch repository, or HTTP server, so exposing this route requires selecting and adding an HTTP transport layer.

## 2. Business goal

Allow launch requests to be scheduled against eligible rockets while preventing launches whose passenger threshold exceeds the selected rocket's seat capacity. Keep price and passenger-threshold data explicit and validate the request before storing it.

## 3. User or API scenarios

### Scenario 1: Create a scheduled launch

A caller submits a rocket identifier, a future schedule, a per-passenger price, currency, and minimum passenger threshold. The service validates the rocket and request, then returns the created scheduled launch.

### Scenario 2: Reject a threshold above rocket capacity

A caller submits a minimum passenger threshold greater than the selected rocket's seat capacity. The request is rejected and no launch is stored or rocket reservation changed.

### Scenario 3: Reject an unavailable rocket

A caller selects a rocket that does not exist or is not eligible for scheduling. The endpoint returns a not-found or conflict error, respectively, and does not create a launch.

## 4. Functional requirements

### 4.1 Endpoint contract

`POST /launches`

Request body:

```json
{
  "rocketId": "R-101",
  "scheduledAt": "2030-06-15T10:00:00Z",
  "pricePerPassenger": 250.00,
  "currency": "USD",
  "minimumPassengers": 20
}
```

Successful response: `201 Created`, with the created launch representation:

```json
{
  "id": "generated-launch-id",
  "rocketId": "R-101",
  "scheduledAt": "2030-06-15T10:00:00Z",
  "status": "SCHEDULED",
  "pricePerPassenger": 250.00,
  "currency": "USD",
  "minimumPassengers": 20,
  "maximumPassengers": 40
}
```

`maximumPassengers` is derived from the rocket's configured seat capacity and is not caller-controlled.

### 4.2 Launch creation and validation

- Require `rocketId`, `scheduledAt`, `pricePerPassenger`, `currency`, and `minimumPassengers`.
- Parse and store the price using decimal arithmetic, not binary floating-point arithmetic.
- Require a positive price and a valid ISO 4217 currency code.
- Require `scheduledAt` to be a valid ISO 8601 timestamp in the future.
- Require `minimumPassengers` to be a positive integer no greater than the rocket's seat capacity.
- Require the rocket to exist and be eligible for scheduling. A newly created launch starts in `SCHEDULED` state.
- Complete all validation before persisting a launch or changing rocket assignment state.
- Do not add passenger booking, payment processing, launch updates, or launch cancellation in this endpoint's scope.

### 4.3 Rocket capacity

- Add a distinct positive integer seat-capacity attribute to the rocket domain.
- Do not treat `payloadKg` as passenger capacity; the existing rocket model only represents payload weight.
- Return the rocket's seat capacity as `maximumPassengers` for the created launch.

### 4.4 Error response

Return a consistent error representation containing a stable error code, human-readable message, and the relevant field when applicable.

- `400 Bad Request`: malformed JSON, missing fields, or invalid field format.
- `404 Not Found`: the requested rocket does not exist.
- `409 Conflict`: the rocket is not eligible for scheduling or is already reserved under the agreed scheduling policy.
- `422 Unprocessable Content`: the schedule is not in the future, price is not positive, or the minimum passenger threshold exceeds capacity.

Errors must not leave a partially persisted launch or reservation.

## 5. Validation and error conditions

| Condition | Expected result |
| --- | --- |
| Missing or malformed request field | `400 Bad Request`; identify the field |
| Rocket identifier does not exist | `404 Not Found` |
| Rocket is not operational or is unavailable | `409 Conflict` |
| Schedule is invalid or not in the future | `422 Unprocessable Content` |
| Price is zero, negative, or currency is invalid | `422 Unprocessable Content` |
| Minimum passengers is less than one | `422 Unprocessable Content` |
| Minimum passengers exceeds rocket seat capacity | `422 Unprocessable Content`; do not persist |

## 6. Acceptance criteria

1. A valid request creates one scheduled launch and returns `201 Created` with its identifier and derived maximum passenger count.
2. The launch references the requested existing rocket.
3. Seat capacity is a separate rocket attribute and is never inferred from `payloadKg`.
4. The minimum passenger threshold must be between one and the rocket's seat capacity, inclusive.
5. Invalid prices, currencies, timestamps, thresholds, or rocket identifiers return the documented error status and body.
6. A failed request creates no launch and does not leave the rocket in a changed or reserved state.
7. Price calculations and persistence use decimal arithmetic.
8. The implementation is covered by domain/service tests and endpoint tests once an HTTP transport is selected.
9. Existing rocket behavior remains unchanged apart from adding and validating seat capacity.

## 7. Implementation plan

1. Decide the HTTP transport and error-mapping approach; the current Java 17 Maven project has no HTTP framework or endpoint layer.
2. Add and validate a distinct seat-capacity field on `Rocket`; update existing construction sites and tests.
3. Define a `Launch` domain model with generated identifier, rocket reference, schedule, status, decimal price, currency, minimum passenger threshold, and maximum passengers derived from rocket capacity.
4. Add a launch repository following the existing repository separation and implement an in-memory version consistent with the current project.
5. Implement launch creation in a service: load and validate the rocket, validate all request rules, and persist only after all checks pass.
6. Implement `POST /launches`, map domain errors to the specified HTTP statuses, and return the created launch representation.
7. Add tests for valid creation, exact-capacity threshold, over-capacity threshold, invalid request fields, unknown/ineligible rockets, and no partial persistence.
8. Document the selected transport and any finalized scheduling/reservation policy.

## 8. Open decisions

- Can the same rocket have multiple launches on different dates? The existing `assignedToLaunch` boolean cannot represent time-based reservations or overlapping schedules. Define the scheduling conflict policy before implementing rocket reservation checks.
- Which HTTP framework or transport should expose `POST /launches`? None is currently configured in the project.
- Is the proposed per-passenger price and required ISO 4217 currency representation correct for the product?

## 9. Proposed GitHub issue

**Title:** Add scheduled launch creation endpoint with rocket-capacity validation  
**Label:** `enhancement`

**Body:**

Add a `POST /launches` endpoint that schedules a launch for a specific rocket. The launch includes a future schedule, per-passenger price and currency, and minimum passenger threshold. Derive maximum passengers from a distinct rocket seat-capacity field, validate the threshold against that capacity, and reject invalid or unavailable-rocket requests without partial persistence.

Implementation plan:

1. Resolve the HTTP transport and rocket scheduling-conflict policy.
2. Add a positive seat-capacity field to the rocket domain; do not reuse payload weight as passenger capacity.
3. Add launch domain and repository types, using decimal arithmetic for price.
4. Implement service-level request and rocket validation before persistence.
5. Expose `POST /launches` with `201 Created` and consistent `400`, `404`, `409`, and `422` error responses.
6. Test successful creation, capacity boundaries, invalid prices/currencies/schedules, missing rockets, unavailable rockets, and atomic failure behavior.

See [`LAUNCHES_SPEC.md`](./LAUNCHES_SPEC.md) for the full endpoint contract, validation rules, acceptance criteria, and open decisions.
