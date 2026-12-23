package world.item.context

import net.minecraft.core.Direction
import net.minecraft.core.Direction.*
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult

// Based on DirectionalPlaceContext
class ConstructPlaceContext(level: Level, player: Player?, hitResult: BlockHitResult, hand: InteractionHand, itemStack: ItemStack)
    : BlockPlaceContext(level, player, hand, itemStack, hitResult) {

    override fun getNearestLookingDirection(): Direction = hitResult.direction

    override fun getNearestLookingVerticalDirection(): Direction = if(hitResult.direction == DOWN) DOWN else UP

    override fun getHorizontalDirection(): Direction = if(hitResult.direction.axis == Axis.Y) NORTH else hitResult.direction

    override fun getNearestLookingDirections(): Array<out Direction?>? {
        return when(hitResult.direction){
            NORTH -> arrayOf(NORTH, WEST, EAST, UP, DOWN, SOUTH)
            SOUTH -> arrayOf(SOUTH, EAST, WEST, UP, DOWN, NORTH)
            EAST -> arrayOf(EAST, NORTH, SOUTH, UP, DOWN, WEST)
            WEST -> arrayOf(WEST, SOUTH, NORTH, UP, DOWN, EAST)
            DOWN -> arrayOf(DOWN, WEST, EAST, NORTH, SOUTH, UP)
            else -> arrayOf(UP, EAST, WEST, SOUTH, NORTH, DOWN)
        }
    }

    override fun getRotation(): Float = hitResult.direction.get2DDataValue() * 90f
}
