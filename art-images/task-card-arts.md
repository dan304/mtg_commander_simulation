# Task Plan: Scryfall Card Art Download

## 1. Add card art metadata to the catalog model ✓

- Add `normal_image_uri` and `image_path` columns to the `cards` table only.
- Add matching fields and getters/setters to the Java `Card` entity.
- Do not add these fields to card instances or game-state entities.
- Store `image_path` as a path relative to `G:\project-mtg-commander-simulator\art-images`, rather than as an absolute filesystem path.
- Validate the JPA mapping and database migration with focused tests.

## 2. Make JSONL input available from the UI and server ✓

- Add a new backend endpoint that accepts a JSONL `MultipartFile`.
- Add support for a configured server-side JSONL path as an alternative to upload.
- Add a file input for the JSONL import to the existing Database Overview Import Controls.
- Add a frontend service method for uploading the file.
- Reuse the existing import response and error style.

## 3. Parse normal Scryfall image URLs ✓

- Extend `CardsImportService` with a JSONL parsing method.
- Parse each JSON object, read `id` and `image_uris.normal`, and ignore records with no valid normal image URI.
- Do not use `lang` as a filter because valid normal image URLs should be accepted for every card record that matches the database.
- Parse blank lines safely and report malformed lines by line number.
- Keep parsing and persistence logic separate so both uploaded and server-side files use the same method.

## 4. Match JSONL records to catalog cards ✓

- Look up existing cards through `CardRepository` using the Scryfall ID field `sfyllId`.
- Update only cards that are found.
- Store the parsed normal image URL in `normal_image_uri`.
- Skip unmatched IDs.
- Batch updates in groups of 1,000 and process up to the full catalog size, with no need to update card instances.

## 5. Discover unique art needed by prepared decks ✓

- Add `loadCardArtsForDecks` to `CardsImportService`.
- Load all prepared decks and their card references.
- Deduplicate cards by Scryfall ID before downloading.
- Select only cards that have a normal image URI and an empty `image_path`.
- Return or collect the corresponding `Card` entities for download.

## 6. Download art with conservative Scryfall-safe pacing ✓

- Use the normal image URL directly to download JPG content.
- Send a descriptive `User-Agent` and `Accept: image/jpeg` on every request. Make the application identity configurable instead of using a generic or browser-like default.
- Set explicit connection and response timeouts.
- Never exceed one request every 2 seconds; this is deliberately four to five times slower than the stated 10 requests/second ceiling.
- Enforce the delay for every attempt, including consecutive downloads and retries, with a synchronized timestamp-based or scheduler-based rate limiter.
- Use no parallel image downloads.
- Limit work to cards actually referenced by prepared decks.
- If a 429 response is received, read `Retry-After` when present. Otherwise wait at least 60 seconds before any further request.
- Honor the prior request behavior by skipping an individual failed image and continuing. Record the failure; do not leave a partial JPG as a completed image.
- Do not use `/cards/collection` unless a future task explicitly requires it; if used, enforce at least 500 ms and a more conservative separate 2-second pace.

## 7. Store downloaded files safely ✓

- Save successful downloads under `G:\project-mtg-commander-simulator\art-images`.
- Use `<sanitized-card-name>-<scryfall-id>.jpg` as the filename pattern.
- Sanitize card names before creating filenames and prevent directory traversal or invalid filename characters.
- Before writing, verify that the final path remains inside `art-images`.
- Use an atomic file operation so a failed download cannot expose or persist a partial file.
- On success, set `Card.imagePath` to a relative path such as `art-images/<filename>.jpg`.
- If the download or file write fails, leave `image_path` empty and continue.

## 8. Persist downloaded paths in batches ✓

- Add updated cards to batches of 100 after the download phase.
- Commit successful paths only after their files exist.
- Use JPA repository updates or `saveAll` consistently with the project's existing persistence patterns.
- Log counts for downloaded, skipped, unmatched, failed, and persisted cards.
- Preserve previously stored `image_path` values and do not redownload cards that already have a file.

## 9. Expose card art to the frontend ✓

- Add a backend static image endpoint that maps safe relative image paths to files.
- Validate all requested paths against the `art-images` directory.
- Return a not-found response for missing files instead of exposing absolute server paths.
- Add the corresponding image path field to API/card response types where deck card art is returned.
- Do not implement simulator display changes unless the task plan later explicitly includes them.

## 10. Add Import Controls and backend endpoints ✓

