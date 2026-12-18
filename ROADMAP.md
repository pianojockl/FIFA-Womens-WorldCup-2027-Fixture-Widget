# Roadmap / Future ideas

Ideas to revisit when the tournament draws nearer (before June 2027).

## Where to watch

- Show where each match can be watched for the user's available channels:
  - ARD
  - ZDF
  - ORF
  - ServusTV
- Broadcast rights and schedules are not part of the FIFA match API, so this will need a small curated configuration (per match or per broadcaster) checked closer to the tournament.

## Free live ticker links

- Add links to free live tickers for each match, for example:
  - zeit.de
  - spiegel.de
  - Elf Freunde
- Confirm the stable URLs and whether they cover every match closer to the tournament.

## Implementation notes

- Add a "Where to watch" section to the match details screen and optionally a small indicator on fixture cards.
- Add "Live ticker" buttons/links in match details.
- Open external links via the system browser with `ACTION_VIEW`.
- Keep broadcaster/ticker data separate from the FIFA-synced JSON, for example in a small manually maintained asset or configuration block, so it can be updated without touching the sync script.
- Re-verify which channels hold 2027 Women's World Cup rights in Germany/Austria before release.
