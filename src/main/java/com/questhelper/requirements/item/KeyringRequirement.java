/*
 * Copyright (c) 2022, Zoinkwiz <https://github.com/Zoinkwiz>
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
package com.questhelper.requirements.item;

import com.questhelper.collections.KeyringCollection;
import com.questhelper.managers.QuestContainerManager;
import com.questhelper.requirements.Requirement;
import java.util.Arrays;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.gameval.ItemID;

/// A requirement of a key that can be found on a key ring.
///
/// This requirement helps the bank tag service show the keyring if the key can be found in the player's key ring.
/// It also counts as met when the key is on the key ring and the key ring is carried, since keys on the ring
/// can be used without taking them off.
public class KeyringRequirement extends ItemRequirement
{
	@Getter
	KeyringCollection keyringCollection;

	public KeyringRequirement(String name, KeyringCollection key)
	{
		super(name, key.getItemID());
		this.keyringCollection = key;
		setAdditionalOptions(new OnCarriedKeyRing(key.getItemID()));
	}

	private static class OnCarriedKeyRing implements Requirement
	{
		private final int keyItemId;
		private final ItemRequirement keyRing = new ItemRequirement("Steel key ring", ItemID.FAVOUR_KEY_RING).isNotConsumed();

		OnCarriedKeyRing(int keyItemId)
		{
			this.keyItemId = keyItemId;
		}

		@Override
		public boolean check(Client client)
		{
			boolean onRing = Arrays.stream(QuestContainerManager.getKeyRingData().getItems())
				.anyMatch(item -> item.getId() == keyItemId);
			return onRing && keyRing.check(client);
		}

		@Override
		public String getDisplayText()
		{
			return "On your key ring";
		}
	}

	@Override
	protected KeyringRequirement copyOfClass()
	{
		return new KeyringRequirement(getName(), keyringCollection);
	}
}
