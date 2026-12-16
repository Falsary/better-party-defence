package net.betterpartydefence;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collections;
import net.runelite.api.ActorSpotAnim;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.IterableHashTable;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.callback.ClientThread;
import org.junit.Test;

public class BossEffectTrackerShadowTest {
	@Test
	@SuppressWarnings("unchecked")
	public void walkmergeCastQueuesTheDrainWhenTheBarrageLands() {
		Client client = mock(Client.class);
		DefenceTracker tracker = mock(DefenceTracker.class);
		Player player = mock(Player.class);
		NPC npc = mock(NPC.class);
		ItemContainer worn = mock(ItemContainer.class);
		ActorSpotAnim spot = mock(ActorSpotAnim.class);
		IterableHashTable<ActorSpotAnim> spots = mock(IterableHashTable.class);
		when(client.getLocalPlayer()).thenReturn(player);
		when(client.getTickCount()).thenReturn(100);
		when(client.getItemContainer(InventoryID.WORN)).thenReturn(worn);
		when(worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx()))
				.thenReturn(new Item(ItemID.ANCIENT_SCEPTRE_SHADOW, 1));
		when(player.getAnimation()).thenReturn(10092);
		when(player.getInteracting()).thenReturn(npc);
		when(npc.getName()).thenReturn("Sotetseg");
		when(npc.getHealthRatio()).thenReturn(-1);
		when(npc.getSpotAnims()).thenReturn(spots);
		when(spots.iterator()).thenAnswer(i -> Collections.singletonList(spot).iterator());
		when(spot.getId()).thenReturn(SpotanimID.SHADOW_BARRAGE_IMPACT);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1757, 5206, 0));
		when(npc.getWorldLocation()).thenReturn(new WorldPoint(1749, 5194, 0));
		WorldView world = mock(WorldView.class);
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(client.getTopLevelWorldView()).thenReturn(world);
		doReturn(npcs).when(world).npcs();
		doReturn(npc).when(npcs).byIndex(0);
		BossEffectTracker effects = new BossEffectTracker(client, mock(ClientThread.class), tracker);

		effects.onLocalAnimation(player);
		effects.onGraphicChanged(npc);

		when(client.getTickCount()).thenReturn(105);
		effects.releaseShadow();
		verifyNoInteractions(tracker);

		when(client.getTickCount()).thenReturn(106);
		effects.releaseShadow();
		verify(tracker).queueSpell(DefenceTracker.SpellDrain.SHADOW_BARRAGE, npc, 106);
	}
}
