/*
 * Copyright (c) 2026, herrabanani69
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
package com.questhelper.helpers.quests.theeyesofglouphrie;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure logic for The Eyes of Glouphrie disc puzzle (no RuneLite types, so it can be tested on its own).
 *
 * Disc value = colour (red 1 .. violet 7) x sides (circle 1, triangle 3, square 4, pentagon 5).
 * Item IDs run 9597 (red circle) .. 9624 (violet pentagon): id = 9597 + 4 * colour + shape.
 *
 * Exchanger (OSRS wiki, Yellow circle page): with r left to pay out, if r > 4 it picks a random disc
 * worth at least floor((r - 1) / 2) + 2 and less than r, and repeats; at 4 or less the last disc is fixed
 * (4 green circle, 3 red triangle, 2 orange circle, 1 red circle). Every disc in range is assumed equally likely.
 */
final class DiscSolver
{
	static final int FIRST_ID = 9597;
	static final int LAST_ID = 9624;
	static final String[] COLOURS = {"Red", "Orange", "Yellow", "Green", "Blue", "Indigo", "Violet"};
	static final String[] SHAPES = {"circle", "triangle", "square", "pentagon"};
	static final int[] SIDES = {1, 3, 4, 5};
	static final int MAX_EXCHANGE_IN = 3;
	static final int MAX_EXCHANGE_VALUE = 35; // "You cannot exchange more than 35 points worth at a time"

	static boolean isDisc(int id)
	{
		return id >= FIRST_ID && id <= LAST_ID;
	}

	static int value(int id)
	{
		int k = id - FIRST_ID;
		return (k / 4 + 1) * SIDES[k % 4];
	}

	static String name(int id)
	{
		int k = id - FIRST_ID;
		return COLOURS[k / 4] + " " + SHAPES[k % 4] + " (" + value(id) + ")";
	}

	static int idFor(int colour, int shape)
	{
		return FIRST_ID + 4 * colour + shape;
	}

	static final java.util.Comparator<Integer> BY_VALUE = (x, y) -> value(x) != value(y) ? Integer.compare(value(x), value(y)) : Integer.compare(x, y);

	// ---------- exchanger outcomes ----------

	private static final Map<Integer, Map<List<Integer>, Double>> MEMO = new HashMap<>();

	/** Every possible set of discs (sorted item IDs) the exchanger can give for a total, with its chance. */
	static Map<List<Integer>, Double> exchange(int total)
	{
		Map<List<Integer>, Double> m = MEMO.get(total);
		if (m != null)
		{
			return m;
		}
		m = new HashMap<>();
		if (total <= 0)
		{
			m.put(Collections.emptyList(), 1.0);
		}
		else if (total <= 4)
		{
			int id = total == 4 ? idFor(3, 0) : total == 3 ? idFor(0, 1) : total == 2 ? idFor(1, 0) : idFor(0, 0);
			m.put(Collections.singletonList(id), 1.0);
		}
		else
		{
			int lo = (total - 1) / 2 + 2;
			List<Integer> options = new ArrayList<>();
			for (int id = FIRST_ID; id <= LAST_ID; id++)
			{
				int v = value(id);
				if (v >= lo && v < total)
				{
					options.add(id);
				}
			}
			for (int id : options)
			{
				for (Map.Entry<List<Integer>, Double> rest : exchange(total - value(id)).entrySet())
				{
					List<Integer> out = new ArrayList<>(rest.getKey());
					out.add(id);
					Collections.sort(out);
					m.merge(Collections.unmodifiableList(out), rest.getValue() / options.size(), Double::sum);
				}
			}
		}
		MEMO.put(total, m);
		return m;
	}

	// ---------- goals ----------

	/** One machine part: needs exactly `count` discs adding up to `sum`. */
	static final class Part
	{
		final String label;
		final int count;
		final int sum;

		Part(String label, int count, int sum)
		{
			this.label = label;
			this.count = count;
			this.sum = sum;
		}
	}

	/** Discs (item IDs) to use for each part, or null if the inventory can't do all parts at once. */
	static List<List<Integer>> assign(List<Integer> discs, List<Part> parts)
	{
		List<Integer> pool = new ArrayList<>(discs);
		pool.sort(BY_VALUE);
		List<List<Integer>> out = new ArrayList<>();
		return assignFrom(pool, parts, 0, out) ? out : null;
	}

	private static boolean assignFrom(List<Integer> pool, List<Part> parts, int p, List<List<Integer>> out)
	{
		if (p == parts.size())
		{
			return true;
		}
		Part part = parts.get(p);
		List<List<Integer>> combos = new ArrayList<>();
		combos(pool, part.count, part.sum, 0, new ArrayList<>(), combos);
		for (List<Integer> c : combos)
		{
			List<Integer> rest = new ArrayList<>(pool);
			for (int id : c)
			{
				rest.remove(Integer.valueOf(id));
			}
			out.add(c);
			if (assignFrom(rest, parts, p + 1, out))
			{
				return true;
			}
			out.remove(out.size() - 1);
		}
		return false;
	}

