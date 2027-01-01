"""Regenerate CubeList's original, non-musical interface sounds. Python 3.9+."""
from math import exp, pi, sin
from pathlib import Path
from random import Random
import struct
import wave

RATE = 44100
DIR = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"


def sound(name, length, events):
    # Each event: start (s), duration (s), gain, starting frequency, pitch change,
    # and noise mix. No external samples, music or downloaded assets.
    frames = [0.0] * round(length * RATE)
    rng = Random(713)
    for start, duration, gain, freq, delta, noise in events:
        first = round(start * RATE)
        size = min(round(duration * RATE), len(frames) - first)
        filtered = 0.0
        for i in range(size):
            t = i / RATE
            x = i / size
            phase = 2 * pi * t * (freq + delta * x * 0.5)
            filtered += 0.31 * (rng.uniform(-1, 1) - filtered)
            signal = (1 - noise) * sin(phase) + noise * filtered
            env = min(1, t / 0.004) * (1 - x) ** 2 * exp(-1.7 * x)
            frames[first + i] += gain * signal * env
    scale = 0.62 / max(map(abs, frames))
    pcm = b"".join(struct.pack("<h", round(v * scale * 32767)) for v in frames)
    with wave.open(str(DIR / (name + ".wav")), "wb") as out:
        out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        out.writeframes(pcm)


def main():
    DIR.mkdir(parents=True, exist_ok=True)
    sound("sfx_click", 0.072, [(0, .07, 1, 1040, -650, .47)])
    sound("sfx_write", 0.097, [(0, .06, .9, 410, -190, .75),
                              (.025, .07, .4, 950, -580, .65)])
    sound("sfx_paste", 0.19, [(0, .165, 1, 330, 580, .48),
                             (.068, .12, .5, 745, -350, .8)])
    sound("sfx_strike", 0.21, [(0, .18, .85, 455, 500, .28),
                              (.04, .165, .4, 1170, -510, .56)])
    sound("sfx_finish", 0.52, [(0, .46, .8, 340, 1940, .16),
                              (.09, .42, .35, 1050, 750, .76)])
    # A robot-like, nonverbal chirp for the animated assistant.
    sound("assistant_voice", 1.10, [(0, .28, .82, 725, 410, .2),
                                     (.18, .26, .57, 990, -260, .26),
                                     (.41, .19, .75, 620, 560, .19),
                                     (.60, .45, .84, 1070, -530, .21)])


if __name__ == "__main__":
    main()
