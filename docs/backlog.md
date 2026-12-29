# Backlog

## Improvements

In order of priority. They come from comparing ReSol 1.2.0 with similar apps. The effort is
an estimate from reading the code.

- [ ] **1. Practise what you choose** (medium). Pick some concepts, or "what I find hardest",
  for a short session. Today you can only repeat a whole lesson or do the review of the day,
  with 8 concepts at most. The results of each concept are already stored, but never shown.
- [ ] **2. Hear your own answer** (small). After a wrong ear-training answer, a button plays
  the chosen option, to compare it with the correct one. Today there is a written hint and
  the question can be played again, but the difference cannot be heard.
- [ ] **3. Lesson summary with mistakes** (small). At the end, show what went wrong and offer
  to repeat it with other chords. Today the summary only counts the right answers, and the
  mistakes come back the next day.
- [ ] **4. Look up any chord** (medium). Type `Dm7b5` to see its keys and hear it, or mark keys
  to get the name. The chord types that ReSol teaches are enough; no huge dictionary.
- [ ] **5. Progressions with tempo and loop** (medium). Set the tempo, repeat, and change the
  key, in the songs too. Today each chord lasts 1.1 seconds, a progression plays once and
  songs come in a single key.
- [ ] **6. One-minute rounds** (medium). Read as many symbols as possible in a minute, competing
  only with yourself. ReSol checks whether you know a chord, not whether you read it fast
  enough to play.
- [ ] **7. Connect a piano over MIDI** (large). The app checks the notes played on the real
  piano; today "At the piano" is self-assessed and does not count towards progress.
  Depends on the piano having USB or Bluetooth MIDI, still to be confirmed: if it does, this
  can move up; if not, it is not worth doing. Listening through the microphone is a
  possible alternative, but recognising chords that way is harder and can lag.

- [ ] **8. More chords after a lesson** (effort and priority not set). Asked for by Marcel on
  2026-12-29. When a lesson ends, offer to keep practising with more chords of the same kind,
  for as long as you like. Today the only way is to repeat the whole lesson. It differs from 1,
  where you pick the concepts yourself, and from 3, which only repeats what went wrong, but
  the three could share the same short session.

## Reasons to come back

In order of priority; the first two go well together. They reward practising and learning,
not time spent in the app.

- [ ] **1. Weekly goal and weekly streak** (medium). Choose how many days a week to practise,
  for example 3. Home shows the days done and the weeks in a row, and a weak week uses up a
  joker instead of breaking the streak. The app does not store practice days yet, so the
  count can only start when this is added.
- [ ] **2. Levels per concept** (small). Show each concept going from new to learned to
  consolidated, and what went up at the end of a lesson. The app already calculates these
  levels but does not show them.
- [ ] **3. Musical milestones** (small). Things you can now do, such as "You can read all the
  sevenths" or "You have analysed 10 songs", instead of generic badges.
- [ ] **4. Smart reminder** (medium). Off by default. At most one a day, at a time you choose,
  only when a review is due and you have not practised that day. It says what is due ("Today:
  m7b5, 4 questions") and goes quiet after three ignored ones, until the app is opened again.
  The old fixed reminders were removed on purpose: do not bring those back.
- [ ] **5. Home screen widget** (medium). The days of the week and the next review, without
  notifications. It can do a similar job to the reminder.

Not planned: points, lives and leaderboards.

## Other ideas

- [ ] Recorded piano sound, if the synthetic one is not convincing.

## Still to be tested

So far the tests have run on an API 37 emulator, 360 dp wide.

- [ ] **Real listening** on a phone, with the speaker and with headphones. The sound has only
  been checked by calculation (volume, silences, no clicks) and because the player works.
- [ ] **Unplugging the headphones** while it plays: the code handles it, but it is untested.
- [ ] **TalkBack** in a real session. Only the descriptions have been checked.
- [ ] **API 26 and 36**: their images are not installed on the Mac.
- [ ] **Ergonomics**: size of the keys under a finger, and one-handed use.
- [ ] **Practical test**: play maj7, dim, aug, sus and a chord with a given bass without
  seeing the drawing first.
- [ ] **Songs**: listen to them and confirm the key and the chords (see `songs.md`).