- Add a "Sync Scryfall Normal Card Art" or similarly descriptive button to the existing Database Overview Import Controls.
- Add the JSONL file input and an "Import Scryfall Card Art URLs" button.
- Add separate backend endpoints for URL metadata import and deck card art synchronization.
- Keep both operations disabled while in progress and show success/error status text.
- Return meaningful counts and failure summaries rather than only HTTP success.

## 11. Test and verify the implementation ✓

- Add parser tests for normal URLs, missing `image_uris`, blank lines, malformed JSONL, and unmatched IDs.
- Add repository/service tests for batch updates and duplicate Scryfall IDs.
- Test image downloading with mocked HTTP responses instead of live Scryfall calls.
- Verify `User-Agent`, `Accept`, timeout, 429 handling, pacing, and no parallel execution.
- Verify filenames, relative paths, atomic writes, traversal prevention, and batch persistence.
- Keep a live Scryfall test optional and manually rate-limited, rather than adding it to the normal automated suite.

## 12. Extract card-box UI and add a card-art flip mode ✓

- Extract the existing contents and behavior of the `card-box` div into a separate reusable Angular component, such as `app-card-box`.
- Replace each repeated card-box markup block in `CardAreaComponent` with the new component.
- Pass the card, selection state, attached state, draggable state, area key, player name, and required event callbacks as inputs and outputs.
- Preserve the existing card name, mana cost, counters, attached cards, tapped state, summoning-sickness state, stats, foretold state, exile flags, token stack, selection, drag, and keyboard behavior.
- Add a per-card flip state local to the new card-box component so flipping one card does not automatically flip the others.
- Tilt the whole card box 20 degrees clockwise on the art side while the card is tapped.
- Add an accessible Font Awesome flip button positioned at the bottom center of the card box.
- Keep the button inside the card box, above the border, and leave enough clearance that it does not touch or overlap the border.
- On activation, hide all normal card information and GUI controls except the flip button.
- In art mode, render the downloaded card art in an `<img>` that fills the card box while preserving the intended card aspect ratio and avoiding overflow.
- Flip the card back to the normal detail view when the button is activated again.
- Use the card's local `image_path`/served-image URL for the art source. Do not introduce a live Scryfall request in the UI.
- When no downloaded image exists, either show the normal view unchanged or show a clear "No card art downloaded" state behind the flip button. Do not show a broken image.
- Style the flip button as a black Font Awesome icon inside a white circular button.
- Set the button at approximately 30% opacity by default and increase it fully or substantially on hover and keyboard focus.
- Use CSS for the hover/focus/pressed states and ensure the button remains keyboard accessible with an appropriate `aria-label`, `aria-pressed`, and visible focus indicator.
- Prevent the flip button click, Enter, and Space activation from also triggering card selection or drag behavior.
- Add component tests for normal-to-art flip, art-to-normal flip, missing art, button event isolation, and accessibility state.
- Add `CardAreaComponent` integration tests to verify that extracted card boxes preserve existing selection and drag behavior.

## Tanis Card Art Download Feature:
I want to add to my existing cards in the database also the normal card art for every english card, if possible.
I have links to the jpgs of each card in a large jsonl text file.

My idea is: 
1. create 2 new columns   normal_image_uri  and image_path in the card table in the database (not for card instances!) , as well as approprivate fields for the Card java entity
2.  Create a new method in #sym:CardsImportService that parses from a given jsonl file for each id  , the url in the array  "image_uris" , only for the key "normal" .
3. Then via a new update method (use JPARepository for cards!) ,  the card table is searched for the id from the json file under the column sfyllId , to identify the  card and then assign the normal_image_uri column the value  (if the scryfall id has been found, otherwise skip that number) .
4. Still in the java service , commit these updates in batches of 1000 , after all, up to 120.000 entries in the card table might be updated with this information.
5. Now that we have those urls, we create another new method , "loadCardArtsForDecks" . After all, we dont need all those gigabytes of image files for every single last card at the ready, only those few hundreds that our simulator will play as decks. In that Method, we iterate over all decks, and for each deck we iterate over each card with a unique scryfall-id (we dont need to repeatedly download the same art for the same 17 forests or 12 mountains), we check if there is a normal_image_url value filled , and if the column for image_path is empty.
If both is the case, it is put on the list of Set<String> imageUrlsToDownload.
After this has been done, we iterate over that full set of urls, use requests to download each jpg of these urls from scryfall, while being mindful of scryfalls Ratelimit rules,  we save those jpgs with the filename pattern <card.name>-<card.sfyllId>.jpg in the subdirectory  G:\project-mtg-commander-simulator\art-images , 
and then fill theString imagePath in the card entity with the path to that file.
7. After that is done, another round of batch updates in batches of 100 to save  these cards with their now newly filled paths (or still null in image_path if no image has been found /file creation of that image failed) 
8. Now we only need controller endpoints for those improt-Methods, one new file input and 2 new Buttons with appropriately descriptive Labels to start the import of the  jsonl file and to kick off the sync of decks cards art. These can be added to the existing ### Import Controls in the database-overview


