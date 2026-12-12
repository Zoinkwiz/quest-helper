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
package com.questhelper.requirements.conditional;

import com.questhelper.requirements.Requirement;
import com.questhelper.requirements.util.LogicType;
import lombok.Getter;
import lombok.Setter;
import net.runelite.api.Client;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public abstract class ConditionForStep implements InitializableRequirement
{
	@Setter
	@Getter
	protected boolean hasPassed;
	protected boolean onlyNeedToPassOnce;
	@Getter
	protected LogicType logicType;

	@Getter
	protected List<Requirement> conditions = new ArrayList<>();

	@Nullable
	private volatile Boolean debugOverride;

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
	abstract public boolean checkInternal(Client client);

	@Override
	public void initialize(Client client)
	{
		conditions.stream()
			.filter(InitializableRequirement.class::isInstance)
			.forEach(req -> ((InitializableRequirement) req).initialize(client));
	}

	@Override
	public void updateHandler()
	{
		conditions.stream()
			.filter(InitializableRequirement.class::isInstance)
			.forEach(req -> ((InitializableRequirement) req).updateHandler());
	}

	@Setter
	private String text = "";

	@Nonnull
	@Override
	public String getDisplayText()
	{
		return this.text;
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
