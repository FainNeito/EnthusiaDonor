package com.enthusia.donors.infrastructure.glorious;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.Node;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/** Optional platform adapter. Construct only after confirming LuckPerms is available. */
public final class LuckPermsGloriousGrant {
    public enum Result { SAVED, ALREADY_PRESENT, HELD, UNCERTAIN }
    private final LuckPerms api;
    private final BooleanSupplier stopped;
    public LuckPermsGloriousGrant(LuckPerms api, BooleanSupplier stopped) { this.api=api;this.stopped=stopped; }

    /** Query the permissions storage directly. A loaded User may still contain an unsaved node. */
    public boolean storedMembership(UUID player) {
        if (player == null || stopped.getAsBoolean() || api.getGroupManager().getGroup("glorious") == null)
            return false;
        try {
            var matcher = api.getNodeMatcherFactory().key("group.glorious");
            var matches = api.getUserManager().searchAll(matcher).get(30, TimeUnit.SECONDS);
            var direct = matches.get(player);
            if (direct == null || direct.size() != 1) return false;
            Node node = direct.iterator().next();
            return node instanceof net.luckperms.api.node.types.InheritanceNode
                    && node.getKey().equals("group.glorious") && node.getValue()
                    && !node.hasExpiry() && node.getContexts().isEmpty() && !stopped.getAsBoolean();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception unavailable) {
            return false;
        }
    }

    // loadUser alone can manufacture an empty profile for an arbitrary UUID.
    private String knownName(UUID player) throws Exception {
        var manager = api.getUserManager();
        String name = manager.lookupUsername(player).get(10, TimeUnit.SECONDS);
        if (name == null || name.isBlank()) return null;
        return player.equals(manager.lookupUniqueId(name).get(10, TimeUnit.SECONDS)) ? name : null;
    }

    /** Invoke after durably recording GRANTING. Uncertain saves await storage verification. */
    public Result grant(UUID player) {
        return grant(player,()->true);
    }
    public Result grant(UUID player, BooleanSupplier validLease) {
        if(player==null || stopped.getAsBoolean() || !validLease.getAsBoolean() || api.getGroupManager().getGroup("glorious")==null) return Result.HELD;
        net.luckperms.api.model.user.User user;
        try {
            String name = knownName(player);
            if (name == null || stopped.getAsBoolean() || !validLease.getAsBoolean()) return Result.HELD;
            user = api.getUserManager().loadUser(player).get(30, TimeUnit.SECONDS);
            if (user == null || !player.equals(user.getUniqueId()) || !name.equalsIgnoreCase(user.getUsername()))
                return Result.HELD;
        }
        catch(InterruptedException interrupted) { Thread.currentThread().interrupt(); return Result.HELD; }
        catch(Exception unavailable) { return Result.HELD; }
        var nodes=user.data().toCollection().stream().filter(n->n.getKey().equals("group.glorious")).toList();
        if(nodes.size()==1 && nodes.getFirst().getValue() && !nodes.getFirst().hasExpiry() && nodes.getFirst().getContexts().isEmpty())
            return storedMembership(player) ? Result.ALREADY_PRESENT : Result.UNCERTAIN;
        if(!nodes.isEmpty() || stopped.getAsBoolean() || !validLease.getAsBoolean()) return Result.HELD;
        Node node=api.getNodeBuilderRegistry().forInheritance().group("glorious").build();
        try {
            if(!user.data().add(node).wasSuccessful()) return Result.HELD;
            if(stopped.getAsBoolean() || !validLease.getAsBoolean()) return Result.UNCERTAIN;
            api.getUserManager().saveUser(user).get(30,TimeUnit.SECONDS);
            if (stopped.getAsBoolean() || !validLease.getAsBoolean()) return Result.UNCERTAIN;
            // A message failure after a successful save is not proof that the store failed.
            try { api.getMessagingService().ifPresent(service->service.pushUserUpdate(user)); } catch(RuntimeException ignored) { }
            return Result.SAVED;
        } catch(InterruptedException interrupted) { Thread.currentThread().interrupt(); return Result.UNCERTAIN; }
        catch(Exception uncertain) { return Result.UNCERTAIN; }
    }
}
