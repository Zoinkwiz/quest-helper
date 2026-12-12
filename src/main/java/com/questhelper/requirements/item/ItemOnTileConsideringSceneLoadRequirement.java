package com.questhelper.requirements.item;

import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.conditional.InitializableRequirement;
import com.questhelper.requirements.location.TileIsLoadedRequirement;
import com.questhelper.steps.tools.DefinedPoint;
import lombok.NonNull;
import net.runelite.api.Client;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ItemOnTileConsideringSceneLoadRequirement implements InitializableRequirement
{
	private final List<Integer> itemID;
	private DefinedPoint definedPoint;

	// This is inclusive of 27
	private final int MAX_ZONE = 27;

	private boolean hasFoundItemThisLoad = true;

	private boolean playerHasBeenInRegionThisLoad;

	private TileIsLoadedRequirement tileLoadedReq;

	@Nullable
	private volatile Boolean debugOverride;

	public ItemOnTileConsideringSceneLoadRequirement(ItemRequirement item, WorldPoint worldPoint)
	{
		assert(item != null);
		assert(worldPoint != null);

		this.itemID = item.getAllIds();
		this.definedPoint = DefinedPoint.of(worldPoint);
		tileLoadedReq = new TileIsLoadedRequirement(definedPoint);
	}

	public ItemOnTileConsideringSceneLoadRequirement(int itemID, WorldPoint worldPoint)
	{
		assert(worldPoint != null);

		this.itemID = Collections.singletonList(itemID);
		this.definedPoint = DefinedPoint.of(worldPoint);
		tileLoadedReq = new TileIsLoadedRequirement(definedPoint);
	}

	@Nullable
	public final Boolean getDebugOverride()
	{
		return debugOverride;
	}

	public final void setDebugOverride(@Nullable Boolean debugOverride)
	{
		this.debugOverride = debugOverride;
	}

	/// Returns the passing state of this requirement.
	///
	/// This respects the debugOverride flag that can be set in developer mode
	@Override
	public final boolean check(Client client)
	{
		var debugOverride = this.debugOverride;

		return debugOverride != null ? debugOverride : checkInternal(client);
	}

	@Override
	public boolean checkInternal(Client client)
	{
		// Scenario 1:
		// Player has entered region, key hasn't loaded in but tile has
		// We should return that 'true' that key is on tile until proven otherwise
		// Scenario 2:
		// Player enters region of key
		// S2 V1: Key is there
		// Key is there, so we set hasFoundItemThisLoad to true
		// S2 V2: Key is not there
		// Key is not there, so we return false, set hasFoundItemThisLoad to false
		// Scenario 3:
		// We have hasFoundItemThisLoad set to true AND in region AND key has gone
		// hasFoundItemThisLoad should be set to false


		// If scene has reloaded, do something

		if (playerInRegion(client) || playerHasBeenInRegionThisLoad)
		{
			hasFoundItemThisLoad = checkAllTiles(client);
		}

		return hasFoundItemThisLoad;
	}

	@NonNull
	@Override
	public String getDisplayText()
	{
		return "";
	}

	// TODO: Consider some implementation which allows for true/false/unknown
	private boolean playerInRegion(Client client)
	{
		// Return true for unknown
		if (definedPoint == null) return true;
		if (!tileLoadedReq.check(client)) return true;

		var playerPoint = client.getLocalPlayer().getLocalLocation();
		if (playerPoint == null) return false;
		if (definedPoint.distanceTo(client, playerPoint) <= MAX_ZONE)
		{


			playerHasBeenInRegionThisLoad = true;
			return true;
		}
		return false;
	}

	private boolean checkAllTiles(Client client)
	{
		if (definedPoint != null)
		{
			List<LocalPoint> localPoints = definedPoint.resolveLocalPoints(client);
			for (LocalPoint localPoint : localPoints)
			{
				Tile tile = client.getTopLevelWorldView().getScene().getTiles()[client.getTopLevelWorldView().getPlane()][localPoint.getSceneX()][localPoint.getSceneY()];
				if (tile != null)
				{
					List<TileItem> items = tile.getGroundItems();
					if (items == null) return false;
					for (TileItem item : items)
					{
						if (itemID.contains(item.getId()))
						{
							return true;
						}
					}
				}
			}

			return false;
		}

		Tile[][] squareOfTiles = client.getTopLevelWorldView().getScene().getTiles()[client.getTopLevelWorldView().getPlane()];
		for (Tile[] lineOfTiles : squareOfTiles)
		{
			for (Tile tile : lineOfTiles)
			{
				if (tile != null)
				{
					List<TileItem> items = tile.getGroundItems();
					if (items != null)
					{
						for (TileItem item : items)
						{
							if (itemID.contains(item.getId()))
							{
								return true;
							}
						}
					}
				}
			}
		}
		return false;
	}

	@Override
	public void initialize(Client client)
	{

	}

	@Override
	public void updateHandler()
	{
		playerHasBeenInRegionThisLoad = false;
		hasFoundItemThisLoad = true;
	}

	@NonNull
	@Override
	public List<Requirement> getConditions()
	{
		return new ArrayList<>();
	}

	String internalName;

	@Override
	public @Nonnull String getInternalName()
	{
		if (this.internalName == null)
		{
			// We defer to the display text if the internal name is unset, even though this should realistically never happen
			return this.getDisplayText();
		}
		return this.internalName;
	}
}
