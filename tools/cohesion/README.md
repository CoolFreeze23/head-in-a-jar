# Cohesion walker

Use this test to find clicks that leave players wondering whether anything happened. Each row tries one action
with a particular body, item and target. A jar tapping a machine with an empty hand and a pilot tapping the
same machine with a tool are two separate cases.

The development client (`tools/smoke.sh`) sets up the scene with server commands. It performs the action through
the player's bindings (`key use`, `key attack` and `sneak`), including rebound keys. A row can set the off hand
and sneaking state as well as the main hand.

## Files

| File | What it is |
|---|---|
| `pairs.tsv` | The pairs, one per line: `id item offhand sneak form target setup outcome effect lang_key code_ref surprise`. `outcome` is the predicted result (`works`, `refuses`, `nothing`, `misrouted`, `unclear`, or `unpredicted`). |
| `setup.json` | How each `form`, `target` and `setup` value becomes script lines. Its `_doc` entry lists the tokens and fields. |
| `gen_walk.py` | Writes the scripts `walk-NN.txt` and `walk-index.tsv`, and lints them. |
| `walk-00.txt` | A short proof batch, one pair for each kind of set-up. Run it first after any harness change. |
| `walk-01.txt` ... | The full walk, in batches that each fit well inside the client's 15-minute limit. |
| `walk-index.tsv` | For every pair: which batch and spot it is walked in, the form the pre-check expects, and any note on where the set-up only approximates the row (or why the row cannot be set up). |
| `collect.py` | Reads the run reports and writes the results table and summary. |

## Generate

```bash
python tools/cohesion/gen_walk.py --lint      # regenerate every batch and lint it
python tools/cohesion/gen_walk.py --list      # how each pair resolves
python tools/cohesion/gen_walk.py --only P001,P099 --lint   # walk-only.txt with just these pairs
```

Adding a pair is one line in `pairs.tsv`. If its `target` or `setup` text is new, add it to `setup.json` (or reuse an
existing wording). A pair whose wording is not mapped is listed as unreachable with the reason, and is not walked.

The lint parses every generated line against a table of the harness verbs and their arguments. It also checks the
server commands used, bracket and quote balance in NBT, `headinajar:` ids against the mod's lang file, and jar
module, mecha frame, mecha module and gene names against the mod's enums. Scripts must be LF; the lint checks that.

## Run

One batch per client run:

```bash
bash tools/smoke.sh tools/cohesion/walk-00.txt
cp -r run-smoke/smoke-out /d/cohesion-runs/walk-00      # keep each batch's report and screenshots
cp build/smoke.log /d/cohesion-runs/walk-00/smoke.log   # optional: lets the collector attribute exceptions
```

The runner tests each pair on a separate patch of a flat survival world, 24 blocks from the next pair. It follows the same sequence each time.

1. Write `PAIR <id> begin`.
2. Build the scene and put the player in the form specified by the row.
3. Aim, equip both hands and record the state (`riding PRE-<id>`, `inspect me`).
4. Write `PAIR <id> act`.
5. Click.
6. Save `screenshots/cw-<id>.png`.
7. Record the state again and write `PAIR <id> end`.

The reset that follows kills the player (a real death puts every form back to a whole body, and the inventory is
kept and then cleared), removes every entity on the spot, clears its blocks, and checks the form (`riding RESET-<id>`).

## Collect

```bash
python tools/cohesion/collect.py /d/cohesion-runs/walk-01 /d/cohesion-runs/walk-02 ... OUTDIR \
    --log /d/cohesion-runs/walk-01/smoke.log --previous OLD/cohesion-results.tsv
```

`OUTDIR` gets `cohesion-results.tsv` (one row per pair), `cohesion-results.md` and `screenshots/`. The Markdown report counts results, lists clicks with no effect and flags outcomes that differed from the prediction.
With `--previous`, it also lists fixes, regressions and new cases. `screenshots/` holds copies of the shots of pairs that did nothing,
glitched or differed from the prediction.

Observed outcomes:

| Outcome | Meaning |
|---|---|
| `works` | A change of world, inventory, form, vehicle or a screen. |
| `refuses` | A message (action bar, chat or title) and no change. The text is matched to a lang key where possible. |
| `feedback` | Only an arm swing, a sound or a particle. Something answered, but nothing changed and nothing was said. |
| `nothing` | The harness recorded `NOTHING`. |
| `glitch` | An exception, no record of the click (a crash or time-out), or the form left wrong after the reset. |
| `unreached` | The set-up did not produce the expected form, so the click was not the one the row means. The pair is not judged. |

The collector also reads plain harness reports without `PAIR` markers. It then lists every input it finds with its
outcome, which is a quick way to read any smoke report.
