package world.item.context

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Direction.*
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

// Based on DirectionalPlaceContext
class ConstructPlaceContext(level: Level, player: Player?, hitResult: BlockHitResult, val direction: Direction, val dirVec: Vec3, hand: InteractionHand, itemStack: ItemStack)
    : BlockPlaceContext(level, player, hand, itemStack, hitResult) {

    override fun getClickedPos(): BlockPos  = hitResult.blockPos

    override fun canPlace(): Boolean = level.getBlockState(hitResult.blockPos).canBeReplaced(this)

    override fun replacingClickedOnBlock() = canPlace()

    override fun getNearestLookingDirection(): Direction = direction

    override fun getNearestLookingVerticalDirection(): Direction = if(dirVec.y < 0) DOWN else UP

    override fun getHorizontalDirection(): Direction = if(direction.axis == Axis.Y) NORTH else direction

    override fun getNearestLookingDirections(): Array<Direction> {
        return when(direction){
            NORTH -> arrayOf(NORTH, WEST, EAST, UP, DOWN, SOUTH)
            SOUTH -> arrayOf(SOUTH, EAST, WEST, UP, DOWN, NORTH)
            EAST -> arrayOf(EAST, NORTH, SOUTH, UP, DOWN, WEST)
            WEST -> arrayOf(WEST, SOUTH, NORTH, UP, DOWN, EAST)
            DOWN -> arrayOf(DOWN, WEST, EAST, NORTH, SOUTH, UP)
            else -> arrayOf(UP, EAST, WEST, SOUTH, NORTH, DOWN)
        }
    }

    override fun getRotation(): Float = (Mth.atan2(dirVec.x, dirVec.y) * Mth.RAD_TO_DEG).toFloat()
}
