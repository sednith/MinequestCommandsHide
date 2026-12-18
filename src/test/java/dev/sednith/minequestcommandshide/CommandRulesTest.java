package dev.sednith.minequestcommandshide;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandRulesTest {
    private static CommandRules rules(String yaml) throws Exception {
        CommandHideConfig config = CommandHideConfig.parse(yaml);
        return new CommandRules(config, player -> Set.of());
    }

    @Test
    void mergesDefaultAndPlayerGroups() throws Exception {
        CommandRules rules = rules("""
                mode: whitelist
                groups:
                  default:
                    commands: [msg, list]
                  helper:
                    commands: [kick]
                """);

        assertEquals(Set.of("msg", "list", "kick"), rules.commandsFor(Set.of("default", "helper")));
    }

    @Test
    void inheritsCommandsFromLuckPermsGroupAndAppliesExclusions() throws Exception {
        CommandHideConfig config = CommandHideConfig.parse("""
                mode: whitelist
                groups:
                  default:
                    commands:
                      - '%group'
                      - '!kick'
                      - 'extra'
                """);
        GroupResolver resolver = new GroupResolver() {
            @Override
            public Set<String> groupsOf(com.velocitypowered.api.proxy.Player player) {
                return Set.of();
            }

            @Override
            public Set<String> commandsOfGroup(String group) {
                return "default".equals(group) ? Set.of("msg", "kick", "ban") : Set.of();
            }
        };
        CommandRules rules = new CommandRules(config, resolver);

        assertEquals(Set.of("msg", "ban", "extra"), rules.commandsFor(Set.of("default")));
        assertTrue(rules.isAllowed(Set.of("default"), permission -> false, "msg"));
        assertFalse(rules.isAllowed(Set.of("default"), permission -> false, "kick"));
        assertTrue(rules.isAllowed(Set.of("default"), permission -> false, "extra"));
    }

    @Test
    void doesNotQueryLuckPermsWithoutPlaceholder() throws Exception {
        CommandHideConfig config = CommandHideConfig.parse("""
                mode: whitelist
                groups:
                  default:
                    commands: [msg]
                """);
        GroupResolver resolver = new GroupResolver() {
            @Override
            public Set<String> groupsOf(com.velocitypowered.api.proxy.Player player) {
                return Set.of();
            }

            @Override
            public Set<String> commandsOfGroup(String group) {
                throw new AssertionError("LuckPerms не должен запрашиваться без %group");
            }
        };
        CommandRules rules = new CommandRules(config, resolver);

        assertEquals(Set.of("msg"), rules.commandsFor(Set.of("default")));
    }

    @Test
    void whitelistAllowsOnlyListedCommands() throws Exception {
        CommandRules rules = rules("""
                mode: whitelist
                groups:
                  default:
                    commands: [msg]
                """);

        assertTrue(rules.isAllowed(Set.of("default"), permission -> false, "msg"));
        assertTrue(rules.isAllowed(Set.of("default"), permission -> false, "/minecraft:MSG Steve"));
        assertFalse(rules.isAllowed(Set.of("default"), permission -> false, "kick"));
        assertFalse(rules.isAllowed(Set.of("default"), permission -> false, ""));
    }

    @Test
    void blacklistAllowsEverythingExceptListedCommands() throws Exception {
        CommandRules rules = rules("""
                mode: blacklist
                groups:
                  default:
                    commands: [kick, ban]
                """);

        assertFalse(rules.isAllowed(Set.of("default"), permission -> false, "kick"));
        assertTrue(rules.isAllowed(Set.of("default"), permission -> false, "msg"));
    }

    @Test
    void bypassAllowsEverything() throws Exception {
        CommandRules rules = rules("""
                mode: whitelist
                groups:
                  default:
                    commands: [msg]
                """);

        assertTrue(rules.isAllowed(Set.of("default"), permission -> true, "kick"));
        assertFalse(rules.isBypassed(permission -> false));
        assertTrue(rules.isBypassed(permission -> permission.equals(CommandRules.SHORT_BYPASS)));
    }

    @Test
    void blacklistFallbackIsEmpty() throws Exception {
        CommandHideConfig config = CommandHideConfig.parse("""
                mode: blacklist
                groups: {}
                """);
        CommandRules blacklist = new CommandRules(config, player -> Set.of());
        assertTrue(blacklist.visibleFallback(null).isEmpty());
    }
}
