package com.arctic.yourmod.client;

/**
 * Combat / render modules only apply while the user is signed in via the client GUI.
 */
public final class ClientModuleGate {

    private ClientModuleGate() {
    }

    public static boolean effectsEnabled() {
        return TomiClientSession.isLoggedIn();
    }
}
