package net.snowsign.snowhat

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.literal
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Items

object HatCommand {
    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        dispatcher.register(
            literal("hat")
                .executes { context ->
                    makeHat(context)
                    1
                }
        )

    }
}

private fun makeHat(context: CommandContext<CommandSourceStack>) {
    val player = context.source.player
    if (player == null) {
        context.source.sendFailure(Component.literal("This command can only be run by a player!"))
        return
    }
    val currentHelmet = player.getItemBySlot(EquipmentSlot.HEAD)
    val currentItem = player.getItemInHand(InteractionHand.MAIN_HAND)
    val equippable = currentItem.get(DataComponents.EQUIPPABLE)

    if (currentItem.`is`(Items.FEATHER)) {
        val lightningBolt = EntityType.LIGHTNING_BOLT.create(player.level(), EntitySpawnReason.TRIGGERED)
        if (lightningBolt != null) {
            lightningBolt.snapTo(player.x, player.y, player.z)
            lightningBolt.setVisualOnly(false)
            player.level().addFreshEntity(lightningBolt)
        }
        return
    }

    player.setItemSlot(EquipmentSlot.HEAD, currentItem)
    player.setItemSlot(EquipmentSlot.MAINHAND, currentHelmet)
    if (equippable == null) {
        player.level().playSeededSound(
            null,
            player.x,
            player.y,
            player.z,
            SoundEvents.ARMOR_EQUIP_GENERIC,
            player.soundSource,
            1.0F,
            1.0F,
            player.random.nextLong()
        )
    }

}