	private static void combos(List<Integer> pool, int count, int sum, int start, List<Integer> cur, List<List<Integer>> out)
	{
		if (count == 0)
		{
			if (sum == 0)
			{
				out.add(new ArrayList<>(cur));
			}
			return;
		}
		Integer prev = null;
		for (int i = start; i < pool.size(); i++)
		{
			int id = pool.get(i);
			if (prev != null && prev == id)
			{
				continue; // same disc type already tried at this depth
			}
			prev = id;
			int v = value(id);
			if (v > sum)
			{
				break; // pool is sorted by value
			}
			cur.add(id);
			combos(pool, count - 1, sum - v, i + 1, cur, out);
			cur.remove(cur.size() - 1);
		}
	}

	/** How many parts could be filled (greedy, in order) - used to rank exchanges when none finishes the job. */
	static int partsDoable(List<Integer> discs, List<Part> parts)
	{
		int best = 0;
		for (int k = parts.size(); k >= 1; k--)
		{
			List<Part> sub = parts.subList(0, k);
			if (assign(discs, sub) != null)
			{
				return k;
			}
		}
		// also try each part on its own
		for (Part part : parts)
		{
			if (assign(discs, Collections.singletonList(part)) != null)
			{
				best = Math.max(best, 1);
			}
		}
		return best;
	}

	// ---------- exchange advice ----------

	static final class Advice
	{
		List<Integer> insert = Collections.emptyList();
		/** Outputs worth accepting (sorted item IDs); anything else: exchange again for a new offer. */
		List<List<Integer>> wanted = new ArrayList<>();
		/** Chance that one offer is one of the wanted ones. */
		double chance;
		/** How many parts can be filled after accepting a wanted offer. */
		int partsAfter;
		boolean finishes;
	}

	/** Total value of some discs. */
	static int total(List<Integer> discs)
	{
		int t = 0;
		for (int id : discs)
		{
			t += value(id);
		}
		return t;
	}

	/**
	 * Best discs to feed the exchanger (up to 3, worth at most 35). The exchanger can be operated again and again
	 * until it offers a wanted set, so the advice is the input whose best possible offer gets furthest, and which
	 * offers it most often. Null if no exchange gets any closer.
	 */
	static Advice bestExchange(List<Integer> discs, List<Part> parts)
	{
		if (assign(discs, parts) != null)
		{
			return null;
		}
		int now = partsDoable(discs, parts);
		Advice best = null;
		List<Integer> types = new ArrayList<>(discs);
		Collections.sort(types);
		List<List<Integer>> inserts = new ArrayList<>();
		for (int n = 1; n <= MAX_EXCHANGE_IN; n++)
		{
			subsets(types, n, 0, new ArrayList<>(), inserts);
		}
		Map<List<Integer>, Boolean> seen = new HashMap<>();
		for (List<Integer> ins : inserts)
		{
			int sum = total(ins);
			if (sum > MAX_EXCHANGE_VALUE || seen.put(ins, true) != null)
			{
				continue;
			}
			List<Integer> rest = new ArrayList<>(discs);
			for (int id : ins)
			{
				rest.remove(Integer.valueOf(id));
			}
			Advice a = new Advice();
			a.insert = ins;
			a.partsAfter = -1;
			for (Map.Entry<List<Integer>, Double> e : exchange(sum).entrySet())
			{
				List<Integer> out = new ArrayList<>(e.getKey());
				out.sort(BY_VALUE);
				List<Integer> sortedIns = new ArrayList<>(ins);
				sortedIns.sort(BY_VALUE);
				if (out.equals(sortedIns))
				{
					continue; // getting the same discs back changes nothing
				}
				List<Integer> after = new ArrayList<>(rest);
				after.addAll(e.getKey());
				int score = assign(after, parts) != null ? parts.size() + 1 : partsDoable(after, parts);
				if (score > a.partsAfter)
				{
					a.partsAfter = score;
					a.wanted.clear();
					a.chance = 0;
				}
				if (score == a.partsAfter)
				{
					a.wanted.add(sorted(e.getKey()));
					a.chance += e.getValue();
				}
			}
			a.finishes = a.partsAfter > parts.size();
			if (a.partsAfter < 0)
			{
				continue;
			}
			if (best == null || a.partsAfter > best.partsAfter
				|| (a.partsAfter == best.partsAfter && (a.chance > best.chance + 1e-9
				|| (Math.abs(a.chance - best.chance) < 1e-9 && a.insert.size() < best.insert.size()))))
			{
				best = a;
			}
		}
		// an exchange that gets no further than now is no help (unless nothing at all can be filled yet)
		if (best == null || best.partsAfter <= now)
		{
			return null;
		}
		return best;
	}

	static List<Integer> sorted(List<Integer> ids)
	{
		List<Integer> s = new ArrayList<>(ids);
		Collections.sort(s);
		return s;
	}

	private static void subsets(List<Integer> pool, int n, int start, List<Integer> cur, List<List<Integer>> out)
	{
		if (n == 0)
		{
			out.add(new ArrayList<>(cur));
			return;
		}
		Integer prev = null;
		for (int i = start; i < pool.size(); i++)
		{
			if (prev != null && prev.equals(pool.get(i)))
			{
				continue;
			}
			prev = pool.get(i);
			cur.add(pool.get(i));
			subsets(pool, n - 1, i + 1, cur, out);
			cur.remove(cur.size() - 1);
		}
	}

	static String names(List<Integer> ids)
	{
		List<String> s = new ArrayList<>();
		for (int id : ids)
		{
			s.add(name(id));
		}
		return String.join(" + ", s);
	}

}
