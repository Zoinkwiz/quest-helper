package com.questhelper.steps;

import com.questhelper.QuestHelperPlugin;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.player.ShipInPortRequirement;
import com.questhelper.requirements.util.Port;
import com.questhelper.requirements.var.VarbitRequirement;
import com.questhelper.requirements.zone.Zone;
import com.questhelper.requirements.zone.ZoneRequirement;
import java.awt.Graphics2D;
import lombok.Getter;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import static com.questhelper.requirements.util.LogicHelper.and;
import static com.questhelper.requirements.util.LogicHelper.not;
import static com.questhelper.requirements.util.LogicHelper.or;

public class PortTaskStep extends ConditionalStep
{

	@Getter
	private final List<QuestStep> stepsList = new ArrayList<>();

	// Seaman Morris on the Pandemonium docks and Shipwright Sam in Port Sarim
	private static final WorldPoint MORRIS_LOCATION = new WorldPoint(3064, 3003, 0);
	private static final WorldPoint SHIPWRIGHT_SAM_LOCATION = new WorldPoint(3024, 3204, 0);

	public PortTaskStep(QuestHelper questHelper, Port fromPort, Port toPort, Requirement... requirements)
	{
		this(questHelper, fromPort, toPort, -1, requirements);
	}

	/// NOTE: This step is _not_ generic - it is built to only work for Prying Times right now. Needs polishing to work with other ports, although it's only ever user in Prying Times.
	public PortTaskStep(QuestHelper questHelper, Port fromPort, Port toPort, int portTaskId, Requirement... requirements)
	{
		super(questHelper, new SailStep(questHelper, fromPort), requirements);
		stepsList.add(super.getStepsMap().get(null));
		super.getStepsMap().get(null).setText("Go back to " + fromPort.getName() + " and recover your boat from the shipwright, or sail back to " + fromPort.getName() + ".");
		// Not strict on the last boarded boat: a boat recovered by a shipwright is moved to the port before you board it
		ShipInPortRequirement fromPortReq = new ShipInPortRequirement(fromPort, false);
		ZoneRequirement toPortReq = new ZoneRequirement(toPort.getDockZone());

		Requirement cargoForTaskTaken = or(
			and(new VarbitRequirement(VarbitID.PORT_TASK_SLOT_0_ID, portTaskId), new VarbitRequirement(VarbitID.PORT_TASK_SLOT_0_CARGO_TAKEN, 1)),
			and(new VarbitRequirement(VarbitID.PORT_TASK_SLOT_1_ID, portTaskId), new VarbitRequirement(VarbitID.PORT_TASK_SLOT_1_CARGO_TAKEN, 1)),
			and(new VarbitRequirement(VarbitID.PORT_TASK_SLOT_2_ID, portTaskId), new VarbitRequirement(VarbitID.PORT_TASK_SLOT_2_CARGO_TAKEN, 1)),
			and(new VarbitRequirement(VarbitID.PORT_TASK_SLOT_3_ID, portTaskId), new VarbitRequirement(VarbitID.PORT_TASK_SLOT_3_CARGO_TAKEN, 1)),
			and(new VarbitRequirement(VarbitID.PORT_TASK_SLOT_4_ID, portTaskId), new VarbitRequirement(VarbitID.PORT_TASK_SLOT_4_CARGO_TAKEN, 1))
		);
		Requirement holdingCargo = new VarbitRequirement(VarbitID.SAILING_CARRYING_CARGO, 1);
		Requirement notHoldingCargo = new VarbitRequirement(VarbitID.SAILING_CARRYING_CARGO, 0);

		Requirement onShip = new VarbitRequirement(VarbitID.SAILING_PLAYER_IS_ON_PLAYER_BOAT, 1);

		Collection<Integer> cargoHoldIds = new HashSet<>();
		for (int i = ObjectID.SAILING_BOAT_CARGO_HOLD_REGULAR_RAFT; i <= ObjectID.SAILING_BOAT_CARGO_HOLD_ROSEWOOD_LARGE; i++)
		{
			cargoHoldIds.add(i);
		}

		DetailedQuestStep pickupCargo = new ObjectStep(questHelper, ObjectID.DOCK_LOADING_BAY_LEDGER_TABLE_WITHDRAW, fromPort.getLedgerTableLocation(), "Pickup the cargo from the ledger table on the docks of " + fromPort.getName() + ".");
		var placeCargoInHold = new ObjectStep(questHelper, ObjectID.SAILING_BOAT_CARGO_HOLD_REGULAR_RAFT, "Place the cargo in the cargo hold of your ship.");
		placeCargoInHold.addAlternateObjects(cargoHoldIds);
		// SAILING_BOARDED_BOAT is the type of boat slot boarded?
		// TODO: Container tracker for boats
		// The boat is known to be at the start port here (it may have just been recovered there), so point at that port's gangplank
		var boardShipWithCargo = new ObjectStep(questHelper, ObjectID.SAILING_GANGPLANK_EMBARK, fromPort.getGangplankLocation(), "Board your ship in " + fromPort.getName() + ".");
		boardShipWithCargo.addAlternateObjects(ObjectID.SAILING_GANGPLANK_PORT_SARIM);
		SailStep sailToToPort = new SailStep(questHelper, toPort);
		ObjectStep pickupCargoFromHold = new ObjectStep(questHelper, ObjectID.SAILING_BOAT_CARGO_HOLD_REGULAR_RAFT, "Pickup the cargo from the cargo hold of your ship.");
		pickupCargoFromHold.addAlternateObjects(cargoHoldIds);
		DetailedQuestStep deliverCargo = new ObjectStep(questHelper, ObjectID.DOCK_LOADING_BAY_LEDGER_TABLE_DEPOSIT, toPort.getLedgerTableLocation(), "Deliver the cargo to the ledger table on the docks of " + toPort.getName() + ".");
		var portSarimDock = new ZoneRequirement(new Zone(new WorldPoint(3071, 3005, 0), new WorldPoint(3050, 2972, 0)));
		super.addStep(and(or(toPortReq, portSarimDock), cargoForTaskTaken, holdingCargo), deliverCargo);
		super.addStep(and(toPortReq, notHoldingCargo, cargoForTaskTaken), pickupCargoFromHold);
		super.addStep(and(fromPortReq, notHoldingCargo, cargoForTaskTaken), sailToToPort);
		super.addStep(and(fromPortReq, cargoForTaskTaken, holdingCargo, onShip), placeCargoInHold);
		super.addStep(and(fromPortReq, cargoForTaskTaken, holdingCargo), boardShipWithCargo);
		super.addStep(fromPortReq, pickupCargo);

		if (fromPort == Port.PORT_SARIM)
		{
			// Getting the boat back to Port Sarim: from the Pandemonium, Seaman Morris takes you there (or board your own boat),
			// and at Port Sarim the shipwright recovers the boat for a small fee.
			Requirement noCargoYet = not(cargoForTaskTaken);
			ZoneRequirement onPandemonium = new ZoneRequirement(new Zone(new WorldPoint(3030, 2940, 0), new WorldPoint(3090, 3008, 0)));
			ZoneRequirement inPortSarim = new ZoneRequirement(new Zone(new WorldPoint(3010, 3170, 0), new WorldPoint(3070, 3260, 0)));
			ObjectStep boardBoat = new ObjectStep(questHelper, ObjectID.SAILING_GANGPLANK_THE_PANDEMONIUM, Port.PANDEMONIUM.getGangplankLocation(),
				"Board your boat.");
			NpcStep travelBack = new NpcStep(questHelper, NpcID.SEAMAN_MORRIS, MORRIS_LOCATION,
				"Use Seaman Morris's 'Port Sarim' option to travel back, then recover your boat from the shipwright there. Or board your boat at the gangplank and sail back to Port Sarim.")
			{
				@Override
				public void startUp()
				{
					super.startUp();
					eventBus.register(boardBoat);
					boardBoat.startUp();
				}

				@Override
				public void shutDown()
				{
					eventBus.unregister(boardBoat);
					boardBoat.shutDown();
					super.shutDown();
				}

				@Override
				public void makeWorldOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
				{
					super.makeWorldOverlayHint(graphics, plugin);
					boardBoat.makeWorldOverlayHint(graphics, plugin);
				}

				@Override
				public void makeWorldArrowOverlayHint(Graphics2D graphics, QuestHelperPlugin plugin)
				{
					super.makeWorldArrowOverlayHint(graphics, plugin);
					boardBoat.makeWorldArrowOverlayHint(graphics, plugin);
				}
			};
			travelBack.addSubSteps(boardBoat);
			travelBack.addDialogSteps("I'd like to go to Port Sarim.", "Yes please.");
			NpcStep recoverBoat = new NpcStep(questHelper, NpcID.SAILING_SHIPWRIGHT_PORT_SARIM, SHIPWRIGHT_SAM_LOCATION,
				"Recover your boat from Shipwright Sam in Port Sarim.");
			recoverBoat.addDialogStep("I'd like to recover a boat.");
			SailStep sailBack = new SailStep(questHelper, fromPort);
			super.addStep(and(noCargoYet, not(fromPortReq), onShip), sailBack);
			super.addStep(and(noCargoYet, not(fromPortReq), onPandemonium), travelBack);
			super.addStep(and(noCargoYet, not(fromPortReq), inPortSarim), recoverBoat);
			this.stepsList.add(sailBack);
			this.stepsList.add(travelBack);
			this.stepsList.add(recoverBoat);
		}

		this.stepsList.add(pickupCargo);
		this.stepsList.add(boardShipWithCargo);
		this.stepsList.add(placeCargoInHold);
		this.stepsList.add(sailToToPort);
		this.stepsList.add(pickupCargoFromHold);
		this.stepsList.add(deliverCargo);
	}
}