###!Important! 
Scryfall ratelimit, api call pacing and access speed

Scryfall asks that all API consumers keep sustained traffic under 10 requests per second (50-100 ms delay between calls). The /cards/collection endpoint has a tighter 2/second hard cap (500 ms). Every request must include a descriptive User-Agent header and an Accept header; missing or generic headers will cause Scryfall to block or throttle your traffic.

Scryfall Rate Limits is the machine-readable rate-limit profile for Scryfall on the APIs.io network, in the API Commons Rate Limits shape.

It captures 5 rate-limit definitions, measuring requests_per_second, delay_ms_between_requests, identifiers_per_request, and pages_per_minute.

An exhausted limit returns HTTP 429.

This profile was written by API Evangelist and has not been verified against a page the provider published; treat every limit as unconfirmed until a dated transcription replaces it.

Examples of json for card import:

{"object":"card","id":"114d2180-093b-4838-97ad-badbc8ee50b0","oracle_id":"4eb813fd-2d5a-4b02-8193-662681ef4e7d","multiverse_ids":[650158],"mtgo_id":122268,"tcgplayer_id":535709,"cardmarket_id":753420,"name":"Farewell","lang":"en","released_at":"2024-02-09","uri":"https://api.scryfall.com/cards/114d2180-093b-4838-97ad-badbc8ee50b0","scryfall_uri":"https://scryfall.com/card/mkc/64/farewell?utm_source=api","layout":"normal","highres_image":true,"image_status":"highres_scan","image_updated_at":"2026-07-13T03:23:52Z","image_uris":{"small":"https://cards.scryfall.io/small/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032","normal":"https://cards.scryfall.io/normal/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032","large":"https://cards.scryfall.io/large/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032","png":"https://cards.scryfall.io/png/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.png?1783913032","art_crop":"https://cards.scryfall.io/art_crop/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032","border_crop":"https://cards.scryfall.io/border_crop/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032","thumb":"https://cards.scryfall.io/thumb/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.webp?1783913032","grid":"https://cards.scryfall.io/grid/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.webp?1783913032","display":"https://cards.scryfall.io/display/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.webp?1783913032","art":"https://cards.scryfall.io/art/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.webp?1783913032","crop":"https://cards.scryfall.io/crop/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.webp?1783913032","jpeg":"https://cards.scryfall.io/normal/front/1/1/114d2180-093b-4838-97ad-badbc8ee50b0.jpg?1783913032"},"mana_cost":"{4}{W}{W}","cmc":6.0,"type_line":"Sorcery","oracle_text":"Choose one or more —\n• Exile all artifacts.\n• Exile all creatures.\n• Exile all enchantments.\n• Exile all graveyards.","colors":["W"],"color_identity":["W"],"keywords":[],"legalities":{"standard":"not_legal","future":"not_legal","historic":"legal","timeless":"legal","gladiator":"legal","pioneer":"legal","modern":"legal","legacy":"legal","pauper":"not_legal","vintage":"legal","penny":"not_legal","commander":"legal","oathbreaker":"legal","standardbrawl":"not_legal","brawl":"legal","competitivebrawl":"legal","alchemy":"not_legal","paupercommander":"not_legal","duel":"legal","oldschool":"not_legal","premodern":"not_legal","predh":"not_legal","tlr":"not_legal"},"games":["paper","mtgo"],"reserved":false,"game_changer":true,"foil":false,"nonfoil":true,"finishes":["nonfoil"],"oversized":false,"promo":false,"reprint":true,"variation":false,"set_id":"286c37ca-ba65-4d3e-8c5d-d1878d88fd95","set":"mkc","set_name":"Murders at Karlov Manor Commander","set_type":"commander","set_uri":"https://api.scryfall.com/sets/286c37ca-ba65-4d3e-8c5d-d1878d88fd95","set_search_uri":"https://api.scryfall.com/cards/search?order=set&q=e%3Amkc&unique=prints","scryfall_set_uri":"https://scryfall.com/sets/mkc?utm_source=api","rulings_uri":"https://api.scryfall.com/cards/114d2180-093b-4838-97ad-badbc8ee50b0/rulings","prints_search_uri":"https://api.scryfall.com/cards/search?order=released&q=oracleid%3A4eb813fd-2d5a-4b02-8193-662681ef4e7d&unique=prints","collector_number":"64","digital":false,"rarity":"rare","card_back_id":"0aeebaf5-8c7d-4636-9e82-8c27447861f7","artist":"Seb McKinnon","artist_ids":["ad4caca0-8d89-44ce-a1a6-d5ca905bd6fb"],"illustration_id":"c235fd39-b850-46df-9a26-d3330f925627","border_color":"black","frame":"2015","security_stamp":"oval","full_art":false,"textless":false,"booster":false,"story_spotlight":false,"edhrec_rank":181,"prices":{"usd":"5.25","usd_foil":null,"usd_etched":null,"eur":"4.63","eur_foil":null,"tix":"3.35"},"related_uris":{"gatherer":"https://gatherer.wizards.com/Pages/Card/Details.aspx?multiverseid=650158&printed=false","tcgplayer_infinite_articles":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&trafcat=tcgplayer.com%2Fsearch%2Farticles&u=https%3A%2F%2Fwww.tcgplayer.com%2Fsearch%2Farticles%3FproductLineName%3Dmagic%26q%3DFarewell","tcgplayer_infinite_decks":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&trafcat=tcgplayer.com%2Fsearch%2Fdecks&u=https%3A%2F%2Fwww.tcgplayer.com%2Fsearch%2Fdecks%3FproductLineName%3Dmagic%26q%3DFarewell","edhrec":"https://edhrec.com/route/?cc=Farewell"},"purchase_uris":{"tcgplayer":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&u=https%3A%2F%2Fwww.tcgplayer.com%2Fproduct%2F535709%3Fpage%3D1","cardmarket":"https://www.cardmarket.com/en/Magic/Products?idProduct=753420&referrer=scryfall&utm_campaign=card_prices&utm_medium=text&utm_source=scryfall","cardhoarder":"https://www.cardhoarder.com/cards/122268?affiliate_id=scryfall&ref=card-profile&utm_campaign=affiliate&utm_medium=card&utm_source=scryfall"}}


{"object":"card","id":"2684c02e-ee8a-4d26-aa20-5620944bceeb","oracle_id":"4d5fd9f0-ecb3-4b91-ae55-f02336d7cf37","multiverse_ids":[619162],"mtgo_id":111742,"tcgplayer_id":499965,"cardmarket_id":717769,"name":"Rangers of Ithilien","lang":"en","released_at":"2023-06-23","uri":"https://api.scryfall.com/cards/2684c02e-ee8a-4d26-aa20-5620944bceeb","scryfall_uri":"https://scryfall.com/card/ltr/353/rangers-of-ithilien?utm_source=api","layout":"normal","highres_image":true,"image_status":"highres_scan","image_updated_at":"2026-07-13T04:16:30Z","image_uris":{"small":"https://cards.scryfall.io/small/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190","normal":"https://cards.scryfall.io/normal/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190","large":"https://cards.scryfall.io/large/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190","png":"https://cards.scryfall.io/png/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.png?1783916190","art_crop":"https://cards.scryfall.io/art_crop/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190","border_crop":"https://cards.scryfall.io/border_crop/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190","thumb":"https://cards.scryfall.io/thumb/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.webp?1783916190","grid":"https://cards.scryfall.io/grid/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.webp?1783916190","display":"https://cards.scryfall.io/display/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.webp?1783916190","art":"https://cards.scryfall.io/art/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.webp?1783916190","crop":"https://cards.scryfall.io/crop/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.webp?1783916190","jpeg":"https://cards.scryfall.io/normal/front/2/6/2684c02e-ee8a-4d26-aa20-5620944bceeb.jpg?1783916190"},"mana_cost":"{2}{U}{U}","cmc":4.0,"type_line":"Creature — Human Ranger","oracle_text":"Vigilance\nWhen this creature enters, gain control of up to one target creature with lesser power for as long as you control this creature. Then the Ring tempts you.","power":"3","toughness":"3","colors":["U"],"color_identity":["U"],"keywords":["Vigilance"],"all_parts":[{"object":"related_card","id":"9039d3ce-0e5c-4fca-8c84-acf19971436d","component":"combo_piece","name":"Rangers of Ithilien","type_line":"Creature — Human Ranger","uri":"https://api.scryfall.com/cards/9039d3ce-0e5c-4fca-8c84-acf19971436d"},{"object":"related_card","id":"7215460e-8c06-47d0-94e5-d1832d0218af","component":"combo_piece","name":"The Ring // The Ring Tempts You","type_line":"Emblem // Card","uri":"https://api.scryfall.com/cards/7215460e-8c06-47d0-94e5-d1832d0218af"}],"legalities":{"standard":"not_legal","future":"not_legal","historic":"legal","timeless":"legal","gladiator":"legal","pioneer":"not_legal","modern":"legal","legacy":"legal","pauper":"not_legal","vintage":"legal","penny":"legal","commander":"legal","oathbreaker":"legal","standardbrawl":"not_legal","brawl":"legal","competitivebrawl":"legal","alchemy":"not_legal","paupercommander":"not_legal","duel":"legal","oldschool":"not_legal","premodern":"not_legal","predh":"not_legal","tlr":"not_legal"},"games":["paper","mtgo"],"reserved":false,"game_changer":false,"foil":true,"nonfoil":true,"finishes":["nonfoil","foil"],"oversized":false,"promo":false,"reprint":false,"variation":false,"set_id":"08078706-ac5d-439b-8f01-894d38751367","set":"ltr","set_name":"The Lord of the Rings: Tales of Middle-earth","set_type":"draft_innovation","set_uri":"https://api.scryfall.com/sets/08078706-ac5d-439b-8f01-894d38751367","set_search_uri":"https://api.scryfall.com/cards/search?order=set&q=e%3Altr&unique=prints","scryfall_set_uri":"https://scryfall.com/sets/ltr?utm_source=api","rulings_uri":"https://api.scryfall.com/cards/2684c02e-ee8a-4d26-aa20-5620944bceeb/rulings","prints_search_uri":"https://api.scryfall.com/cards/search?order=released&q=oracleid%3A4d5fd9f0-ecb3-4b91-ae55-f02336d7cf37&unique=prints","collector_number":"353","digital":false,"rarity":"rare","flavor_text":"\"We have a new errand on this journey: to ambush the Men of Harad.\"","card_back_id":"0aeebaf5-8c7d-4636-9e82-8c27447861f7","artist":"Torgeir Fjereide","artist_ids":["0fb4d295-27f1-43cc-9e79-dd0c9789447c"],"illustration_id":"5c6c499c-3ca1-4b50-b3a0-d79bf2e90717","border_color":"black","frame":"2015","frame_effects":["extendedart"],"security_stamp":"triangle","full_art":false,"textless":false,"booster":false,"story_spotlight":false,"promo_types":["universesbeyond","boosterfun"],"edhrec_rank":16407,"penny_rank":17779,"preview":{"source":"YoSkylerSeymour","source_uri":"https://twitter.com/YoSkylerSeymour/status/1666480554810953729","previewed_at":"2023-06-09"},"prices":{"usd":"0.38","usd_foil":"2.37","usd_etched":null,"eur":"0.47","eur_foil":"1.94","tix":"0.03"},"related_uris":{"gatherer":"https://gatherer.wizards.com/Pages/Card/Details.aspx?multiverseid=619162&printed=false","tcgplayer_infinite_articles":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&trafcat=tcgplayer.com%2Fsearch%2Farticles&u=https%3A%2F%2Fwww.tcgplayer.com%2Fsearch%2Farticles%3FproductLineName%3Dmagic%26q%3DRangers%2Bof%2BIthilien","tcgplayer_infinite_decks":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&trafcat=tcgplayer.com%2Fsearch%2Fdecks&u=https%3A%2F%2Fwww.tcgplayer.com%2Fsearch%2Fdecks%3FproductLineName%3Dmagic%26q%3DRangers%2Bof%2BIthilien","edhrec":"https://edhrec.com/route/?cc=Rangers+of+Ithilien"},"purchase_uris":{"tcgplayer":"https://partner.tcgplayer.com/c/4931599/1830156/21018?subId1=api&u=https%3A%2F%2Fwww.tcgplayer.com%2Fproduct%2F499965%3Fpage%3D1","cardmarket":"https://www.cardmarket.com/en/Magic/Products?idProduct=717769&referrer=scryfall&utm_campaign=card_prices&utm_medium=text&utm_source=scryfall","cardhoarder":"https://www.cardhoarder.com/cards/111742?affiliate_id=scryfall&ref=card-profile&utm_campaign=affiliate&utm_medium=card&utm_source=scryfall"}}