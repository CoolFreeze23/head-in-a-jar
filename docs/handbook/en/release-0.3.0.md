[Head in a Jar](../../../README.md)  /  [Player handbook](README.md)  /  [Release notes](releases.md)  ·  [Português (Brasil)](../pt-BR/releases.md)

# What's new in 0.3.0 · Fair warning

[New](#new) · [Changed](#changed) · [Fixed](#fixed)

A glowing line shows what you’re lifting with Telekinesis. Your jar warns you when the glass is close to breaking.

<img src="../../images/telekinesis.gif" width="600" alt="Seen from behind and to one side, a jar lifts a cow on a glowing line, swings it round in front of itself and throws it">

## New

- **Telekinesis you can see.** A held creature, item or block hangs in front of the jar on a glowing line and swings
  with its weight. The ability key sets it down, attack throws it.
- **Light and sound.** Look for new effects when you swap between head and body, fire the Lacrimal Laser or link two Tesla Nodes. A guardian turret now shows its lock beam. Most of these effects have their own sounds.

  <img src="../../images/laser.gif" width="420" alt="Side on, close: a jar weeps a thin green beam onto a pig four blocks away, which flashes red; twice">

- **Warned before it costs you.** A jar's glass says every knock it takes and warns at the last ones before a hit is
  a real death.

## Changed

- **More clicks answer.** The company's items used at nothing or on a colleague say where they go, and a friend you
  trust can top up your jar.
- **Hosts ride at a sensible pace.** A ridden cow, pig or other land creature now tops out near a sprint (a cow was
  nearly twice that).

  <img src="../../images/ride.gif" width="420" alt="A jar riding a headless cow across a field, seen from a few blocks behind and above, ground and sky in frame">

## Fixed

- **The Neural Handshake now always starts when you first board a host** (it used to be skipped now and then), and
  the screen says the host's legs wait until it is done.

  <img src="../../images/handshake.gif" width="420" alt="From behind a jar on a headless enderman: a cyan ring closes on a white circle in the upper part of the screen, with the handshake's caption under it">

- **Hitting your own placed head** no longer cracks it.
- **The chair:** a seated patient can reopen the panel with use, and DOLORES says so truly when your head is piped to
  a Cradle instead of the tray.

<details><summary>Full details</summary>

**Telekinesis**
- The held thing hangs out in front of the jar where you can see all of it, and lags behind with its weight.
- The hold says why it ended when it runs out of charge or reach. A grab that fails says why (too heavy, a boss, a
  machine, nothing in reach).
- Lifting another player, their placed head or their body takes their trust: `/headoffice trust add`.

**Effects**
- `screenShake` in the client config (0-100) sets how much they may move the camera; the photosensitive option turns
  it off.

**Warnings**
- A head left near fire, a jar smashed by a mob and a wrecked mecha all say what happened (a wrecked mecha throws you
  clear).
- The Syringe never takes a creature's last health, and a printed body that has to wait for you says so.

**Clicks**
- A friend you trust can top up your jar with a Saline Bottle or a Glass Patch.
- Clicks while plugged into a Neural Socket say how to unplug.

**Riding**
- Horses and the other vanilla mounts are unchanged.

</details>

---

[Player handbook](README.md) · [Release notes](releases.md) · [Português (Brasil)](../pt-BR/releases.md)
