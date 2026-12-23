package com.meepoffaith.hextraspells.util

import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3

object MathUtils {
    fun Vec3.nearestDirection() : Direction = Direction.getNearest(x, y, z) ?: Direction.NORTH
}
