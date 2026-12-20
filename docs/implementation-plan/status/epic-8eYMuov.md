status: Complete
owner: DrJackAttack
implemented: 2026-12-19
completed: 2026-12-19
handoff: session-handoffs/epic-8eYMuov-complete.md
requirements: TOR-05-99otP9O, TOR-05-gpmGIdw, TOR-05-GxMzsbN, TOR-05-aPyLOtu, TOR-05-DEwkqvP, TOR-05-EISCf7w, TOR-05-VOaFAX2, TOR-05-5dYbbdf, TOR-05-Ib7KvMZ, TOR-05-ee0SfIe, TOR-05-J2X7MMN, TOR-05-F31gzCt
verified:
  TOR-05-99otP9O: d36977bf548e
  TOR-05-gpmGIdw: 5a16696d9568
  TOR-05-GxMzsbN: 4b97c16ee681
  TOR-05-aPyLOtu: de9485727ce8
  TOR-05-DEwkqvP: 15caaa2828e2
  TOR-05-EISCf7w: 71e9e8ef3421
  TOR-05-VOaFAX2: f105da7d1fbd
  TOR-05-5dYbbdf: 666836a1c933
  TOR-05-Ib7KvMZ: 8c9ffc0c165f
  TOR-05-ee0SfIe: d4a4d095a1f3
  TOR-05-J2X7MMN: b8f0f0269feb
unverified:
  TOR-05-F31gzCt: 2026-12-19 NOT OBSERVED — provisional run: on a two-player server, a person must watch the other player put on each of the four ruby armor pieces and confirm each shows with its ruby texture
unconfirmed-epic: 2026-12-19 the final check: A hand-played look at the armor: nobody has looked at it in a normal game. Checked instead by: the client game tests and their screenshots. To do it: run `./gradlew runClient`. | 2026-12-19 the final check: Server restart test (earlier epic): the build's handoff says `ServerRestartClientGameTest` failed once, then passed on the next run. It may fail again under load. | 2026-12-19 the final check: Ruby Hoe enchanting check (TOR-03-3CnRvjW, earlier epic): one recorded run was 4.5% below gold, close to the 5% limit, so it could fail by chance. | 2026-12-19 the final check: Armor enchanting test: it's random, using the sample size and limit its requirement sets. I estimate a false failure about once in 100 runs. | 2026-12-19 autopilot: it changed the project's instructions file (CLAUDE.md), in Project Overview, and nobody read the change; every later session follows that file
