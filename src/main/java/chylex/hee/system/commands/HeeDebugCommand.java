package chylex.hee.system.commands;

import java.util.List;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.DimensionManager;

import org.apache.commons.lang3.ArrayUtils;

import chylex.hee.HardcoreEnderExpansion;
import chylex.hee.entity.RandomNameGenerator;
import chylex.hee.entity.boss.EntityBossDragon;
import chylex.hee.system.collections.WeightedList;
import chylex.hee.system.logging.Log;
import chylex.hee.system.logging.Stopwatch;
import chylex.hee.system.update.UpdateNotificationManager;
import chylex.hee.world.feature.WorldGenBlob;
import chylex.hee.world.structure.MapGenScatteredFeatureCustom;
import chylex.hee.world.structure.island.ComponentIsland;
import chylex.hee.world.structure.tower.MapGenTower;
import chylex.hee.world.util.IRandomAmount;

public class HeeDebugCommand extends BaseCommand {

    public static float overrideWingSpeed = 1F;

    public HeeDebugCommand() {
        super("heedebug");
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (!Log.isDebugEnabled()) {
            sendMessage(sender, "Debug mode is not enabled.");
            return;
        }

        if (args.length == 0) {
            for (String line : (EnumChatFormatting.GREEN + "Available commands:\n"
                    + "/heedebug dragon-set-target <newtarget>\n"
                    + "/heedebug dragon-wing-speed <newspeed>\n"
                    + "/heedebug dragon-attack-end\n"
                    + "/heedebug dragon-freeze\n"
                    + "/heedebug dragon-debug-start\n"
                    + "/heedebug dragon-debug-stop\n"
                    + "/heedebug viewitems\n"
                    + "/heedebug speedup\n"
                    + "/heedebug noweather\n"
                    + "/heedebug stopwatch\n"
                    + "/heedebug test <testid>").split("\n")) {
                sendMessage(sender, line);
            }

            return;
        }

        if (args[0].equalsIgnoreCase("dragon-set-target") && args.length == 2) {
            EntityBossDragon dragon = getDragon();
            if (dragon == null) return;

            if (args[1].equals("null")) {
                dragon.target = null;
                sendMessage(sender, "Target cancelled.");
                return;
            }

            boolean found = false;

            for (EntityPlayer player : (List<EntityPlayer>) dragon.worldObj.playerEntities) {
                if (player.getCommandSenderName().equalsIgnoreCase(args[1])) {
                    dragon.trySetTarget(player);
                    found = true;
                    break;
                }
            }

            if (!found) {
                sendMessage(sender, "No such player.");
                return;
            }
        } else if (args[0].equalsIgnoreCase("dragon-wing-speed") && args.length == 2) {
            try {
                overrideWingSpeed = Float.parseFloat(args[1]);
            } catch (NumberFormatException e) {
                sendMessage(sender, "Invalid number.");
            }
        } else if (args[0].equalsIgnoreCase("dragon-attack-end")) {
            EntityBossDragon dragon = getDragon();
            if (dragon != null) dragon.forceAttackEnd = true;
        } else if (args[0].equalsIgnoreCase("dragon-freeze")) {
            EntityBossDragon dragon = getDragon();
            if (dragon != null) dragon.frozen = !dragon.frozen;
        } else if (args[0].equalsIgnoreCase("dragon-debug-start")) {
            DebugBoard.startDebug(DimensionManager.getWorld(1));
        } else if (args[0].equalsIgnoreCase("dragon-debug-stop")) {
            DebugBoard.stopDebug();
        } else if (args[0].equalsIgnoreCase("viewitems")) {
            HardcoreEnderExpansion.proxy.openGui("itemviewer");
        } else if (args[0].equalsIgnoreCase("speedup")) {
            HardcoreEnderExpansion.proxy.openGui("speedup");
        } else if (args[0].equalsIgnoreCase("noweather")) {
            for (WorldServer world : DimensionManager.getWorlds()) {
                WorldInfo info = world.getWorldInfo();
                info.setRaining(false);
                info.setThundering(false);
                info.setRainTime(Integer.MAX_VALUE);
                info.setThunderTime(Integer.MAX_VALUE);
            }
        } else if (args[0].equalsIgnoreCase("stopwatch")) {
            Stopwatch.isEnabled = !Stopwatch.isEnabled;
        } else if (args[0].equalsIgnoreCase("test") && args.length >= 2 && sender instanceof EntityPlayer) {
            invokeTest((EntityPlayer) sender, args);
            return;
        } else if (args[0].equalsIgnoreCase("tmp") && sender instanceof EntityPlayer) {
            // EntityPlayer player = (EntityPlayer)sender;
            // tmp command
        } else {
            sendMessage(sender, "Unknown command.");
            return;
        }

        sendMessage(sender, "Request processed.");
    }

    private void invokeTest(EntityPlayer player, String[] args) {
        final HeeTest test = getTest(args[1]);

        if (test == null) {
            sendMessage(player, "Test not found.");
            return;
        }

        Stopwatch.time("HeeDebugCommand - test");

        test.player = player;
        test.world = player.worldObj;

        try {
            test.run(ArrayUtils.subarray(args, 2, args.length));
            sendMessage(player, "Test completed.");
        } catch (Throwable t) {
            t.printStackTrace();
            sendMessage(player, "Test failed.");
        }

        Stopwatch.finish("HeeDebugCommand - test");
    }

    private static HeeTest getTest(String name) {
        return switch (name) {
            case "ComponentIsland" -> ComponentIsland.$debugTest;
            case "IRandomAmount" -> IRandomAmount.$debugTest;
            case "MapGenScatteredFeatureCustom" -> MapGenScatteredFeatureCustom.$debugTest;
            case "MapGenTower" -> MapGenTower.$debugTest;
            case "RandomNameGenerator" -> RandomNameGenerator.$debugTest;
            case "Stopwatch" -> Stopwatch.$debugTest;
            case "UpdateNotificationManager" -> UpdateNotificationManager.$debugTest;
            case "WeightedList" -> WeightedList.$debugTest;
            case "WorldGenBlob" -> WorldGenBlob.$debugTest;
            default -> null;
        };
    }

    public static final EntityBossDragon getDragon() {
        WorldServer world = DimensionManager.getWorld(1);

        for (Object loadedEntity : world.loadedEntityList) {
            if (loadedEntity instanceof EntityBossDragon) return (EntityBossDragon) loadedEntity;
        }

        return null;
    }

    public static abstract class HeeTest {

        protected World world;
        protected EntityPlayer player;

        public abstract void run(String... args);
    }
}
