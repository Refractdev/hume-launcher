"""Original, deterministic Hume UI tones. No extracted Apple or Android recordings."""
import math
import struct
import wave
from pathlib import Path

out = Path(__file__).resolve().parents[1] / "assets" / "sounds"
out.mkdir(parents=True, exist_ok=True)
for name, duration, start, end in [("focus", .065, 790, 520), ("select", .11, 560, 960), ("back", .09, 650, 370)]:
    rate, phase, samples = 24000, 0.0, []
    for i in range(int(duration * rate)):
        t = i / rate
        phase += 2 * math.pi * (start + (end - start) * t / duration) / rate
        envelope = min(1, t / .004) * math.exp(-t / (duration * .25))
        signal = (math.sin(phase) + .15 * math.sin(phase * 2.01)) * envelope * .24
        samples.append(struct.pack("<h", round(signal * 32767)))
    with wave.open(str(out / (name + ".wav")), "wb") as audio:
        audio.setnchannels(1)
        audio.setsampwidth(2)
        audio.setframerate(rate)
        audio.writeframes(b"".join(samples))
