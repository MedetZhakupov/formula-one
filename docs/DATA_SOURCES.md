# Data sources: what was verified

Checked on **2026-12-19** from a cloud VM with plain `curl` and by running the app against the live APIs.
Anything not listed as "verified" below is taken from the provider's own docs and is marked as such.

## 1. Jolpica-F1 (used by the app)

| | |
|---|---|
| Base URL | `https://api.jolpi.ca/ergast/f1/` (Ergast-compatible) |
| Auth | None. A **custom `User-Agent` is required** by the docs; the app sends `FormulaOneApp/0.1.0 (+repo url)`. |
| Verified endpoints | `{season}.json` (calendar, 24 rounds, with session times), `{season}/{round}/results.json`, `{season}/driverstandings.json`, `{season}/constructorstandings.json`; `season` may be `current`. All returned 200 with `cache-control: max-age=600`, served via Cloudflare. |
| Data freshness | `current` = 2026, all 23 rounds complete, final standings present. |
| Rate limits (docs: `docs/rate_limits.md`) | Unauthenticated: **4 req/s burst, 500 req/hour sustained**, `429` + `Retry-After` when exceeded. Docs say limits **will decrease** when token access / a new non-Ergast API ships. |
| Licence / terms (`TERMS.md`, updated 2026-12-05) | Data is **CC BY-NC-SA 4.0: non-commercial use only**. Commercial use needs written agreement (admin@jolpi.ca). Wrapping, proxying, mirroring or repackaging the data **to charge for access** is prohibited. Volunteer-run, no uptime or correctness guarantee, may block without notice. |
| Gotchas | Every number is a JSON string. `time` on a race is optional. A race that has not been run returns `Races: []`. Default `limit` is 30 (the app sends `limit=100`). Retired drivers have no `Time` (use `status`). Positions for non-classified drivers are still numeric; `positionText` is `R`/`D`/`W`. |

**Cache policy in the app:** calendar 6 h, standings 15 min, finished race results 12 h, empty (not yet run) results 10 min; stale entries are served when the network fails. A cold start costs 1 request per screen, so the 500 req/h limit is only a concern with many users behind one IP, or if we later fetch laps/pit stops.

## 2. OpenF1 (not used in the slice; researched for live timing)

| | |
|---|---|
| Base URL | `https://api.openf1.org/v1/` (verified: `sessions?year=2026&session_name=Race` returns 200 JSON with no key) |
| Coverage | Sessions, meetings, drivers, laps, positions, car data (about 3.7 Hz), intervals, pit stops, stints, weather, race control, team radio, championship standings. Historical data since 2023. |
| Tiers (from openf1.org, not independently tested) | **Free:** historical only, no auth, **3 req/s and 30 req/min**. **Sponsor, 9.90 EUR/month:** live data over REST, MQTT and WebSocket, 6 req/s and 60 req/min, up to 10 concurrent streaming connections. |
| "Live" window | Live access applies from 30 min before a session until 30 min after; outside that it is historical and free. Latency about 3 s (positions about every 4 s). |
| Licence | Site and data **CC BY-NC-SA 4.0**; intended for personal, educational and non-commercial fan use; other uses need a licence from the maintainers. |
| Verified behaviour | A broad query (`car_data?session_key=latest`) returns `{"detail":"Failed to retrieve information. You're likely asking for too much data at once."}`: queries must be narrowed by driver/time. |

### Feasibility: live timing in this app
* **Technically feasible.** Live positions, intervals, laps, pit stops, race control and weather map well onto OpenF1 endpoints; MQTT/WebSocket gives push updates. Ktor has a WebSocket client; MQTT would need a multiplatform client library.
* **Not feasible as a free, directly-from-device feature:** live data requires the paid sponsor tier, which is a **personal-use** subscription. Embedding one personal credential in a distributed app would breach both the key's terms and secret handling (it would be extractable from the APK/IPA).
* **Path forward (a decision for a person):** (a) ask OpenF1 for a licence for app use, or (b) have users bring their own sponsor key (stored in the Keychain/Keystore), or (c) a thin backend holding one licensed key and fanning out (see below). Until then the app should offer only post-session data (free tier), which already powers lap charts, tyre stints and pit stops.
* Live data is only useful about 3 hours on race weekends. Design it as a separate `LiveTimingRepository` interface next to `F1Repository`, not part of it.

## 3. F1 live timing SignalR feed (not used; not recommended)

* `livetiming.formula1.com/signalr/negotiate` returned **HTTP 403** from this VM (unauthenticated). FastF1 and others wrap it, but it is undocumented and unofficial, the protocol/auth has changed before, and it carries no usage licence.
* The data belongs to Formula One Management; redistributing it in a published app carries the highest legal and breakage risk of the three options. **Do not build on it** for a store app. It is acceptable only for personal experiments.
* I could not verify whether the 403 is IP-based, header-based or a permanent lock-down.

## Recommendation: thin backend/cache?

**Not needed for the current slice** (calendar, results, standings are small, change a few times per race weekend, and are cached on-device). **Plan one before public release or if any of these happen:**

1. **Rate limits:** 500 req/h per IP is shared by users behind carrier NAT / offices, and Jolpica says limits will drop. A backend (or just a Cloudflare Worker / CDN cache in front) turns N users into about 1 request per TTL.
2. **Terms:** both sources are **non-commercial**. If the app is ever monetised (even paid-once or donations-gated features) we need a commercial licence from each source, or a different provider, regardless of a backend. A proxy that charges for access is explicitly forbidden by Jolpica. A free, non-profit cache is the safe shape.
3. **Live timing**: needs a server-side key and fan-out (see above).
4. **Resilience:** Jolpica is volunteer-run with no SLA; a backend could snapshot data (and survive Jolpica outages / the 2027 schema change to their "new non-Ergast API").

Because the app depends only on `F1Repository`, switching to such a backend is a single binding change in `sharedModule`.

## Risks and ambiguities found

* **`current` season rollover:** on 2026-12-19 `current` is the finished 2026 season, so the calendar has no "next race" (the app shows "Season complete"). After the 2027 calendar is published `current` should flip; this was not observable. Showing the next season's calendar early would need an explicit `season = year+1` probe.
* **Images, logos, team colours:** none used. Team stripes are a hash of the constructor id, which is neutral and not brand colour.
* Jolpica's own terms changed on 2026-12-05; re-check `TERMS.md` before release.
