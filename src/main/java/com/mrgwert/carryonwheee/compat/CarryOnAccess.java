package com.mrgwert.carryonwheee.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/**
 * Reflection adapter for Carry On 2.1.2.23.
 * The runtime dependency is mandatory, but reflection keeps the addon
 * compilation independent from the upstream mod's implementation classes.
 */
public final class CarryOnAccess {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DATA_MANAGER =
            "tschipp.carryon.common.carry.CarryOnDataManager";
    private static final String CARRY_TYPE =
            "tschipp.carryon.common.carry.CarryOnData$CarryType";

    private CarryOnAccess() {
    }

    public static boolean isCarrying(Player player, String carryTypeName) {
        try {
            Object data = getCarryData(player);
            Class<?> typeClass = Class.forName(CARRY_TYPE);
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object type = Enum.valueOf((Class<? extends Enum>) typeClass, carryTypeName);
            Method isCarrying = data.getClass().getMethod("isCarrying", typeClass);
            return (boolean) isCarrying.invoke(data, type);
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            LOGGER.error("Unable to read Carry On state. Is Carry On 2.1.2.23 installed?", exception);
            return false;
        }
    }

    public static Entity getCarriedEntity(Player player) {
        try {
            Object data = getCarryData(player);
            if (!isCarrying(player, "ENTITY")) {
                return null;
            }
            Method getEntity = data.getClass().getMethod("getEntity", Level.class);
            Object result = getEntity.invoke(data, player.level);
            return result instanceof Entity entity ? entity : null;
        } catch (ReflectiveOperationException exception) {
            LOGGER.error("Unable to retrieve the carried entity from Carry On.", exception);
            return null;
        }
    }

    /**
     * Clears Carry On only after the caller has successfully spawned the
     * reconstructed entity in the world.
     */
    public static boolean clearCarriedEntity(Player player) {
        return clearCarryType(player, "ENTITY");
    }

    public static boolean clearCarriedPlayer(Player player) {
        return clearCarryType(player, "PLAYER");
    }

    private static boolean clearCarryType(Player player, String carryTypeName) {
        try {
            Object data = getCarryData(player);
            if (!isCarrying(player, carryTypeName)) {
                return false;
            }
            data.getClass().getMethod("clear").invoke(data);

            Class<?> managerClass = Class.forName(DATA_MANAGER);
            managerClass.getMethod("setCarryData", Player.class, data.getClass())
                    .invoke(null, player, data);
            return true;
        } catch (ReflectiveOperationException exception) {
            LOGGER.error("Unable to clear Carry On {} state.", carryTypeName, exception);
            return false;
        }
    }

    private static Object getCarryData(Player player) throws ReflectiveOperationException {
        Class<?> managerClass = Class.forName(DATA_MANAGER);
        return managerClass.getMethod("getCarryData", Player.class).invoke(null, player);
    }
}
