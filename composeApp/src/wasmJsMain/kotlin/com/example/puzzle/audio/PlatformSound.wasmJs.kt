package com.example.puzzle.audio

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(startFreq, endFreq, durationSec, gainVal) => {
        try {
            const Ctx = window.AudioContext || window.webkitAudioContext;
            if (!Ctx) return;
            if (!window.__museoAudioCtx) window.__museoAudioCtx = new Ctx();
            const ctx = window.__museoAudioCtx;
            if (ctx.state === 'suspended') ctx.resume();
            const now = ctx.currentTime;
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.type = 'sine';
            osc.frequency.setValueAtTime(startFreq, now);
            osc.frequency.exponentialRampToValueAtTime(endFreq, now + durationSec);
            gain.gain.setValueAtTime(gainVal, now);
            gain.gain.exponentialRampToValueAtTime(0.001, now + durationSec);
            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.start(now);
            osc.stop(now + durationSec);
        } catch (e) {}
    }"""
)
private external fun jsPlayTone(startFreq: Double, endFreq: Double, durationSec: Double, gainVal: Double)

actual object PlatformSound {
    actual fun playSnap() {
        jsPlayTone(520.0, 780.0, 0.05, 0.14)
    }

    actual fun playComplete() {
        jsPlayTone(523.25, 783.99, 0.18, 0.16)
    }

    actual fun playPick() {
        jsPlayTone(290.0, 370.0, 0.025, 0.08)
    }

    actual fun playDropInBox() {
        jsPlayTone(220.0, 140.0, 0.04, 0.10)
    }

    actual fun playGroupMerge() {
        jsPlayTone(440.0, 660.0, 0.06, 0.12)
    }

    actual fun playEdgeFrameDone() {
        jsPlayTone(587.33, 880.0, 0.14, 0.14)
    }
}
