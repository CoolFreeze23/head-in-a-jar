[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  ·  [Português (Brasil)](../pt-BR/payroll.md)

# Staff files, pay and lanyards

Identify an employee, read the lanyard and find out when you owe back pay.

*"We do not lose staff. We occasionally misplace them."*

![Turning from the grass onto a placed cow head in its jar: Jade shows "Jarred Head", "Title: Canteen Supervisor", "No. 0001 · Livestock · Dev's staff", "Bessie (Cow)", "Morale: Content", "Lunch: 0 mB" and "Not on lunch. It looks at you." to its employer](../../images/jade_staff.gif)

A creature gets a **staff number** and a **Personnel File** on first contact with the company. Taking a sample counts, including with a Leech Jar or Hemo-Syringe. So do using the saw, placing a jarred head, fitting one to a station and placing a Utility Shell. Taking a sample alone gives the creature a file without putting it on your payroll.

- **Identity.** HR pads short numbers with zeros, from 0001 to 9999. Longer numbers print in full. HR also assigns a name from a list in your language.
- **Department.** Species determine most assignments. The departments are Livestock, Field Office, Logistics, Security, Night Shift, Facilities, Accounts, Legal, Sales, Marine Division, Demolitions and Senior Management. Heads at a Cerebral Array sit on The Board. Utility Shells come from the Temp Agency. Creatures without a matching department go to General Staff.
- **History.** The file lists the employer, starting day and last eight entries, such as “Sampled day 3.”, “Jarred day 5.” and “Put on the payroll by Steve day 6.”

DOLORES announces your first registration. For a cow with number 0001, she writes “Staff No. 0001 (Cow) has been entered in the register. We do not lose staff. We occasionally misplace them.”

- **Who employs it:** whoever sawed it (head or host), placed its head, fitted it to a station or put the shell down.
  A creature that was only sampled works for nobody. Heads and hosts from worlds before 0.6.0 are put on file the first
  time they load, with "Registered retroactively"; a Turret Pedestal's owner employs its head, everyone else's is
  "on file" until it is fitted or paid again. Nothing about how a Turret, Array, Mount or Socket works changes.
- **Jade** shows anyone "No. 0012 · Livestock · Steve's staff" (or "Employer: on file") on a creature, a placed head
  or a station; the name, "Bessie (Cow)", only to the employer and players they trust.
- **Hatched on site:** a sniffer egg that hatches inside one of your Time Clock sites (see [The
  workforce](workforce.md)) hatches onto the register: the snifflet has a number and a file at once, "Hatched on site,
  day 12.", with whoever set the egg down as its employer, and is on **Work Experience** ("No. 0042 · Field Office ·
  Work Experience" on Jade) until it grows up, 40 minutes later. The Lanyard still refuses it as a baby. Hired within a
  day of growing up, it starts as an Associate: "Work Experience complete, day 15. Joined as an Associate." An egg
  brushed out of a warm ocean ruin says "Excavated. Provenance: before records began." The first of those to hatch on a
  site in a world is **Staff No. 0000**: "Joined: before records began. Previous employer: unknown." HR did not issue
  the number and never issues it again; when it dies its employer is told "There was only ever one." Advancement
  **Before Records Began**.
- **Hydrated on site** (with Vanilla Backport): a ghastling from a dried ghast made of a staff member's tears, or out
  of a Life Support Cradle, is on file at once, on Work Experience ("Hydrated day 14, from the tears of Gerald
  (Ghast)."), its employer whoever set it down; a dried ghast with no donor only on its placer's site, as an egg. With
  no player in sight it shadows the nearest grown creature it can see; if that is your worker with a Job Card, after
  half its childhood it has learnt the job ("Shadowed Bessie (Cow), Farming. Grown up day 9."), and hired within a day
  of growing up it joins as an Associate and keeps it (**Graduate Scheme**). Jade: "Graduate. Shadowing Bessie (Cow).
  Not on the payroll." Zombies and golems are never shadowed.
- **The file card:** **Sneak** and **Use** a placed head with an empty main hand (whatever is in your other hand): its
  number, name, species, department, employer, the day it joined, morale, wage, jar, genes and history. Its employer, or
  someone they trust, can rename it there (16 characters; the name lives in the file and is never a name tag, so it
  never stops the saw). Anyone else: "Bessie reports to Steve. Ask them to trust you."

![From 10 blocks, two players' staff side by side: on the left a Turret Pedestal and two paid plinth heads (bowls at their front corners) wearing blue badges, on the right two more and a Turret wearing red ones](../../images/badges_teams.gif)

- **Pay:** a placed head is a **trophy** until someone pays it by hand. **Use** its wage on it (wheat for a cow, a
  carrot for a pig, rotten flesh for a zombie; the card says which) and it is on the payroll: "Bessie is on the
  payroll. Wages at dawn, from a chest beside it." The payer is its employer. From then on, at each dawn it takes one
  wage from a chest, barrel or anything that holds items touching its plinth: paid, a clink and a green sparkle;
  unpaid, a sigh and a grey puff, and the first time ever, DOLORES: "Payroll was short this morning. Bessie noticed.
  Bessie will remember." A head that was away (unloaded) for days takes one wage when it comes back, never more. Paying
  twice in a day: "It was paid today." The wrong wage: "Bessie is paid in Wheat. HR has the paperwork." Creatures that
  want nothing (a slime, a ghast) count as paid and cannot be hired by hand: "A Slime draws no wage. HR files it as a
  trophy." A trophy never takes anything from a chest beside it.
- **Scrip** (with Vanilla Backport): Noggin & Sons Scrip, four from Paper and a copper nugget, is a wage that is not a
  wage ("Accepted at the company store. There is no company store."). A head whose wage is missing from the chest
  beside it, or a worker whose wage is missing from the Pay Drawer, takes one Scrip at dawn instead: it counts as paid,
  but costs 3 morale where a wage gives 10. On the third dawn running it asks, in its own noise, "Where is the company
  store?" A copper golem paid in Scrip gets its 10 anyway: "It is paid in copper either way. It has not noticed."
  Scrip by hand is refused ("Scrip goes in the drawer. Even HR will not hand it over in person."), and so is Scrip for
  the union (see [Strikes](careers.md#strikes)). Eight staff paid in Scrip on one dawn: **Truck System**.
<img src="../../images/copper-scrip.gif" width="480" alt="Dawn by the Time Clock: a cow and copper golems on staff, no wage in the Pay Drawer; &quot;Paid in Scrip.&quot; floats over the cow and &quot;Paid in Scrip. It is paid in copper either way. It has not noticed.&quot; over a copper golem, the lines stacked clear of each other">
- **Villager heads** are never paid by hand: an emerald in hand still trades. A villager head, or a creature that
  wants no wage, is hired by lunch instead (see [Heads at work](desk-jobs.md)).
- **Morale**, for heads on the payroll: they start at 50, gain 10 for each paid dawn (to 100) and lose 15 for each
  unpaid one. 75 and over is **Engaged** (the head tips up a little and bobs more), 40 to 74 **Content**, under 40
  **Disengaged** (it sags and turns a little away from you); under 15 at two dawns running it files a **Grievance**
  (see [Grievances](careers.md#grievances)). Morale changes how a fed head works (see [Heads at work](desk-jobs.md)).
  An Employee Mount's villager shows a band read from
  its pay record (paid today and yesterday Engaged, paid today Content, unpaid one or two days Disengaged, three or more
  Grievance); nothing about the Mount changes. The server value `staff.morale` turns morale off.
- **The copper workforce** moves morale too (with Vanilla Backport), for living staff and heads alike: paid in Scrip
  -3 at dawn instead of +10; rust-proofed with honeycomb +10, once (an axe takes the wax off, -10, or scrapes a stage,
  -5); the Poppy Commendation on a copper golem's antenna +5 a dawn; each wild copper golem that moved things within 8
  blocks since yesterday -2 at dawn, 4 at most (server value `staff.automationMorale`); and the site's Mascot: Crunch
  Week -2 a dawn, Wellness Week +2, the Employee of the Month +5 and everyone else -1 (see [The
  Mascot](careers.md#the-mascot)). In Uniform is +2 a dawn, with no other mod (see [The Hard Hat](workforce.md#the-hard-hat)).
- **Lanyards:** a head on the payroll, and every Turret Pedestal, Employee Mount, Neural Socket and Cerebral Array with
  a head in it, wears a small badge in its employer's scoreboard team colour, or the company's teal. The client value
  `lanyards` hides them.
- **Leaving:** when a host or a Utility Shell with an employer dies, the employer (only) gets one line in chat, or at
  their next login: "[Exit Interview] Bessie (Cow), Livestock, 12 days: 'Moo.' Reason for leaving: fell from a high
  place." The reasons: a fall, lava (or fire), drowning, an explosion, "management" (killed by its employer), the name
  of whatever killed it, "natural wastage" (a host that rotted away) or "a workplace incident". A **Condolence Card**
  drops where it happened: "HR is sorry for your loss of Bessie. The desk will be cleared by Tuesday." In lava or the
  void it is lost with everything else. A host farm sends a line for every host that rots away. A copper golem on staff
  that turns into a statue has not died: it has retired (see [Retirement and the
  pension](careers.md#retirement-and-the-pension)).

---

← [Collect and display heads](heads.md) · [Player handbook](README.md) · [Assign a desk job](desk-jobs.md) →
