# Official F1 app: user pain points (App Store reviews)

Source: Apple's public customer-reviews feed for the official **Formula 1** iOS app (id 835022598, US store, v13.30.1).
Pulled **2026-12-19**: the 500 most recent reviews (10 pages), dated 2024-08-24 to 2026-12-16.

## Read this first: limits of the data
* **Biased sample.** The app's overall rating is **4.80 from about 84,000 ratings**, yet this sample is 46% one-star (232 of 500; 95 five-star). Reviews skew negative, and the 500 are only the latest the feed returns. Treat counts as "what angry users write about", not market share of problems.
* **One store, one country, iOS only.** Google Play and other regions were not checked.
* **My classification.** Counts come from keyword matching plus me reading about 170 one- and two-star reviews. Keywords over-count (for example "watch" matched "watch the race", which is why I discarded a widget count of 11% and re-counted at 4 mentions). Numbers are indicative, not exact.
* The official app is also a **video/streaming front end for F1 TV**. Many complaints are about that and about the paywall, which a free results app will not compete on.

## Pain points, ranked by what a free, data-only app can actually fix

Counts: reviews in the sample mentioning the theme (all ratings / 1-3 star where useful).

### 1. Spoilers: the loudest, most emotional complaint (56 mentions, 45 of them 1-2 star)
* Push notifications reveal the winner or pole-sitter within minutes of a session, even with "spoiler mode" and notifications turned off.
* The home screen and news show results before the user reaches replay or live timing. Users who watch on delay (time zones, work) uninstall on race weekends.
* Concentrated in app versions 13.19 to 13.21 but still reported in 13.30.
* **Our gap to close:** spoiler-safe by design. Results hidden behind a per-race "reveal" tap, standings that don't update visibly until revealed, notifications that say only "Results are in" and never names, and a default home that's the schedule.

### 2. Redesign made basic info hard to find (about 74 mentions, 20% of low-star)
* Session start times buried behind per-day toggles; countdown timer removed and then "restored" but not; 12/24 h format lost; "so many taps to get results"; app turned into videos and news.
* Typical user task: "when does quali start in my time zone?" and "who finished where?".
* **Our gap:** the next session time, in local time, with a countdown, on the first screen. Jolpica's calendar already returns FP1/FP2/FP3, qualifying and sprint times, but **our DTOs currently ignore them**. This is the cheapest high-value feature.

### 3. Slow, laggy, crashes, won't open (about 69 mentions)
* Fantasy/Predict taking minutes per screen; crashes on launch after updates; 30 s cold start; "the app is basically a web wrapper".
* **Our gap:** native-fast, cached start. Already built in (cache-first, persisted). Keep a startup/jank budget in CI later.

### 4. Forced updates and dropped older devices (about 28 mentions plus 11 on iOS 17)
* "Update required" on nearly every launch; users who only want the schedule are blocked; iPhone 8 and older iPads stranded when the app required iOS 17 (reviews around v13.9).
* **Our gap:** never force-update for a static read-only feature; keep a low minimum OS. Our iOS target is 16.0 (iPhone 8 supports 16). Do not raise it casually.

### 5. Paywall and F1 TV vs Apple TV pricing (about 30 mentions, 25 low-star)
* Anger about having to pay for race access and about subscriptions needing two services. **Out of scope for us**: we show no video and no live telemetry. Position as a free, complete schedule/results/standings companion.

### 6. Content: too much clickbait, video and "stories", ads even for subscribers (about 38 mentions; ads about 15)
* Users want data and written news, and objected to short videos, ads before clips and headlines in place of data.
* **Our gap:** no ads, no feed. Data only.

### 7. Login/cookie loops, signed out on race day (about 20 low-star)
* **Our gap:** no account required. Don't add one.

### 8. Display issues (about 37 mentions)
* Layout cropped on iPhone after 13.0; text zoom stuck; no landscape; weak Dynamic Type support.
* **Our gap:** test on small and large devices and large font scales; support landscape and Dynamic Type from the start.

### 9. Smaller but concrete asks
* iPhone widgets / Live Activities (about 4 mentions, positive reviewers ask too); real-time driver tracker glitches (9 mentions, live data, not available to us); offline video; sign in with Apple; archive back to 1950 (Jolpica has history to 1950).

## What people like (so we don't lose it)
Standings, race dates and results, the schedule, news, "easy and simple to navigate", and for some users live timing in the app "calmer and more complete" than watching. Several reviewers like a data-first view.

## Suggested roadmap from these gaps
| # | Feature | Pain addressed | Data needed | Effort |
|---|---|---|---|---|
| 1 | **Done.** Session times (FP/quali/sprint/race) in local time + countdown on the home screen, 12/24 h follows system | 2 | Jolpica calendar (already fetched, parse more fields) | Small |
| 2 | **Done (in-app part).** Spoiler-safe mode: results/standings behind a reveal, default on | 1 | None | Small to medium |
| 3 | Widgets (iOS) / app widget (Android) with next session | 2, 9 | Calendar | Medium (platform code) |
| 4 | Local notifications: "session starts in 15 min" and "results available" with no names | 1, 2 | Calendar (schedule locally, no server) | Medium |
| 5 | Dynamic Type, landscape, small-screen QA | 8 | None | Small |
| 6 | Historical archive (seasons back to 1950) | 9 | Jolpica | Small to medium |
| 7 | Lap-by-lap / pit stops / tyre stints after a session | differentiation | OpenF1 free tier (historical only) | Larger |

Constraints from [DATA_SOURCES.md](DATA_SOURCES.md) apply: free, non-commercial, and no live data.
Server-sent push needs a backend; the local-notification approach in row 4 avoids that for now.

*Reviews are public Apple App Store reviews; quoted themes are paraphrased and not attributed to individuals.*
