# Snowshift · Aurora Rush
A two-lane downhill arcade game. Dodge pines by switching sides, jump pink rails and chain clean passes for bonus points.

**[Android v0.19 · SmartSpectra setup and signal guide](android/README.md)** — blink to switch lanes, smile to jump. Torch adds a white screen border for low light. Base speed reaches its cap at 50 seconds.

## Play
Open docs/index.html locally or use [the browser edition](https://mizzen-studios.github.io/snowshift/). No install, camera or API key. Tap Switch or Jump, or use either arrow key to swap lanes and Space to jump.

This is the touch and keyboard version. The separate Android prototype uses SmartSpectra blink and expression events. Browser play does not demonstrate live camera detection.

## v0.15 — deeper course and power-ups
Obstacles, track edges and pickups share a distance-based perspective projection. Up to 240 world metres are visible, fading in at the horizon instead of spawning near the rider. Pace rises from 65 to 122 km/h; speed boots add a five-second 28% boost. Pink ramps launch an automatic super-jump, cyan S shields absorb one hit, and purple gems award 250 points. A safe gap separates every obstacle row.

Sound effects are original procedurally generated filtered-noise foley (no music, samples, or external audio requests). SFX can be muted. Gameplay and boost timers freeze on pause or when the page is hidden.

## Regression checks
With Node.js, Playwright and Chromium installed, run `node tests/gameplay.cjs`. The local harness checks projection, preview distance, progression, every pickup, collisions, pause, restart and a five-minute simulation. Its camera events are test doubles, not physical SDK evidence. Override the Chromium executable path in the harness for your environment. Physical Android camera and audio performance remain to be checked.

## Aurora Link · v0.19
The opening pine is on the left. Switch right once 0.25–0.90 seconds before the marked gate for Perfect Line (+150), then jump the next rail to link (+250). No ramp between these two. Stay safely in the correct lane without switching for +50 on a marked gate. Timing bonuses never cost lives. In camera mode only a blink switch and smile jump qualify for the link. Ordinary spontaneous blinks can still steer the rider.

B / S count detected blink and smile events during the run. The second line distinguishes actual moves from cooldown or airborne attempts, manual controls and auto ramps.
