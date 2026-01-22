package com.sh20fk.triadamira.client;

public final class DialogueRenderState {

    public static final DialogueRenderState INSTANCE = new DialogueRenderState();

    public static boolean isInDialogue = false;

    private DialogueRenderState() {
    }

    public boolean shouldHideHUD() {
        return isInDialogue;
    }

    public boolean shouldHideCrosshair() {
        return isInDialogue;
    }
}
