[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/release-0.7.2.md)

# What's new in 0.7.2 · The moments

[New](#new) · [Changed](#changed) · [Fixed](#fixed) · [Updating](#updating)

Staff earn promotions by completing tasks and attending a Performance Review. They can join the Board in a short ceremony, file grievances over neglect and go on strike when it affects the whole site.

## New

- **Grades.** Site staff climb by tasks: Intern, Associate at 50, Senior Associate at 300, Team Lead at 1,000. Higher
  grades work faster, Senior Associates and Team Leads carry half again, and a Team Lead makes staff within 8 blocks
  work 10% faster. The badge shows it: brass stripes, a gold card for a Team Lead, and a small navy tie.
- **The Performance Review.** A grade takes effect only when someone presses **Review** on the Time Clock's Roster:
  one Paper becomes a slip with the tasks, the days unpaid, strengths ("punctual, warm"), areas for growth ("hands")
  and a rating. Once a day, +5 morale, and a review can skip grades.
- **Promotion to the Board.** Hold an empty jar in your off hand and use the Surgical Saw on your own Team Lead. In
  eight seconds DOLORES makes the offer aloud, your staff turn to watch, the candidate nods, confetti falls, the jingle
  plays, and you keep both halves: the head, and the body standing as a host already half synced to you.

  <img src="../../images/promotion.gif" width="420" alt="First person, a Surgical Saw in hand and an empty jar in the off hand, at a work site with a llama, a chest and a Time Clock: a working cow with a gold-edged staff badge turns round to face the camera and nods, teal and gold confetti bursts over its head and flutters down past its face, its head flies out of its neck toward the camera and into the jar in a white puff, and the headless body stays standing beside the llama">

- **Promoted heads make half again** at a Cerebral Array (a cow 15, a villager 60, an evoker 180), three to an Array.
- **Grievances.** Staff under 15 morale at two dawns running file Form 66-G: a stamp, a sigh, and they turn to face
  the wall and stop work until their morale is back to 40. A cake does it nicely, and living staff now take cake too.
- **Strikes.** A neglected site walks out at dawn: a ring of picket signs round a red-lit Time Clock, chanting. The
  Union Rep in a red rosette has the demands: back pay in the Pay Drawer, then a cake. Never in a world's first week.

  <img src="../../images/strike.gif" width="420" alt="First person behind the Union Rep, a villager holding up a WARMER BROTH sign in a ring of striking staff round a Time Clock with a red lens and a card on its bell; a cow with MOO, a sheep with THE JAR IS NOT AN OFFICE and a llama with FAIR WAGES strapped to their backs; the ring chants, the signs bob and &quot;Warmer broth now!&quot; floats over the Rep; then a cake from the player's hand, green sparkles, every sign comes down and the staff leave the ring for work, a zombie in a Hard Hat walking past the camera">

- **The Board's "unionise" motion** now does something, when it honestly carries near a site that already meets
  the strike test: the staff walk out at once.
- **The Spider Walker's legs find their own footing.** Each foot reaches for the block under it, up walls and down
  steps, and lands with a metal thump.

  <img src="../../images/spider_walker_legs.gif" width="420" alt="Side by side, the same Spider Walker run before (left) and after (right): it walks up to a stone wall, climbs its face and over the top, and goes down a flight of stone steps onto a stone floor; on the left the legs swing in a fixed rhythm whatever is under them, on the right each foot reaches for the block beneath it, the legs fold up the wall and step down the stairs one by one">

- The project README is now [available in Brazilian Portuguese](../../../README.pt-BR.md).
- Seven advancements, five memos, three handbook entries and two Safety Placard notices ("STRIKES WILL BE MET WITH
  CAKE", "CAKE RESOLVES MOST GRIEVANCES").

## Changed

- **Sorting cards printed from 0.7.2** can name up to 9 items a Drop-Off, as many as the worker's grade can read.
  Cards printed before keep working as they did.

## Fixed

- **Portuguese text:** Away Day no longer shares Orientation Day's name, the Hopper's ejection letter and the Body
  Locker's lines agree in gender, the Collar Cam has one name, and the company is Noggin & Sons everywhere.
- **Portuguese Safety Placards 0, 2, 3, 4 and 6** no longer run off their boards.
- **The Spider Walker** no longer crashes into the walls and stairs it climbs: a shell crashes only into what it can
  neither step up nor climb.

## Updating

- A 0.7.2 game can join a 0.7.1 server; a 0.7.1 game cannot join a 0.7.2 server. Update both.
- Staff hired before 0.7.2 start as Interns and keep their completed tasks. A long-serving employee may show “Review due” on day one.

<details><summary>Full details</summary>

**Grades**

| Grade | Tasks | Work speed | Filters a stop | Carry | Wage |
|---|---|---|---|---|---|
| Intern | 0 | x1.0 | 1 | as its species | x1 |
| Associate | 50 | x1.1 | 3 | as its species | x1 |
| Senior Associate | 300 | x1.2 | 6 | half again | x1 |
| Team Lead | 1,000 | x1.3 | 9 | half again | x2 |

- A task is a haul trip, 8 crops or 4 animals, a hostile seen off or an hour on guard. Tasks counted since 0.7.0
  count.
- The Team Lead's 10% is for staff of the same site within 8 blocks, and two Team Leads do not add up.
- A worker due a review keeps working at its old grade and says "Still waiting on that review." now and then.
- Carrying half again is for hauling and sorting.

**The Review**
- The employer or someone they trust presses it, with the worker loaded and on that clock, once a day.
- The rating: "Placed on a Performance Plan" if it filed a grievance since its last review; else "Exceeds
  Expectations" at 100 tasks or more and Engaged, "Meets Expectations" at 25 or more, else "Needs Improvement". A
  review with nothing since the last still prints: "HR appreciates the effort."
- The Roster shows each worker's grade beside its name and "Review due" in its status; Review and Promote are the two
  small buttons on its row.

**Promotion to the Board**
- Only your own Team Lead, with an empty jar big enough for its head. Never a creature with a vanilla name tag, a
  boss, another player's staff (trusted players may review, not promote), and never during a strike.
- The candidate cannot be hurt during the ceremony ("HR has asked for quiet.").
- Never while a Separation Chair within 32 blocks is operating. A chair that starts during the ceremony stops it before
  the cut with nothing spent ("The Board will reconvene. Nothing was spent."), or silences what is left of it after.
- Walking more than 16 blocks away, or the candidate unloading or dying, stops it the same way.
- The head keeps its file, grade and tasks, with "Promoted to the Board" on its history. The body keeps no file: it is
  a plain host at 50% sync or more with the handshake done ("%s's body remembers its training."). The lanyard and a
  Hard Hat come back to you.
- A creature that is all head (a slime, a bee) goes to the Board whole: "There is no body to keep."
- A seconded Team Lead: press **Promote** on its Roster row within 8 blocks of the clock. It walks to the clock, the
  same ceremony plays there, and the collar unclips the jar into your hands; the body stays with the empty collar.
- At a Cerebral Array the first three promoted heads make 1.5 times their species' rate; a promoted head counts as one
  head toward a Board Meeting.

**Grievances**
- Site staff turn to the nearest wall within 4 blocks and stand; a head on a plinth turns away and stops turning to
  people. It ends at 40 morale: "Grievance withdrawn. Form 66-G has been shredded."
- A cake on a living member of staff: +40 morale, once a day.
- An Employee Mount's villager has its grievance on file after three days unpaid (it already faced the wall), and it
  is withdrawn when it is paid. Its bonus and complaints are as they were.
- With morale switched off there are no grievances and no strikes.

**Strikes**
- The test, at each Time Clock's dawn: half or more of the staff that can strike (two at least) under 40 morale, or
  any two unpaid two dawns running. Interns, wolves and Nitwits never strike.
- Strikers stand in a ring 3 to 5 blocks from the clock, never inside a block and never breaking anything; they hurt
  nobody. Bipeds hold their signs, four-legged staff wear them on their backs, secondees have them taped to the jar.
- A chant every 20 seconds, in each striker's own voice, while no Separation Chair near by is operating.
- Back pay: each striker's wage for every dawn it went unpaid, up to 7. Pay it into the Pay Drawer, then use a cake on
  the Rep: "Terms agreed. Back pay settled. There will be cake." Everyone goes back at 50 morale.
- A cake without the back pay is eaten anyway: "A pizza party is not a pay rise."
- Left alone for three loaded days, it collapses: everyone at 20. No new strike at that clock for three days.
- While it lasts the site hires nobody, takes no cards, and strikers cannot be let go, whistled, recalled or promoted.
  An Employee Mount on the site turns to the wall in solidarity ("Dental now.").
- The Board: when a vote on "unionise" really carries, every clock within 48 blocks of the Array whose site meets the
  test walks out, and the vote's line gives the real count.

**Also**
- New server values: `staff.promotion`, `staff.promotedArrayCap`, `staff.promotedArrayBonus`, `staff.strikes`,
  `staff.boardUnionises`.
- Advancements: Constructive Feedback, Middle Management, Promoted to the Board, Let Them Eat Cake, Industrial Action,
  Collective Bargaining, Pizza Party (hidden).
- New sounds: "Staff chants", "Union Rep accepts terms", "Staff files a grievance", the Spider Walker's foot thump, and
  DOLORES's two ceremony lines in English and Portuguese. Nobody has listened to the chant, the cheer or the stamp in
  the game yet.

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/release-0.7.2.md)
