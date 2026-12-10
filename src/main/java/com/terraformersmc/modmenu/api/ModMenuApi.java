package com.terraformersmc.modmenu.api;

/**
 * Compile-only copy of Mod Menu's API interface, with the same name and method as the real
 * one. It is not packed into the mod's jar: at runtime Mod Menu's own class is used.
 */
public interface ModMenuApi {
	default ConfigScreenFactory<?> getModConfigScreenFactory() {
		return screen -> null;
	}
}
