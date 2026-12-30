package com.drypted.quicksearch.client.core.commands.args;

import com.drypted.quicksearch.client.core.actions.GiveItemAction;
import com.drypted.quicksearch.client.core.blueprints.commands.ArgumentedCommand;
import com.drypted.quicksearch.client.core.blueprints.commands.argument.types.UsernameArgumentType;
import com.drypted.quicksearch.client.core.blueprints.feedback.CommandFeedback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.20.5 {
import net.minecraft.world.item.component.ResolvableProfile;
//?}

public class GetPlayerHeadCommand extends ArgumentedCommand
{
    public GetPlayerHeadCommand()
    {
        super(new UsernameArgumentType());
    }

    @Override
    public String getName() { return "head"; }

    @Override
    public String getDescription() { return "Get the head of a player by username"; }


    @Override
    public CommandFeedback execute(String[] args, LocalPlayer player)
    {
        CommandFeedback argsError = validateArgs(args);
        if (argsError.haltsExecution()) return argsError;
        else if (argsError.isNotNone()) com.drypted.quicksearch.client.util.Compat.sendMessage(
                player,
                Component.literal(argsError.getSeverity().getName() + ": " + argsError.getMessage()) //
                         .withStyle(ChatFormatting.GOLD), false
        );

        // fetch player head
        String playerName = args[0];

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);


        //? if >=1.20.5 {
        //? if >=1.21.9 {
        ResolvableProfile profile = ResolvableProfile.createUnresolved(playerName);
        //?} else {
        /*ResolvableProfile profile = new ResolvableProfile(
                java.util.Optional.of(playerName),
                java.util.Optional.empty(),
                new com.mojang.authlib.properties.PropertyMap()
        );
        *///?}
        head.set(DataComponents.PROFILE, profile);
        //?} else {
        /*CompoundTag tag = head.getOrCreateTag();
        tag.putString("SkullOwner", playerName);
        *///?}
        head.setCount(1);

        GiveItemAction.run(player, head, playerName + " Head");

        return CommandFeedback.NO_ERROR;
    }
}
