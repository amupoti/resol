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
