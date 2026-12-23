package com.meepoffaith.hextraspells

import com.meepoffaith.hextraspells.init.Patterns
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.ResourceLocation
import org.slf4j.LoggerFactory

object HextraSpells : ModInitializer {
	const val MOD_ID: String = "hextraspells"

	private val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
		Patterns.init()
	}

	fun id(path: String): ResourceLocation
		= ResourceLocation(MOD_ID, path)
}
