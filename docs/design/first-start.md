# The first start

What a new player sees between opening Pinfold for the first time and their first move in Level 1:
what testers missed, how other games start, the options weighed, and the way Pinfold does it. The
steps are in [`flows.md`](flows.md#first-launch), the times in
[`motion.md`](motion.md#the-first-start), the sounds in [`sound.md`](sound.md), and the frames on
the [canvas page](canvas/README.md#the-first-start).

## What testers missed

Testers said there is little before the first level. The owner sums up what they meant:

- **Too fast to read.** The loading screen is gone before they can take it in. Its ring takes
  600 ms and its last dot 200 ms, so the name and the tip are on screen for less than a second.
- **No idea what the game is.** They land on a board without knowing the goal.
- **No title, no mood.** It doesn't feel like a game opening.

Nobody missed a menu, a map or a Play button. So the start needs a moment, not a screen to use.

## How other games start

Read from reviews, guides and teardowns, not timed on our own phones. The games change with every
version, so each finding has its date where the source gives one.

| Game | Before the first move | Source |
| --- | --- | --- |
| **Threes!** | The app opens straight into its tutorial. The first screen says one word, "meet", and the numbers are introduced as characters. A reviewer: the makers "greet you with friendliness front-and-center and slide the tutorial under the door". | [Yahoo Tech, 2014](https://finance.yahoo.com/news/a-beginners-guide-to-threes-the-numbers-game-you-77080683484.html), [A.V. Club, 2014](https://www.avclub.com/the-iphone-hit-threes-gives-you-cuteness-where-you-leas-1798266309) |
| **Florence** | The story starts at once: an alarm clock rings, and the first touch turns it off. | [Robin Kwong, 2018](https://robinkwong.com/florence-act-one/) |
| **Monument Valley** | The first screen is a picture that sets the mood: "I can't remember the last time I've played a game that had me so taken by the very first screen." | [Kritiqal, 2015](https://kritiqal.com/articles/2015/05/15/monument-valley-review) |
| **Mini Metro** | At the first start only, the title shows briefly, then the tutorial begins by itself. | [TV Tropes](https://tvtropes.org/pmwiki/pmwiki.php/VideoGame/MiniMetro), read as a search excerpt: the page refuses automated reads |
| **Alto's Odyssey** | "No setup and no tutorial beyond a line of text." | [The Game Lantern, 2026](https://thegamelantern.com/altos-odyssey) |
| **Royal Match** | The pictures on the loading screen already show how to play. In Level 1 a hand shows the first match, with no text. | [Mobile Game Scope](https://www.mobilegamescope.com/deconstructions/royal-match-onboarding) |
| **Gardenscapes** | The butler and the garden are introduced, then a mini-game with **Play** and **Skip**, all before Level 1. | [Gardenscapes Strategy, 2026](https://www.gardenscapesstrategy.com/2026/08/gardenscapes-for-beginners-stars-boosters-garden-progress.html?m=1) |
| **Candy Crush Saga** | In a recording from 2018: the splash screen, an optional Facebook login 3 s later, a question about notifications at 6 s, and the game's instructions at 14 s. | [Page Flows, 2018](https://pageflows.com/post/ios/onboarding/candy-crush-saga/) |
| **Words With Friends** | A welcome and a choice of two modes at 0 s, an opponent at 10 s, the board at 20 s, the first move at about 50 s. The teardown's complaint: "A new player is asked to pick between Classic and Word Search before knowing either." | [Case study, 2026](https://zackt223.github.io/wwf-ftue-redesign/) |

**What the platforms and researchers say**

- **Apple** asks games to avoid "splash screens, menus, agreements, or disclaimers when a new
  player opens your app", and to offer a way to skip the opening
  ([onboarding for games](https://developer.apple.com/app-store/onboarding-for-games/)).
- **Android** recommends at most 1,000 ms for the animation of its own start-up screen, and motion
  that "can be comfortably skipped"
  ([splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen)).
- **Celia Hodent**, a researcher of how people play: words on a loading screen "will likely not be
  remembered well"; players learn a thing when they can do it at once
  ([The Gamer's Brain, 2016](https://celiahodent.com/gamers-brain-ux-onboarding/)).

**What Pinfold takes from this**

- **The small, well-made games open with a mood, not a menu,** and are playable within seconds.
- **Show the game, don't describe it.** A picture that moves says more than a tip.
- **Teach it just before the player does it.** Then it is remembered.
- **Never in the way.** Once, short, and gone at a tap.
- **No choice and no question** the player can't answer yet.

## The options weighed

The owner chose B on 2026-12-25.

| | A: a slower loading screen | **B: a title moment** | C: World 1's title page |
| --- | --- | --- | --- |
| What shows | Today's screen, slower: the ring draws, "Pinfold" writes in, the tip stays | After today's loading screen, one capture plays on a page of the notebook, under it "Pinfold" and the goal in one line | The map with "World 1, Countryside" on a taped note, as when a world opens, then the board |
| Level 1 shows after (today: 0.8 s) | 2.8 s | 4.6 s, or at a tap | 3.4 s, or at a tap |
| Too fast to read | Fixed | Fixed: the name is there for 4 s | Fixed for the world's name; the loading screen stays fast |
| What the game is | Only the tip says it | Shown, then said | Not said |
| Title and mood | A little | The title, the music and the board's own sounds | The world's mood; the game's name gets no moment |
| Sound | Silent, or music over a loading screen | World 1's music, from the title into Level 1 | The world's opening sound |
| Skip | Nothing to skip to while it loads | A tap | A tap |
| Animations removed | The finished screen, held | The finished page, held for 2 s | The finished note, held |
| Later starts | Slower every time, or two versions of one screen | As today | As today |
| Google's consent form | Over it, as today | Before it: the title waits for the answer | Before it |
| The studio mark (A-60) | On it | On the loading screen, as planned; not on the title | On the loading screen |

**Why B.** It is the only one that answers all three complaints. It shows the very capture the
player makes a second later: Level 1 opens with three red dots round a blue one, and its first
move closes that ring. A says too little for the time it takes. C shows the map before it means
anything, and spoils the moment after Level 1 when the map opens for the first time.

**What it costs.** Level 1 comes 3.8 s later, once in a player's life with the game.

## The way Pinfold does it

**The title page** shows once, on the very first start, between the loading screen and Level 1.
The loading screen's icon gives way to a page of squares, and its name grows into the title. A blue
dot lands, three red dots land around it, and a fourth closes the ring: the capture, as on the
board. "Ring their dots before they ring yours." writes in under the name. It sits for a moment,
then Level 1 fades in.

- **When.** Only when the app would open Level 1, no game of it is saved, and the title has never
  shown. The game saves that it has shown before it starts, so closing the app part-way counts.
  Every later start goes as it does today. A game Android restores has no loading screen, and no
  title either.
- **The first tap the game asks for is still a move on the board.** The title asks for nothing. A
  tap anywhere during it skips to Level 1 at once, and that tap is not a move. Back closes the app,
  as on the loading screen.
- **Google's consent form comes first.** The loading screen waits for it as it always does
  ([flows.md, "First launch"](flows.md#first-launch)). The title starts once the loading screen may
  leave, so the form is never over the title, and no answer cuts the title short.
- **The loading screen on the first start has no tip.** The title's line takes its place; a tip that
  goes after half a second is what testers complained about.
- **The studio mark** goes on the loading screen (A-60) and leaves with its icon. The title page
  belongs to the game alone (decision 0052).
- **Sound.** World 1's music starts with the title and runs on into Level 1 without a break. The
  dots and the ring sound as on the board. The loading screen stays silent. No vibration: the
  player has touched nothing.
- **With animations removed** the finished page shows at once, stays 2 s and gives way to Level 1.
- **TalkBack** reads "Pinfold. Ring their dots before they ring yours." once. With TalkBack on, the
  page stays 5 s, so it can be read to the end; a double tap skips it.
- **The look** is always Notebook's, light or dark with the phone: a new player has no other theme.
- **Every screen size.** On a short phone the squares shrink from 52 to 40 dp and the name from 76
  to 64 sp. On a phone held sideways the picture goes left and the words right of it.
- **Large text.** The words grow only as far as the page has room for them.
- **A phone turned during it** draws the page the other way round, and it plays on from where it was.
- **To see it again** on a debug build: Settings, the developer menu, **Show the first start again**.
  The campaign progress and the saved level go, as for a new player.

**Card:** A-67 builds it.
