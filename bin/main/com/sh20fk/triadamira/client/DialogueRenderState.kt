package com.sh20fk.triadamira.client

object DialogueRenderState {
    var isInDialogue = false

    fun shouldHideHUD(): Boolean = isInDialogue
    fun shouldHideCrosshair(): Boolean = isInDialogue
}
