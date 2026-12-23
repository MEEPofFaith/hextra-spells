package com.meepoffaith.hextraspells.init

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.OperationAction
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.lib.hex.HexActions
import com.meepoffaith.hextraspells.HextraSpells
import com.meepoffaith.hextraspells.casting.actions.spells.OpConstructBlock
import net.minecraft.registry.Registry

object Patterns {
    fun init(){
        register("construct_block", HexDir.EAST, "awaqeeeeedewawa", OpConstructBlock)
    }

    private fun register(name: String, startDir: HexDir, signature: String, action: Action){
        Registry.register(
            HexActions.REGISTRY, HextraSpells.id(name),
            ActionRegistryEntry(HexPattern.fromAngles(signature, startDir), action)
        )
    }

    private fun register(name: String, startDir: HexDir, signature: String): HexPattern {
        val pattern = HexPattern.fromAngles(signature, startDir)
        Registry.register(HexActions.REGISTRY, HextraSpells.id(name),
            ActionRegistryEntry(pattern, OperationAction(pattern))
        )
        return pattern
    }
}
