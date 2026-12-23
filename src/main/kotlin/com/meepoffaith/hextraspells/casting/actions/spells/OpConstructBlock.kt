package com.meepoffaith.hextraspells.casting.actions.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadBlock
import at.petrak.hexcasting.api.casting.mishaps.MishapLackingHotbarItem
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.ktxt.UseOnContext
import at.petrak.hexcasting.xplat.IXplatAbstractions
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.BlockItem
import net.minecraft.item.ItemPlacementContext
import net.minecraft.item.ItemStack
import net.minecraft.particle.BlockStateParticleEffect
import net.minecraft.particle.ParticleTypes
import net.minecraft.sound.SoundCategory
import net.minecraft.util.ActionResult
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.math.Vec3d

object OpConstructBlock : SpellAction {
    override val argc: Int = 3

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val pos = args.getBlockPos(0)
        env.assertPosInRangeForEditing(pos)
        val dirVec = args.getVec3(1)
        val dir = Direction.fromVector(dirVec.x.toInt(), dirVec.y.toInt(), dirVec.z.toInt()) ?: Direction.NORTH
        val offset = args.getVec3(2)

        val blockHit = BlockHitResult(
            pos.toCenterPos().add(offset), dir, pos, false
        )
        val itemUseCtx = env
            .queryForMatchingStack { it.item is BlockItem }
            ?.let { UseOnContext(env.world, env.castingEntity as? PlayerEntity, env.castingHand, it, blockHit) }
            ?: throw MishapLackingHotbarItem.of("placeable")
        val placeContext = ItemPlacementContext(itemUseCtx)

        val worldState = env.world.getBlockState(pos)
        if (!worldState.canReplace(placeContext))
            throw MishapBadBlock.of(pos, "replaceable")

        return SpellAction.Result(
            Spell(pos, dir, offset),
            MediaConstants.DUST_UNIT / 4,
            listOf(ParticleSpray.cloud(pos.toCenterPos(), 1.0))
        )
    }

    // https://github.com/FallingColors/HexMod/blob/main/Common/src/main/java/at/petrak/hexcasting/common/casting/actions/spells/OpPlaceBlock.kt
    private data class Spell(val pos: BlockPos, val dir: Direction, val offset: Vec3d) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val caster = env.castingEntity

            val blockHit = BlockHitResult(
                pos.toCenterPos().add(offset), dir, pos, false
            )

            val bstate = env.world.getBlockState(pos)
            val placeeStack = env.queryForMatchingStack { it.item is BlockItem }
            if (placeeStack != null) {
                val player = caster as? PlayerEntity
                if (!IXplatAbstractions.INSTANCE.isPlacingAllowed(env.world, pos, placeeStack, player))
                    return

                if (!placeeStack.isEmpty) {
                    // https://github.com/VazkiiMods/Psi/blob/master/src/main/java/vazkii/psi/common/spell/trick/block/PieceTrickPlaceBlock.java#L143
                    val spoofedStack = placeeStack.copy()

                    // we temporarily give the player the stack, place it using mc code, then give them the old stack back.
                    spoofedStack.count = 1

                    val itemUseCtx =
                        UseOnContext(env.world, player, env.otherHand, spoofedStack, blockHit)
                    val placeContext = ItemPlacementContext(itemUseCtx)
                    if (bstate.canReplace(placeContext)) {
                        if (env.withdrawItem({ ItemStack.areItemsEqual(it, placeeStack) }, 1, false)) {
                            val res = spoofedStack.useOnBlock(placeContext)

                            if (res != ActionResult.FAIL) {
                                env.withdrawItem({ ItemStack.areItemsEqual(it, placeeStack) }, 1, true)

                                env.world.playSound(
                                    player,
                                    pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(),
                                    bstate.soundGroup.placeSound, SoundCategory.BLOCKS, 1.0f,
                                    1.0f + (Math.random() * 0.5 - 0.25).toFloat()
                                )
                                val particle = BlockStateParticleEffect(ParticleTypes.BLOCK, bstate)
                                env.world.spawnParticles(
                                    particle, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(),
                                    4, 0.1, 0.2, 0.1, 0.1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
