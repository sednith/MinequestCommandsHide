package dev.sednith.minequestcommandshide;

import com.velocitypowered.api.proxy.Player;

import java.util.Set;

public interface GroupResolver {
    Set<String> groupsOf(Player player);

    /**
     * Команды, которые группа может использовать согласно её правам в LuckPerms.
     */
    default Set<String> commandsOfGroup(String group) {
        return Set.of();
    }
}
