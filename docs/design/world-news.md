# Telling players a new world is here

A world opens in two ways: by play (the boss is passed and the stars are there, decision 0022),
or by an update that adds a world after the launch (decision 0015, [`new-world.md`](new-world.md)).
This page says what the player sees and hears in each case, what other games do, and why the game
posts no phone notification.

One rule holds: **nothing slows the path to the next level.** Every moment ends at a tap, and the
next level's card still comes up.

## What happens today

Read from the app's code (`MapScreen.kt`, `DotsApp.kt`, `ProgressRepository.kt`, `ResultNote.kt`,
`Times.kt` `Unlocking`, `Cues.kt`) and from [`motion.md`](motion.md#level-unlock) and
[`sound.md`](sound.md#after-a-level-and-on-the-map).

| Case | What the player sees and hears | How long |
| --- | --- | --- |
| **1. A boss win opens a world** (the stars are there) | Result: the stars, then "World 5, …, is open!" in blue under them; Next is the main button. On the map: the stars fly to the boss (0 to 500 ms), its stop fills (500 to 800), **the new world's page slides in from the right** (800 to 1400), `sfx_world_open` from 1100 ms (a rising run and a held chord, 2 s; the music dips under it), the path inks in to the world's first level (1400 to 1800), which is circled with "next!" (1800 to 2200), and its Level card slides up (2400 to 2700). A tap shows the end at once, with the card up. | 2.7 s |
| **1b. A boss win when the stars are not there** | Result: the stars, no line about the world; Next. On the map the boss's stop fills; no card. The map opens at the locked world's banner: "World 5", its name, "Stars needed: 100. You have 92." | 0.8 s |
| **2. A replay earns the missing stars** | Result: the stars, then "World 5, …, is open!"; Next. On the map, which stays where the player scrolled to (the replayed level), only the new stars fly to that level, as for any replay. **No page turn, no `sfx_world_open`, no circle.** Then the Level card of the new world's first level slides up over a map that shows another world. (`Unlock.firstPass` is false, so `Unlocking` and `Cues.unlock` skip the world.) | 0.7 to 0.9 s |
| **3a. An update adds a world; the player had passed the last boss and has its stars** | Before the update the map opened at the end of the path: "More worlds are coming." After it, the map opens at the new world's first level, with the world's page around it and its name in the header. The usual call on arrival circles that level once. **Nothing says the world is new**: no line, no page turn, no sound. | 0.3 s (the call) |
| **3b. An update adds a world; the player had passed the last boss but lacks its stars** | The map opens at the new world's locked banner with "Stars needed: …". Nothing says it is new. | 0 |
| **3c. An update adds a world; the player is mid-world** | The map opens at their next level, as before. The new world sits locked at the top of the path, under "More worlds are coming." They meet it later as case 1 or 2. | 0 |

Outside the game today: the store's "What's new" text ([`new-world.md`](new-world.md#the-release)).
Google Play no longer posts a notification when it has updated an app: "an intended feature, not
a bug" ([Android Police, January 2020](https://www.androidpolice.com/2020/01/14/play-store-notifications-no-longer-showing-up-for-updated-apps)),
so a player whose phone updates the game by itself hears nothing about the new world.

**What this shows.** Cases 1 and 1b work. Case 2 opens a world with less ceremony than any first
pass of an ordinary level. Cases 3a and 3b are silent: a player who finished the game and comes
back finds the new world only by noticing that the map looks different.

## What other games do

Six level games that add chapters after their launch. Each finding names its source.

### Candy Crush Saga (King)

- **Episodes of 15 levels**, and "King seeks to provide new content on a weekly or biweekly basis"
  ([Wikipedia](https://en.wikipedia.org/wiki/Candy_Crush_Saga)).
- **At the end of the map, the game says so in the game.** King's help centre: "You finished all
  the current levels. More levels are coming soon!", shown as a pop-up from Tiffi, the game's
  heroine; meanwhile the player can join the Star Tournament. To get the new levels the player
  updates the app
  ([Candy Crush help, "Why don't I have more levels to play on the map?"](https://candycrush.zendesk.com/hc/en-us/articles/360007248018-Why-don-t-I-have-more-levels-to-play-on-the-map)).
  Candy Crush Friends Saga fills the wait with "Rainbow Run", five random levels on a special map
  (the same help centre). King's help pages refuse automated reads, so these quotes come from a
  search excerpt.

**Pinfold takes:** the end of the path already says that more worlds are coming. The news belongs
on the same map, where the player left off.

### Royal Match (Dream Games)

- **The player opens the next area with a tap.** After all tasks of an area, "you can unlock a new
  area by tapping the star button on the top"; finishing them also opens the Area Chest
  ([Royal Match help, Tasks and Areas](https://dreamgames.helpshift.com/hc/en/3-royal-match/section/12-tasks-and-areas-1608111909/)).
- **New levels come with updates:** "New levels are added to the game every two weeks. If you keep
  your game up to date, you can access the newest levels"
  ([Royal Match help, New Levels](https://dreamgames.helpshift.com/hc/en/3-royal-match/section/15-new-levels-1608112030/)).

**Pinfold takes:** a new place opens as a reward the player sees, not behind a screen they must
read. The way to the next level stays one tap.

### Toon Blast (Peak)

- **Every update note is the same news:** "PLAY 50 NEW LEVELS!" and "Be sure to update to the
  current version of Toon Blast for the newest content", 25 times in one year's version history
  ([App Store page](https://apps.apple.com/us/app/toon-blast/id1176027022)).

**Pinfold takes:** the store's "What's new" reaches only players who open the store page. It says
what is new; the game has to show it.

### Two Dots (Playdots)

- **"A new world is added with each major game update,"** about every two weeks, and "as each world
  is completed, the … player receives a postcard for that world": a small reward between worlds
  ([Wikipedia](https://en.wikipedia.org/wiki/Two_Dots_(video_game))).
- **Outside the game, the news names the world and where it starts:** "UPDATE to version 4.17.0 for
  NEW LEVELS! It's all fun and games at the Astral Arcade starting at level 2061"
  ([Two Dots on X, May 2019](https://twitter.com/TwoDots/status/1126207587156992001)).
- **Its notifications are turned off from the phone's settings**; the help centre gives the steps
  ([Two Dots help](https://dots.helpshift.com/hc/en/3-two-dots/faq/410-how-can-i-turn-off-notifications-on-ios)).

**Pinfold takes:** the news names the world, in the game's words, as the playbook's "What's new"
already does. A moment between worlds can be small.

### Monument Valley (ustwo)

- **Each chapter has a numbered title** that carries the story: Ida's purpose is hinted "only
  vaguely … in the stage titles", such as "In which our emptiness is filled"; Chapter VIII is
  "The Box" ([Gamezebo review, April 2014](https://www.gamezebo.com/reviews/monument-valley-review/)).

**Pinfold takes:** a chapter can begin with its name and nothing more. Pinfold's worlds already
have a number, a name and a page of pictures.

### Homescapes (Playrix)

- **The reward between levels is a story:** the game "combines match-3 challenges with a visual
  novel", and levelling up "unlocks new chapters of a story"
  ([Wikipedia](https://en.wikipedia.org/wiki/Homescapes)).

**Pinfold takes:** nothing to copy. Pinfold has no story to tell between worlds, and a scene
between levels is what Pinfold's casual players (decision 0005) would have to sit through.

### In short

| Question | What the games do | What Pinfold can do |
| --- | --- | --- |
| A new chapter, in the game | A pop-up at the end of the map (Candy Crush); the player opens the new area with a tap (Royal Match); a postcard per world (Two Dots); a numbered title (Monument Valley) | The page turn on the map, with the world's name |
| A new chapter, outside the game | Update notes and social posts that name it (Toon Blast, Two Dots, Royal Match). No source found of a level game posting a phone notification for new levels | "What's new" naming the world, its idea and its boss |
| A moment between chapters | Short and on the map, or a story (Homescapes) | Short, on the map, ended by a tap |

No player complaint about these moments was found in the sources read. The complaints found are
about updating for each batch of levels (Toon Blast's version history shows why) and, in the
surveys below, about notifications.

## Phone notifications

The limits from the card: **local notifications only** (remote push gives each installation a
token, against decision 0033), **at most one per new world**, the permission asked only when a
notification makes sense, a Settings switch, and **the answer is "no" unless the research finds a
clear benefit.**

### What players think of notifications

These surveys come from companies that sell notification tools, and from the US. The Fast Company
and Statista pages refuse automated reads, so their figures come from search excerpts.

- **Too many irrelevant notifications** was the top reason people gave for deleting an app in a
  2019 Leanplum survey of 1,000 US adults
  ([Fast Company](https://www.fastcompany.com/90399157/people-really-really-hate-push-notifications)).
- **31% would stop using an app** that sent 6 to 10 notifications a week (Localytics, 2017,
  [Statista](https://statista.com/statistics/826768/volume-push-notifications-prompt-smartphone-users-stop-using-app)).
- **Games lost nearly a third of their opted-in players** once Android 13 made players say yes
  first (Pushwoosh, 16 million devices,
  [October 2024](https://pushwoosh.com/blog/android-13-opt-in-rates-research)).

One notification per world, every one to two months, is far below the rates people complain about.
The question is not annoyance but whether it brings anyone back.

### Whether Android wakes the game after an update

- After an update, Android sends the game `ACTION_MY_PACKAGE_REPLACED`: "A new version of your
  application has been installed over an existing one." Only the system sends it, and only to the
  app that was updated ([Intent reference](https://developer.android.com/reference/android/content/Intent#ACTION_MY_PACKAGE_REPLACED)).
  The game can then post the notification itself.
- **It is not sent to an app in the "stopped state"**
  ([the Android commit that added it](https://android.googlesource.com/platform/frameworks/base.git/+/e7f972122db87dc54e41ed1a6e417534d43bca3a)).
  An app is stopped after "Force stop", and some phone makers stop apps that have not been used
  for a while. From Android 15, "apps should only be removed from the stopped state through direct
  or indirect user action" ([Android 15 changes](https://developer.android.com/about/versions/15/behavior-changes-all)).
  The players most likely to be stopped are those who have not played for a while: the ones the
  notification is meant to reach.
- **Play updates apps when it chooses,** often at night while the phone charges. A notification
  posted at once could arrive at 3 am, so it would have to wait for the day.
- **It can't be tried with a test broadcast;** only a real reinstall (`adb install -r`) sends it.

So the wake-up works for most players and fails silently for some. It is good enough for a
one-off note, not for anything that must arrive.

### The permission

- Pinfold targets Android 13 and later, so a new install's **"notifications are off by default"**
  until the game asks ([Notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)).
- **"Let them familiarize themselves with your app"** first, and ask "in the correct context",
  for example when "the user taps an 'alert bell' button" (same page).
- **Refused twice, it is refused for good:** "the user will no longer see the system permissions
  dialog". The game must "gracefully degrade" and avoid "persistent nagging"
  ([Request runtime permissions](https://developer.android.com/training/permissions/requesting)).
  Only Android's settings can turn it back on.
- **When refused, nothing breaks:** the player sees the news in the game, as everyone does.

### Play's rules

"System level notifications may only be used for an app's integral features." Not allowed: a
notification "used to serve an ad", one that promotes "a different app or a third-party service",
or one that looks like it comes "from the device's operating system"
([Play policy, Unauthorized Use or Imitation of System Functionality](https://support.google.com/googleplay/android-developer/answer/9969861)).
A note that a new world of this game is here is an integral feature. It must carry no ad and no
offer.

### Data safety

A local notification is made on the phone and sends nothing anywhere: the Data safety answers
(`docs/release.md`, Privacy) stay the same, and the privacy policy needs no change. Firebase
Analytics counts only notifications that come through Firebase Cloud Messaging, which the game
does not use.

### Who it would reach

Only players who (1) passed the last boss before the update (cases 3a and 3b: a player mid-world
has levels to play and needs no note), (2) said yes to the permission, (3) were not in the stopped
state, and (4) let Play update the game by itself. At the first update after the launch, that is a
small group, and no game studied does it. **So the research finds no clear benefit: the answer is
no for now.** The World 5 research (`new-world.md`, Stage 1) counts how many players pass the last
boss and then stop playing. If that group is large, a new decision card may revisit it, within the
limits above.

## Risks

| Risk | How it is avoided |
| --- | --- |
| A moment blocks the next level | A tap at any time shows the end, with the next level's card up, as today. Nothing waits for a second tap. With **Remove animations** on, the end shows at once and the sound plays at once (motion.md rule 5). |
| A moment plays twice | The game saves the highest world it has shown opening (`worldsShown`), in the same file as the other settings, before the moment starts. A moment plays only for a world above it. With no saved value (a new install, a restore without it, or the first start of the version that adds it), it starts at the highest open world among the four of the launch: no launch world plays again, and a world from an update still does. |
| A moment for a world the player can't open | The page turn and `sfx_world_open` play only when the world is open. A locked new world (case 3b) gets a quiet "new!" on its banner, never the opening. |
| The moment hides the chest | Chests follow the 5th and 15th level of a 20-level world, never a boss, so a world never opens on the same Next as a chest. If one ever did, the unlock already plays behind the chest. |
| A permission asked too early | No notification, so the game asks for no permission. O-05 asks when the first online game starts. |
| A notification annoys more than it helps | None is sent. |

## The way Pinfold does it

A world opens on the map with its page turning in and its name written over it, once per world,
whichever way it opens. A world that an update adds is shown the first time the map opens after
the update. There is no phone notification. The times are in [`motion.md`](motion.md#a-world-opens),
the sounds in [`sound.md`](sound.md#after-a-level-and-on-the-map), the flow in
[`flows.md`](flows.md#campaign).

| Case | What the player sees and hears | How long |
| --- | --- | --- |
| **1. A boss win opens a world** | Result: "World 5, …, is open!", as today. On the map: the stars fly to the boss and its stop fills, the new world's page turns in with `sfx_world_open`, **the world's title** ("World 5" and its name, big, on a taped note) writes in, sits, and shrinks into the header; then the path inks in to the world's first level, which is circled with "next!", and its Level card comes up. | 4.2 s (1.5 s more than today) |
| **1b. A boss win when the stars are not there** | As today: the boss's stop fills; the map shows the locked world's banner with the stars needed. | 0.8 s |
| **2. A replay earns the missing stars** | Result: "World 5, …, is open!", as today. The map opens at the new world's first level, not at the replayed level: the page turns in with `sfx_world_open`, the title writes in and shrinks into the header, the first level is circled with "next!", and its Level card comes up. The new stars are not flown again: Result has shown them. | 3.0 s |
| **3a. An update adds a world; the player had passed the last boss and has its stars** | The first time the map opens after the update, it opens at the new world's first level and plays case 2's opening, without the card: the page turns in with `sfx_world_open`, the title writes in and shrinks into the header, and the first level is circled as the call on arrival. TalkBack reads "World 5, …, is open!", which no Result has said. | 2.5 s |
| **3b. An update adds a world; the player had passed the last boss but lacks its stars** | The first time the map opens after the update, "new!" writes in beside the locked world's name, in red, as "next!" does. No sound: nothing has opened. It stays for that visit. | 0.3 s |
| **3c. An update adds a world; the player is mid-world** | Nothing. The world opens later, as case 1 or 2. | 0 |

- **A tap** at any time shows the end at once: the page in place, the title in the header, the
  level circled and, in cases 1 and 2, its card up. The title never needs a tap of its own.
- **Once per world.** The game keeps the highest world it has shown opening, and plays an opening
  only for a world above it (see [Risks](#risks)).
- **With animations removed,** the end shows at once and `sfx_world_open` plays at once.
- **Outside the game:** the "What's new" text of the release, which names the world, its idea and
  its boss ([`new-world.md`](new-world.md#the-release)). No notification.

**What TalkBack reads.** The words are the app's own strings, so a world's name is read as it is
written. "<name>" stands for it.

| Case | What TalkBack says | When |
| --- | --- | --- |
| 1 and 2 | "World 5, <name>, is open!" (`result_world_open`) | On Result, as today. The map does not say it again: the title note has no words of its own for TalkBack. |
| 3a | "World 5, <name>, is open!", the same string | Once, as the title writes in, after whatever TalkBack is reading. No Result has said it. |
| 3b | "World 5, <name>, new, locked. Stars needed: 100. You have 92." | When the player reaches the banner, a button that opens the lock note ([game-screens.md, "Lock notes"](game-screens.md#lock-notes)). No announcement: nothing has opened. |
| Every case, after | "World 5, <name>, Apprentice, 0 of 60 stars" | The header, a heading, when the player reaches it, as for any world. |

With animations removed, case 3a's words are read at once, with the sound. The frames are on the
canvas ([canvas README, "A world opens"](canvas/README.md#a-world-opens)).

**Cards:**

- **D-52** World title: canvas frames of the title over a world's page (light and dark), of the
  locked banner with "new!", and the motion mock-up of the opening.
- **A-53** A world opens once, after a boss, a replay or an update: the title, the replay's and
  the update's openings, "new!", and the saved highest world. Depends on D-52.

## The options weighed

The owner chose B on 2026-12-07, from three options:

| | A: the page turn everywhere | **B: A, with the world's title** | C: B, with one notification |
| --- | --- | --- | --- |
| Case 1 | 2.7 s, as today | 4.2 s, with the title | as B |
| Case 2 | 1.5 s, the page turn | 3.0 s, with the title | as B |
| Case 3a | 1.0 s, the page turn | 2.5 s, with the title | as B, plus a notification for those who asked |
| Case 3b | "new!" on the banner | as A | as A, plus a notification for those who asked |
| Case 3c | nothing | nothing | nothing |
| Cards | 1 A | 1 D, 1 A | 1 X, 1 D, 2 A |

Option C's notification would have gone only to players who passed the last boss before the
update and asked for it, from a link "Tell me when one is here" under "More worlds are coming.",
in the day only, with a "New worlds" switch in Settings. It is not built, for the reasons in
[Who it would reach](#who-it-would-reach).
