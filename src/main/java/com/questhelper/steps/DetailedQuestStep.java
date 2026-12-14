/*
 * Copyright (c) 2020, Zoinkwiz <https://github.com/Zoinkwiz>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.questhelper.steps;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.inject.Inject;
import com.questhelper.QuestHelperConfig;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.steps.overlay.DirectionArrow;
import com.questhelper.steps.overlay.WorldLines;
import com.questhelper.steps.tools.DefinedPoint;
import com.questhelper.steps.tools.QuestPerspective;
import com.questhelper.steps.widget.AbstractWidgetHighlight;
import com.questhelper.tools.QuestHelperWorldMapPoint;
import com.questhelper.tools.QuestTile;
import com.questhelper.util.worldmap.WorldMapAreaChanged;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.runelite.api.Menu;
import net.runelite.api.Point;
import net.runelite.api.*;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.client.util.ColorUtil;
import javax.annotation.Nullable;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.questhelper.overlays.QuestHelperWorldOverlay.IMAGE_Z_OFFSET;

public class DetailedQuestStep extends QuestStep
{
	@Inject
	WorldMapPointManager worldMapPointManager;

	@Inject
	EventBus eventBus;

	/// List of NPCs that we are highlighting
	/// TODO: Include some custom style on a per-NPC basis?
	protected final ArrayList<NPC> npcs = new ArrayList<>();

	/// Max roam range of NPCs we are looking to highlight
	@Setter
	protected int maxRoamRange = 48;

	/// Whether to allow highlighting multiple matching NPCs (and potentially objects etc later)
	@Setter
	protected boolean allowMultipleHighlights;

	/// Npc ID, if any, to highlight
	protected int npcID = -1;

	/// List of alternative NPC IDs, if any, to highlight
	@Nullable
	protected List<Integer> alternateNpcIDs = null;

	/// The name of the NPC, if any, to highlight
	@Setter
	protected String npcName = null;

	/// Use this to update the step's world point to the value from the given world point
	@Setter
	protected Integer worldPointVarp = null;

	/// True if the NPC must be focused on the player to be highlighted
	protected boolean mustBeFocusedOnPlayer = false;

	/// List of NPC IDs that may only be highlighted if the
	@Nullable
	protected List<Integer> mustBeFocusedOnNpcs = null;

	@Getter
	protected DefinedPoint definedPoint;

	protected List<Zone> highlightZones = new ArrayList<>();

	@Setter
	protected List<WorldPoint> linePoints;

	@Setter
	protected List<WorldPoint> worldLinePoints;

	private final List<QuestTile> markedTiles = new ArrayList<>();

	@Getter
	protected final List<Requirement> requirements = new ArrayList<>();

	@Getter
	protected final List<Requirement> recommended = new ArrayList<>();

	@Getter
	protected final List<Requirement> teleport = new ArrayList<>();

	protected Multimap<Tile, Integer> tileHighlights = ArrayListMultimap.create();

	protected QuestHelperWorldMapPoint mapPoint;

	protected static final int MAX_DISTANCE = 2350;

	protected int currentRender = 0;

	protected final int MAX_RENDER_SIZE = 4;

	@Getter
	protected boolean started;

	@Setter
	protected boolean hideWorldArrow;

	@Setter
	protected boolean hideMinimapLines;

	public boolean hideRequirements;
	public boolean considerBankForItemHighlight;
	public int iconToUseForNeededItems = -1;

	@Setter
	private boolean onlyHighlightItemsOnTile;

	private boolean shortestPathEnabled = true;
	private Map<String, Object> shortestPathConfig = Collections.emptyMap();

	/** Per-step overrides, cleared by the existing Shortest Path clear message on shutdown. */
	public void configureShortestPath(boolean enabled, Map<String, Object> overrides)
	{
		if (shortestPathEnabled == enabled && shortestPathConfig.equals(overrides))
		{
			return;
		}
		shortestPathEnabled = enabled;
		shortestPathConfig = new HashMap<>(overrides);
		if (started)
		{
			removeShortestPath();
			if (enabled)
			{
				setShortestPath();
			}
		}
	}


	public DetailedQuestStep(QuestHelper questHelper, String text, Requirement... requirements)
	{
		super(questHelper, text);
		this.requirements.addAll(Arrays.asList(requirements));
	}

	public DetailedQuestStep(QuestHelper questHelper, String text, List<Requirement> requirements)
	{
		super(questHelper, text);
		this.requirements.addAll(requirements);
	}

	public DetailedQuestStep(QuestHelper questHelper, WorldPoint worldPoint, String text, Requirement... requirements)
	{
		super(questHelper, text);
		this.definedPoint = DefinedPoint.of(worldPoint);
		this.requirements.addAll(Arrays.asList(requirements));
	}

	public DetailedQuestStep(QuestHelper questHelper, DefinedPoint definedPoint, String text, Requirement... requirements)
	{
		super(questHelper, text);
		this.definedPoint = definedPoint;
		this.requirements.addAll(Arrays.asList(requirements));
	}

	public DetailedQuestStep(QuestHelper questHelper, WorldPoint worldPoint, String text, List<Requirement> requirements, List<Requirement> recommended)
	{
		super(questHelper, text);
		this.definedPoint = DefinedPoint.of(worldPoint);
		if (requirements != null)
		{
			this.requirements.addAll(requirements);
		}
		if (recommended != null)
		{
			this.recommended.addAll(recommended);
		}
	}

	public DetailedQuestStep(QuestHelper questHelper, String text, List<Requirement> requirements, List<Requirement> recommended)
	{
		this(questHelper, null, text, requirements, recommended);
	}

	@Override
	public void startUp()
	{
		super.startUp();

		if (worldPointVarp != null)
		{
			//noinspection MagicConstant
			updateWorldPointFromVarpValue(client.getVarpValue(worldPointVarp));
		}

		if (definedPoint != null)
		{
			if (questHelper.getConfig().showWorldMapPoint())
			{
				mapPoint = new QuestHelperWorldMapPoint(definedPoint.getWorldPoint(), getQuestImage());
				worldMapPointManager.add(mapPoint);
			}

			setShortestPath();
		}
		addItemTiles(requirements);
		addItemTiles(recommended);

		scanForNpcs();

		started = true;
	}

	@Override
	public void shutDown()
	{
		worldMapPointManager.removeIf(QuestHelperWorldMapPoint.class::isInstance);
		removeShortestPath();
		tileHighlights.clear();
		started = false;
	}

	public void addRequirement(Requirement requirement)
	{
		requirements.add(requirement);
	}

	public void addRequirement(Requirement... requirements)
	{
		this.requirements.addAll(Arrays.asList(requirements));
	}

	public void addRequirement(List<Requirement> requirements)
	{
		this.requirements.addAll(requirements);
	}

	public void addItemRequirements(List<ItemRequirement> requirement)
	{
		requirements.addAll(requirement);
	}

	public void emptyRequirements()
	{
		requirements.clear();
	}

	public void setRequirements(List<? extends Requirement> newRequirements)
	{
		requirements.clear();
		requirements.addAll(newRequirements);
	}

	public void addRecommended(Requirement newRecommended)
	{
		recommended.add(newRecommended);
	}

	public void addRecommended(List<Requirement> newRecommended)
	{
		recommended.addAll(newRecommended);
	}

	public void setRecommended(List<Requirement> newRecommended)
	{
		recommended.clear();
		recommended.addAll(newRecommended);
	}

	public void addTeleport(Requirement newTeleport)
	{
		teleport.add(newTeleport);
	}

	@Subscribe
	public void onVarbitChanged(final VarbitChanged event)
	{
		//noinspection MagicConstant
		if (worldPointVarp != null && event.getVarpId() == worldPointVarp)
		{
			updateWorldPointFromVarpValue(event.getValue());
		}
	}

	@Subscribe
	public void onGameStateChanged(final GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOADING)
		{
			tileHighlights.clear();
		}
		else if (event.getGameState() == GameState.HOPPING)
		{
			npcs.clear();
		}
		else if (event.getGameState() == GameState.LOGGED_IN)
		{
			scanForNpcs();
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		addNpcToListGivenMatchingID(event.getNpc(), this::npcPassesChecks, npcs);
	}

	public void setWorldPoint(DefinedPoint definedPoint)
	{
		this.definedPoint = definedPoint;
		if (started)
		{
			if (mapPoint != null)
			{
				worldMapPointManager.remove(mapPoint);
			}
			if (definedPoint != null)
			{
				if (questHelper.getConfig().showWorldMapPoint())
				{
					mapPoint = new QuestHelperWorldMapPoint(definedPoint.getWorldPoint(), getQuestImage());
					worldMapPointManager.add(mapPoint);
				}
			}
			else
			{
				mapPoint = null;
			}
		}
	}

	public void setWorldPoint(WorldPoint worldPoint)
	{
		setWorldPoint(DefinedPoint.of(worldPoint));
	}

	public void setWorldPoint(int x, int y, int z)
	{
		setWorldPoint(new WorldPoint(x, y, z));
	}

	@Override
	public void makeWorldOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		if (client.getLocalPlayer() == null)
		{
			return;
		}

		if (!markedTiles.isEmpty())
		{
			for (QuestTile location : markedTiles)
			{
				BufferedImage combatIcon = spriteManager.getSprite(location.getIconID(), 0);
				List<LocalPoint> localPoints = DefinedPoint.of(location.getWorldPoint()).resolveLocalPoints(client);

				for (LocalPoint localPoint : localPoints)
				{
					OverlayUtil.renderTileOverlay(client, graphics, localPoint, combatIcon, questHelper.getConfig().targetOverlayColor());
				}
			}
		}

		for (Zone highlightZone : highlightZones)
		{
			Polygon zonePoly = QuestPerspective.getZonePoly(client, highlightZone);
			OverlayUtil.renderPolygon(graphics, zonePoly, questHelper.getConfig().targetOverlayColor());
		}


		tileHighlights.keySet().forEach(tile -> checkAllTilesForItemHighlighting(tile, tileHighlights.get(tile), graphics));
		renderTileIcon(graphics);

		highlightNPCs(graphics, plugin);
	}

	protected void renderTileIcon(Graphics2D graphics)
	{
		if (icon == null || iconItemID == -1) return;
		if (definedPoint == null) return;
		List<LocalPoint> localPoints = definedPoint.resolveLocalPoints(client);
		for (LocalPoint localPoint : localPoints)
		{
			OverlayUtil.renderTileOverlay(client, graphics, localPoint, icon, questHelper.getConfig().targetOverlayColor());
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		currentRender = (currentRender + 1) % MAX_RENDER_SIZE;
	}

	@Override
	public void makeWorldArrowOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		if (client.getLocalPlayer() == null)
		{
			return;
		}

		if (currentRender < (MAX_RENDER_SIZE / 2))
		{
			renderArrow(graphics);
		}
	}

	@Override
	public void makeWorldLineOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		if (client.getLocalPlayer() == null)
		{
			return;
		}

		if (linePoints != null && linePoints.size() > 1)
		{
			WorldLines.drawLinesOnWorld(graphics, client, linePoints, getQuestHelper().getConfig().targetOverlayColor());
		}
	}

	public void renderArrow(Graphics2D graphics)
	{
		if (!questHelper.getConfig().showMiniMapArrow() || hideWorldArrow)
		{
			return;
		}

		// Render arrow on NPC
		if (!npcs.isEmpty() && !npcs.contains(client.getHintArrowNpc()))
		{
			Shape hull = npcs.get(0).getConvexHull();
			if (hull != null)
			{
				Rectangle rect = hull.getBounds();
				int x = (int) rect.getCenterX();
				int y = (int) rect.getMinY() - ARROW_SHIFT_Y;

				DirectionArrow.drawWorldArrow(graphics, getQuestHelper().getConfig().targetOverlayColor(), x, y);
				return;
			}
		}

		// Render arrow on world point
		if (definedPoint != null)
		{
			List<LocalPoint> localPoints = definedPoint.resolveLocalPoints(client);

			for (LocalPoint localPoint : localPoints)
			{
				Polygon poly = Perspective.getCanvasTilePoly(client, localPoint, 30);
				if (poly == null || poly.getBounds() == null)
				{
					return;
				}

				int startX = poly.getBounds().x + (poly.getBounds().width / 2);
				int startY = poly.getBounds().y + (poly.getBounds().height / 2);

				DirectionArrow.drawWorldArrow(graphics, getQuestHelper().getConfig().targetOverlayColor(),
					startX, startY);
			}
		}
	}

	public void addTileMarker(QuestTile questTile)
	{
		markedTiles.add(questTile);
	}

	public void addTileMarker(WorldPoint worldPoint, int spriteID)
	{
		markedTiles.add(new QuestTile(worldPoint, spriteID));
	}

	public void addTileMarkers(WorldPoint... worldPoints)
	{
		for (WorldPoint point : worldPoints)
		{
			markedTiles.add(new QuestTile(point));
		}
	}

	public void addTileMarkers(int spriteID, WorldPoint... worldPoints)
	{
		for (WorldPoint point : worldPoints)
		{
			markedTiles.add(new QuestTile(point, spriteID));
		}
	}

	public void addSafeSpots(WorldPoint... worldPoints)
	{
		for (WorldPoint worldPoint : worldPoints)
		{
			markedTiles.add(new QuestTile(worldPoint, SpriteID.SideIcons.COMBAT));
		}
	}

	@Override
	public void makeWidgetOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		if (hideRequirements)
		{
			return;
		}
		List<ItemRequirement> itemRequirements = requirements.stream()
				.filter(ItemRequirement.class::isInstance)
				.map(ItemRequirement.class::cast)
				.collect(Collectors.toList());
		List<ItemRequirement> teleportRequirements = teleport.stream()
				.filter(ItemRequirement.class::isInstance)
				.map(ItemRequirement.class::cast)
				.collect(Collectors.toList());
		renderInventory(graphics, definedPoint, itemRequirements, false);
		renderInventory(graphics, definedPoint, teleportRequirements, true);

		// TODO: Add a config to turn off as well?
		if (!questHelper.getQuestHelperPlugin().isBankTabOpen())
		{
			renderBank(graphics, requirements);
		}

		for (AbstractWidgetHighlight widgetHighlights : widgetsToHighlight)
		{
			widgetHighlights.highlightChoices(graphics, client, plugin);
		}
	}

	public void makeDirectionOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		if (!hideMinimapLines && plugin.getConfig().showWorldLines())
		{
			WorldLines.createMinimapLines(graphics, client, linePoints, getQuestHelper().getConfig().targetOverlayColor());
		}
		renderMapLines(graphics);

		renderMapArrows(graphics);
	}

	public void renderMapArrows(Graphics2D graphics)
	{
		if (questHelper.getConfig().showMiniMapArrow())
		{
			if (mapPoint == null)
			{
				return;
			}

			WorldPoint point = mapPoint.getWorldPoint();

			if (currentRender < MAX_RENDER_SIZE / 2 || !getQuestHelper().getConfig().haveMinimapArrowFlash())
			{
				renderMinimapArrow(graphics);
			}

			final Rectangle mapViewArea = QuestPerspective.getWorldMapClipArea(client);

			Point drawPoint = QuestPerspective.mapWorldPointToGraphicsPoint(client, point);
			DirectionArrow.renderWorldMapArrow(mapViewArea, drawPoint, mapPoint);
		}
	}

	public void renderMapLines(Graphics2D graphics)
	{
		if (linePoints == null || linePoints.size() < 2)
		{
			return;
		}

		List<WorldPoint> worldMapLines = linePoints;
		if (worldLinePoints != null && worldLinePoints.size() > 1)
		{
			worldMapLines = worldLinePoints;
		}
		WorldLines.createWorldMapLines(graphics, client, worldMapLines, getQuestHelper().getConfig().targetOverlayColor());
	}

	public void renderMinimapArrow(Graphics2D graphics)
	{
		if (!questHelper.getConfig().showMiniMapArrow())
		{
			return;
		}

		assert(definedPoint != null);

		List<LocalPoint> localPoints = definedPoint.resolveLocalPoints(client);
		if (localPoints == null) return;
		for (LocalPoint localPoint : localPoints)
		{
			DirectionArrow.renderMinimapArrowFromLocal(graphics, client, localPoint, getQuestHelper().getConfig().targetOverlayColor());
		}
		if (localPoints.isEmpty())
		{
			DirectionArrow.renderMinimapArrow(graphics, client, definedPoint, getQuestHelper().getConfig().targetOverlayColor());
		}

		if (!npcs.contains(client.getHintArrowNpc()))
		{
			if (!npcs.isEmpty())
			{
				var npc = npcs.get(0);
				var npcMinimapLocation = npc.getMinimapLocation();
				int x = npcMinimapLocation.getX();
				int y = npcMinimapLocation.getY();
				Line2D.Double line = new Line2D.Double(x, y - 18, x, y - 8);

				DirectionArrow.drawMinimapArrow(graphics, line, getQuestHelper().getConfig().targetOverlayColor());
				return;
			}
		}
	}

	public void setMustBeFocusedOnNpcs(Integer... ids)
	{
		if (mustBeFocusedOnNpcs == null)
		{
			mustBeFocusedOnNpcs = new ArrayList<>();
		}

		mustBeFocusedOnNpcs.clear();
		mustBeFocusedOnNpcs.addAll(List.of(ids));
	}

	public void setMustBeFocusedOnPlayer(boolean mustBeFocusedOnPlayer)
	{
		this.mustBeFocusedOnPlayer = mustBeFocusedOnPlayer;
		if (mustBeFocusedOnPlayer) allowMultipleHighlights = true;
	}

	@Subscribe
	public void onWorldMapAreaChanged(WorldMapAreaChanged worldMapAreaChanged)
	{
		if (mapPoint != null)
		{
			mapPoint.onWorldMapAreaChanged(worldMapAreaChanged);
		}
	}

	@Override
	public void makeOverlayHint(PanelComponent panelComponent, QuestHelperPlugin plugin, @NonNull List<String> additionalText, @NonNull List<Requirement> additionalRequirements)
	{
		super.makeOverlayHint(panelComponent, plugin, additionalText, new ArrayList<>());

		if (hideRequirements)
		{
			return;
		}

		processRequirements(Stream.concat(requirements.stream(), additionalRequirements.stream()), panelComponent, "Requirements:");
		if (!questHelper.getConfig().hideRecommendedItems())
		{
			processRequirements(recommended.stream(), panelComponent, "Recommended:");
		}
		processRequirements(teleport.stream(), panelComponent, "Teleports:");
	}

	private void processRequirements(Stream<Requirement> requirementsStream, PanelComponent panelComponent, String title)
	{
		PanelComponent tmpComponent = new PanelComponent();

		requirementsStream
			.distinct()
			.filter(Objects::nonNull)
			.map(req -> req.getDisplayTextWithChecks(client, questHelper.getConfig()))
			.flatMap(Collection::stream)
			.forEach(line -> tmpComponent.getChildren().add(line));

		if (!tmpComponent.getChildren().isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder().left(title).build());
			panelComponent.getChildren().addAll(tmpComponent.getChildren());
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned itemSpawned)
	{
		TileItem item = itemSpawned.getItem();
		Tile tile = itemSpawned.getTile();
		if (onlyHighlightItemsOnTile && !definedPoint.resolveLocalPoints(client).contains(tile.getLocalLocation())) return;
		for (Requirement requirement : requirements)
		{
			if (isItemRequirement(requirement) && requirementContainsID((ItemRequirement) requirement, item.getId()))
			{
				tileHighlights.get(tile).add(itemSpawned.getItem().getId());
			}
		}
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned itemDespawned)
	{
		Tile tile = itemDespawned.getTile();
		if (tileHighlights.containsKey(tile))
		{
			for (Requirement requirement : requirements)
			{
				if (isItemRequirement(requirement) && requirementContainsID((ItemRequirement) requirement, itemDespawned.getItem().getId()))
				{
					tileHighlights.get(tile).remove(itemDespawned.getItem().getId());
				}
			}
		}
	}

	protected void addItemTiles(Collection<Requirement> requirements)
	{
		if (requirements == null || requirements.isEmpty())
		{
			return;
		}
		Tile[][] squareOfTiles = client.getScene().getTiles()[client.getPlane()];

		// Reduce the two-dimensional array into a single list for processing.
		List<Tile> tiles = Stream.of(squareOfTiles)
			.flatMap(Arrays::stream)
			.filter(Objects::nonNull)
			.collect(Collectors.toList());
		for (Tile tile : tiles)
		{
			List<TileItem> items = tile.getGroundItems();
			if (items != null)
			{
				for (TileItem item : items)
				{
					if (item == null)
					{
						continue;
					}
					if (onlyHighlightItemsOnTile && !definedPoint.resolveLocalPoints(client).contains(tile.getLocalLocation())) continue;
					for (Requirement requirement : requirements)
					{
						if (isValidRequirementForTileItem(requirement, item))
						{
							tileHighlights.get(tile).add(item.getId());
							break;
						}
					}
				}
			}
		}
	}

	private boolean isValidRequirementForTileItem(Requirement requirement, TileItem item)
	{
		return isItemRequirement(requirement) && requirementMatchesTileItem((ItemRequirement) requirement, item);
	}

	private boolean isItemRequirement(Requirement requirement)
	{
		return requirement != null && requirement.getClass() == ItemRequirement.class;
	}

	private boolean requirementMatchesTileItem(ItemRequirement requirement, TileItem item)
	{
		return requirementIsItem(requirement) && requirementContainsID(requirement, item.getId());
	}

	private boolean requirementIsItem(ItemRequirement requirement)
	{
		return requirement.isActualItem();
	}

	private boolean requirementContainsID(ItemRequirement requirement, int id)
	{
		return requirement.getAllIds().contains(id);
	}

	private boolean requirementContainsID(ItemRequirement requirement, Collection<Integer> ids)
	{
		return ids.stream().anyMatch(id -> requirementContainsID(requirement, id));
	}

	private void checkAllTilesForItemHighlighting(Tile tile, Collection<Integer> ids, Graphics2D graphics)
	{
		Player player = client.getLocalPlayer();

		if (player == null)
		{
			return;
		}

		LocalPoint playerLocation = player.getLocalLocation();
		if (!ids.isEmpty())
		{
			LocalPoint location = tile.getLocalLocation();

			if (location == null)
			{
				return;
			}

			var tileWp = tile.getWorldLocation();
			if (tileWp == null || tileWp.getPlane() != player.getWorldLocation().getPlane())
			{
				return;
			}


			if (location.distanceTo(playerLocation) > MAX_DISTANCE)
			{
				return;
			}
			final int zOffset = tile.getItemLayer().getHeight();
			final Polygon poly = Perspective.getCanvasTilePoly(client, location, zOffset);
			final Point imgPoint = Perspective.getCanvasImageLocation(client, location, icon, zOffset);
			if (poly == null)
			{
				return;
			}

			Color highlightColor = questHelper.getConfig().targetOverlayColor();

			for (Requirement requirement : requirements)
			{
				if (isReqValidForItemHighlighting(requirement, ids))
				{
					if (iconToUseForNeededItems != -1)
					{
						BufferedImage icon = spriteManager.getSprite(iconToUseForNeededItems, 0);
						OverlayUtil.renderPolygon(graphics, poly, questHelper.getConfig().targetOverlayColor());
						OverlayUtil.renderImageLocation(graphics, imgPoint, icon);

					}
					else
					{
						highlightGroundItem(tile, highlightColor, graphics, poly);
					}
					return;
				}
			}
		}
	}

	private void highlightGroundItem(Tile tile, Color color, Graphics2D graphics, Polygon poly)
	{
		switch (questHelper.getConfig().highlightStyleGroundItems())
		{
			case CLICK_BOX:
				break;
			case OUTLINE:
				modelOutlineRenderer.drawOutline(
					tile.getItemLayer(),
					questHelper.getConfig().outlineThickness(),
					color,
					questHelper.getConfig().outlineFeathering());
				break;
			case TILE:
				OverlayUtil.renderPolygon(graphics, poly, color);
				break;
			default:
		}
	}

	private boolean isReqValidForItemHighlighting(Requirement requirement, Collection<Integer> ids)
	{
		return isItemRequirement(requirement)
			&& requirementIsItem((ItemRequirement) requirement)
			&& requirementContainsID((ItemRequirement) requirement, ids)
			&& ((ItemRequirement) requirement).shouldRenderItemHighlights(client)
			&& ((!considerBankForItemHighlight && !requirement.check(client)) ||
			(considerBankForItemHighlight &&
				!((ItemRequirement) requirement).checkWithAllContainers()));
	}

	@Override
	protected void renderHoveredItemTooltip(String tooltipText)
	{
		Menu menu = client.getMenu();
		MenuEntry[] menuEntries = menu.getMenuEntries();
		int last = menuEntries.length - 1;

		if (last < 0)
		{
			return;
		}

		MenuEntry menuEntry = menuEntries[last];

		if (!isActionForRequiredItem(menuEntry))
		{
			return;
		}

		tooltipManager.add(new Tooltip(tooltipText));
	}

	@Override
	protected void renderHoveredMenuEntryPanel(PanelComponent panelComponent, String tooltipText)
	{
		Menu menu = client.getMenu();
		MenuEntry[] currentMenuEntries = menu.getMenuEntries();

		if (currentMenuEntries != null)
		{
			net.runelite.api.Point mousePosition = client.getMouseCanvasPosition();
			int menuX = menu.getMenuX();
			int menuY = menu.getMenuY();
			int menuWidth = menu.getMenuWidth();

			int menuEntryHeight = 15;
			int headerHeight = menuEntryHeight + 3;

			for (int i = currentMenuEntries.length - 1; i >= 0; i--)
			{
				MenuEntry hoveredEntry = currentMenuEntries[i];

				int realPos = currentMenuEntries.length - i - 1;

				if (!isActionForRequiredItem(hoveredEntry)) continue;

				int entryTopY = menuY + headerHeight + realPos * menuEntryHeight;
				int entryBottomY = entryTopY + menuEntryHeight;

				if (mousePosition.getX() > menuX && mousePosition.getX() < menuX + menuWidth &&
					mousePosition.getY() > entryTopY && mousePosition.getY() <= entryBottomY)
				{
					panelComponent.getChildren().add(LineComponent.builder().left(tooltipText).build());
					double infoPanelWidth = panelComponent.getBounds().getWidth();
					int viewportWidth = client.getViewportWidth();
					if (menuX + menuWidth + infoPanelWidth > viewportWidth)
					{
						panelComponent.setPreferredLocation(new java.awt.Point(menuX - (int) infoPanelWidth, entryTopY));
					}
					else
					{
						panelComponent.setPreferredLocation(new java.awt.Point(menuX + menuWidth, entryTopY));
					}

					break;
				}
			}
		}
	}

	protected boolean isActionForRequiredItem(MenuEntry entry)
	{
		int itemID = entry.getIdentifier();
		String option = entry.getOption();
		MenuAction type = entry.getType();
		return requirements.stream().anyMatch((item) ->  item instanceof ItemRequirement &&
			type == MenuAction.GROUND_ITEM_THIRD_OPTION &&
			((ItemRequirement) item).getAllIds().contains(itemID) &&
			!((ItemRequirement) item).checkWithAllContainers() &&
			option.equals("Take"));
	}

	@Override
	protected boolean isValidRenderRequirementInInventory(ItemRequirement requirement, Widget item)
	{
		return (teleport.contains(requirement) || requirement.shouldHighlightInInventory(client)) && requirement.getAllIds().contains(item.getItemId());
	}

	@Override
	public void setShortestPath()
	{
		if (!shortestPathEnabled || definedPoint == null)
		{
			return;
		}

		var localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return;
		}

		var playerWp = localPlayer.getWorldLocation();
		if (playerWp == null)
		{
			return;
		}
		if (getQuestHelper().getConfig().useShortestPath())
		{
			WorldPoint target = isLineDrawn() ? linePoints.get(0) : definedPoint.getWorldPoint();
			Map<String, Object> data = new HashMap<>();
			data.put("start", playerWp);
			data.put("target", target);
			if (!shortestPathConfig.isEmpty())
			{
				data.put("config", new HashMap<>(shortestPathConfig));
			}
			eventBus.post(new PluginMessage("shortestpath", "path", data));
		}
	}

	@Override
	public void removeShortestPath()
	{
		if (getQuestHelper().getConfig().useShortestPath() && definedPoint != null)
		{
			eventBus.post(new PluginMessage("shortestpath", "clear"));
		}
	}

	@Override
	public void disableShortestPath()
	{
		if (definedPoint.getWorldPoint() != null)
		{
			eventBus.post(new PluginMessage("shortestpath", "clear"));
		}
	}

	private boolean isLineDrawn()
	{
		return linePoints != null && !linePoints.isEmpty();
	}

	public void setHighlightZone(List<Zone> zones)
	{
		highlightZones = new ArrayList<>(zones);
	}

	public void addHighlightZones(Zone[] zones)
	{
		highlightZones.addAll(List.of(zones));
	}

	public void setHighlightZone(Zone zone)
	{
		highlightZones = new ArrayList<>(List.of(zone));
	}

	public void addHighlightZone(Zone zone)
	{
		highlightZones.add(zone);
	}

	/// Given a value produced by a VarPlayer, update the world point.
	/// The value is either -1 to denote (no value), or a "Coord" that RuneLite can convert for us.
	private void updateWorldPointFromVarpValue(int varpValue)
	{
		if (varpValue == -1)
		{
			setWorldPoint((DefinedPoint) null);
		}
		else
		{
			setWorldPoint(WorldPoint.fromCoord(varpValue));
		}
	}

	/// Create a "Watch the cutscene." step that's added to this step's substeps
	public DetailedQuestStep cutscene()
	{
		var cutsceneStep = new DetailedQuestStep(getQuestHelper(), "Watch the cutscene.");
		addSubSteps(cutsceneStep);
		return cutsceneStep;
	}

	protected void addNpcToListGivenMatchingID(NPC npc, Function<NPC, Boolean> condition, List<NPC> list)
	{
		if (condition.apply(npc))
		{
			var npcPoint = npc.getLocalLocation();
			if (npcPoint == null)
			{
				return;
			}

			if (npcs.isEmpty())
			{
				if (definedPoint == null)
				{
					list.add(npc);
				}
				else if (definedPoint.distanceTo(client, npcPoint) < maxRoamRange)
				{
					list.add(npc);
				}
			}
			else if (allowMultipleHighlights)
			{
				if (definedPoint == null || definedPoint.distanceTo(client, npcPoint) < maxRoamRange)
				{
					list.add(npc);
				}
			}
		}
	}

	protected boolean npcPassesChecks(NPC npc)
	{
		if (npcName != null && (npc.getName() == null || !npc.getName().equals(npcName))) return false;
		return npcID == npc.getId() ||  npcID == npc.getComposition().getId() || (alternateNpcIDs != null && (alternateNpcIDs.contains(npc.getId()) || alternateNpcIDs.contains(npc.getComposition().getId())));
	}

	protected void scanForNpcs()
	{
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			addNpcToListGivenMatchingID(npc, this::npcPassesChecks, npcs);
		}
		var playerWorldView = client.getLocalPlayer().getWorldView();
		if (playerWorldView == null || playerWorldView.npcs() == null) return;
		for (NPC npc : playerWorldView.npcs())
		{
			addNpcToListGivenMatchingID(npc, this::npcPassesChecks, npcs);
		}

		/* TODO: Configurable boolean per NpcStep for whether to consider all world views
		    This is as you're likely to want to only highlight stuff on your own ship, not on others'
		*/
		for (WorldView worldView : client.getTopLevelWorldView().worldViews())
		{
			if (worldView == playerWorldView) continue;

			for (NPC npc : worldView.npcs())
			{
				addNpcToListGivenMatchingID(npc, this::npcPassesChecks, npcs);
			}
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		npcs.remove(event.getNpc());
	}

	@Subscribe
	public void onNpcChanged(NpcChanged npcChanged)
	{
		int newNpcId = npcChanged.getNpc().getId();
		npcs.remove(npcChanged.getNpc());

		// This used to contain isVisible check as well, but it doesn't seem to be accurate for a lot
		// This MAY for some NPCs which have alternate version (The Kendal) require re-consideration
		if (npcID == newNpcId || (alternateNpcIDs != null && alternateNpcIDs.contains(newNpcId)))
		{
			if (npcs.isEmpty() || allowMultipleHighlights)
			{
				npcs.add(npcChanged.getNpc());
			}
		}
	}

	private void highlightNpc(NPC npc, Color color, Graphics2D graphics)
	{
		switch (questHelper.getConfig().highlightStyleNpcs())
		{
			case CONVEX_HULL:
				OverlayUtil.renderHoverableArea(
					graphics,
					npc.getConvexHull(),
					client.getMouseCanvasPosition(),
					ColorUtil.colorWithAlpha(color, 20),
					questHelper.getConfig().targetOverlayColor().darker(),
					questHelper.getConfig().targetOverlayColor());
				break;
			case OUTLINE:
				modelOutlineRenderer.drawOutline(
					npc,
					questHelper.getConfig().outlineThickness(),
					color,
					questHelper.getConfig().outlineFeathering()
				);
				break;
			case TILE:
				Polygon poly = npc.getCanvasTilePoly();
				if (poly != null)
				{
					OverlayUtil.renderPolygon(graphics, poly, color);
				}
				break;
			default:
		}
	}

	private boolean passesFocusChecks(NPC npc)
	{
		Actor actor = npc.getInteracting();
		boolean passesPlayerCheck = !mustBeFocusedOnPlayer || actor == client.getLocalPlayer();
		if (passesPlayerCheck) return true;

		if (!(actor instanceof NPC)) return false;
		NPC focusedNpc = (NPC) actor;
		return mustBeFocusedOnNpcs == null || mustBeFocusedOnNpcs.isEmpty() || mustBeFocusedOnNpcs.contains(focusedNpc.getId());
	}

	private void highlightNPCs(Graphics2D graphics, QuestHelperPlugin plugin)
	{
		npcs.removeIf(npc -> npc.getId() == -1);

		super.makeWorldOverlayHint(graphics, plugin);

		if (definedPoint != null)
		{
			WorldPoint localWorldPoint = QuestPerspective.getWorldPointConsideringWorldView(client, client.getTopLevelWorldView(), definedPoint.getWorldPoint());
			if (localWorldPoint == null) return;
		}

		Color configColor = getQuestHelper().getConfig().targetOverlayColor();

		for (NPC npc : npcs)
		{
			if (!passesFocusChecks(npc)) continue;
			highlightNpc(npc, configColor, graphics);

			if (questHelper.getConfig().showSymbolOverlay())
			{
				int zOffset = questHelper.getConfig().highlightStyleNpcs() == QuestHelperConfig.NpcHighlightStyle.TILE
					? IMAGE_Z_OFFSET
					: (npc.getLogicalHeight() / 2);

				var iconToUse = this.icon;

				// Find best icon for this NPC
				for (var customIcon : customIcons)
				{
					if (customIcon.getTargetId() == npc.getId())
					{
						iconToUse = customIcon.getIcon();
						break;
					}
				}

				Point imageLocation = npc.getCanvasImageLocation(iconToUse, zOffset);
				if (imageLocation != null)
				{
					OverlayUtil.renderImageLocation(graphics, imageLocation, iconToUse);
				}
			}
		}
	}

	public DetailedQuestStep addAlternateNpcs(Integer... alternateNpcIDs)
	{
		if (this.alternateNpcIDs == null)
		{
			this.alternateNpcIDs = new ArrayList<>();
		}

		this.alternateNpcIDs.addAll(Arrays.asList(alternateNpcIDs));

		return this;
	}

	public DetailedQuestStep addAlternateNpcs(List<Integer> alternateNpcIDs)
	{
		if (this.alternateNpcIDs == null)
		{
			this.alternateNpcIDs = new ArrayList<>();
		}

		this.alternateNpcIDs.addAll(alternateNpcIDs);

		return this;
	}
}
