package com.enthusia.donors.infrastructure.glorious;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.context.ImmutableContextSet;
import net.luckperms.api.model.data.*;
import net.luckperms.api.model.group.*;
import net.luckperms.api.model.user.*;
import net.luckperms.api.node.*;
import net.luckperms.api.node.types.InheritanceNode;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LuckPermsGloriousGrantTest {
    final UUID id=UUID.randomUUID(); final LuckPerms api=mock(LuckPerms.class);
    final UserManager manager=mock(UserManager.class); final GroupManager groups=mock(GroupManager.class);
    final User user=mock(User.class); final NodeMap data=mock(NodeMap.class);
    final List<Node> nodes=new ArrayList<>(); final Node glorious=node("glorious");
    LuckPermsGloriousGrant grant;
    static Node node(String name) {
        Node n=mock(InheritanceNode.class); when(n.getKey()).thenReturn("group."+name); when(n.getValue()).thenReturn(true);
        var contexts=mock(ImmutableContextSet.class);when(contexts.isEmpty()).thenReturn(true);when(n.getContexts()).thenReturn(contexts);return n;
    }
    @BeforeEach void setup() {
        when(api.getUserManager()).thenReturn(manager);when(api.getGroupManager()).thenReturn(groups);
        when(groups.getGroup("glorious")).thenReturn(mock(Group.class));when(api.getMessagingService()).thenReturn(Optional.empty());
        when(manager.loadUser(id)).thenReturn(CompletableFuture.completedFuture(user));when(manager.saveUser(user)).thenReturn(CompletableFuture.completedFuture(null));
        when(manager.lookupUsername(id)).thenReturn(CompletableFuture.completedFuture("Player"));
        when(manager.lookupUniqueId("Player")).thenReturn(CompletableFuture.completedFuture(id));
        when(user.getUsername()).thenReturn("player");
        when(user.getUniqueId()).thenReturn(id);
        when(user.data()).thenReturn(data);when(data.toCollection()).thenAnswer(x->List.copyOf(nodes));
        when(data.add(any())).thenAnswer(x->{nodes.add(x.getArgument(0));return DataMutateResult.SUCCESS;});
        var registry=mock(NodeBuilderRegistry.class);var builder=mock(InheritanceNode.Builder.class);
        when(api.getNodeBuilderRegistry()).thenReturn(registry);when(registry.forInheritance()).thenReturn(builder);
        when(builder.group("glorious")).thenReturn(builder);when(builder.build()).thenReturn((InheritanceNode)glorious);
        var factory = mock(net.luckperms.api.node.matcher.NodeMatcherFactory.class);
        when(api.getNodeMatcherFactory()).thenReturn(factory);
        when(factory.key("group.glorious")).thenReturn(mock(net.luckperms.api.node.matcher.NodeMatcher.class));
        when(manager.searchAll(any())).thenReturn(CompletableFuture.completedFuture(Map.of(id, List.of(glorious))));
        grant=new LuckPermsGloriousGrant(api,()->false);
    }
    @Test void addsPermanentGroupWithoutRemovingOtherRanks() {
        Node founder=node("founder");nodes.add(founder);
        assertEquals(LuckPermsGloriousGrant.Result.SAVED,grant.grant(id));
        assertEquals(List.of(founder,glorious),nodes);verify(manager).saveUser(user);verify(user,never()).setPrimaryGroup(any());
    }
    @Test void existingPermanentMembershipIsIdempotent() {
        nodes.add(glorious);assertEquals(LuckPermsGloriousGrant.Result.ALREADY_PRESENT,grant.grant(id));
        verify(manager,never()).saveUser(any());
    }
    @Test void conflictingMembershipOrMissingGroupIsHeld() {
        nodes.add(glorious);when(glorious.hasExpiry()).thenReturn(true);
        assertEquals(LuckPermsGloriousGrant.Result.HELD,grant.grant(id));
        nodes.clear();when(groups.getGroup("glorious")).thenReturn(null);
        assertEquals(LuckPermsGloriousGrant.Result.HELD,grant.grant(id));verify(manager,never()).saveUser(any());
    }
    @Test void saveFailureIsUncertainAndNeverReportedAsSuccess() {
        when(manager.saveUser(user)).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("offline")));
        assertEquals(LuckPermsGloriousGrant.Result.UNCERTAIN,grant.grant(id));
    }
    @Test void leaseLostDuringUserLoadNeverMutatesOrSaves() {
        var valid=new java.util.concurrent.atomic.AtomicBoolean(true);
        when(manager.loadUser(id)).thenAnswer(invocation->{valid.set(false);return CompletableFuture.completedFuture(user);});
        assertEquals(LuckPermsGloriousGrant.Result.HELD,grant.grant(id,valid::get));
        verify(data,never()).add(any());verify(manager,never()).saveUser(any());
    }
    @Test void leaseLostDuringSaveIsUncertain() {
        var valid=new java.util.concurrent.atomic.AtomicBoolean(true);
        when(manager.saveUser(user)).thenAnswer(invocation->{valid.set(false);return CompletableFuture.completedFuture(null);});
        assertEquals(LuckPermsGloriousGrant.Result.UNCERTAIN,grant.grant(id,valid::get));
        verify(manager).saveUser(user);
        verify(api,never()).getMessagingService();
    }
    @Test void mismatchedLoadedAccountIsHeldBeforeMutation() {
        when(user.getUniqueId()).thenReturn(UUID.randomUUID());
        assertEquals(LuckPermsGloriousGrant.Result.HELD, grant.grant(id));
        verify(data, never()).add(any());
        verify(manager, never()).saveUser(any());
    }

    @Test void storageMustConfirmTheExactPermanentDirectGrant() {
        assertTrue(grant.storedMembership(id));
        assertFalse(grant.storedMembership(UUID.randomUUID()));
        when(glorious.hasExpiry()).thenReturn(true);
        assertFalse(grant.storedMembership(id));
        when(glorious.hasExpiry()).thenReturn(false);
        when(glorious.getContexts().isEmpty()).thenReturn(false);
        assertFalse(grant.storedMembership(id));
        when(glorious.getContexts().isEmpty()).thenReturn(true);
        when(glorious.getValue()).thenReturn(false);
        assertFalse(grant.storedMembership(id));
        when(manager.searchAll(any())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException()));
        assertFalse(grant.storedMembership(id));
        verify(manager, never()).loadUser(any());
        verify(manager, never()).saveUser(any());
    }

    @Test void cachedMembershipAloneCannotConfirmAStoredGrant() {
        nodes.add(glorious);
        when(manager.searchAll(any())).thenReturn(CompletableFuture.completedFuture(Map.of()));
        assertEquals(LuckPermsGloriousGrant.Result.UNCERTAIN, grant.grant(id));
        verify(manager, never()).saveUser(any());
    }

    @Test void unknownStoreUuidMustNotCreateALuckPermsUser() {
        when(manager.lookupUsername(id)).thenReturn(CompletableFuture.completedFuture(null));
        assertEquals(LuckPermsGloriousGrant.Result.HELD, grant.grant(id));
        verify(manager, never()).loadUser(any());
        verify(manager, never()).saveUser(any());
    }
    @Test void staleAccountIndexCannotAuthorizeAGrant() {
        when(manager.lookupUsername(id)).thenReturn(CompletableFuture.completedFuture("Player"));
        when(manager.lookupUniqueId("Player")).thenReturn(CompletableFuture.completedFuture(UUID.randomUUID()));
        assertEquals(LuckPermsGloriousGrant.Result.HELD, grant.grant(id));
        verify(manager, never()).saveUser(any());
    }

    @Test void changedLoadedNameAndLookupFailureBothHoldBeforeMutation() {
        when(user.getUsername()).thenReturn("AnotherPlayer");
        assertEquals(LuckPermsGloriousGrant.Result.HELD, grant.grant(id));
        when(manager.lookupUsername(id)).thenReturn(CompletableFuture.failedFuture(new IllegalStateException()));
        assertEquals(LuckPermsGloriousGrant.Result.HELD, grant.grant(id));
        verify(data, never()).add(any());
        verify(manager, never()).saveUser(any());
    }
}
