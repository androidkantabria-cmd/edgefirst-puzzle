package com.example.puzzle.audio

expect object PlatformSound {
    fun playSnap()
    fun playComplete()
    fun playPick()
    fun playDropInBox()
    fun playGroupMerge()
    fun playEdgeFrameDone()
}
