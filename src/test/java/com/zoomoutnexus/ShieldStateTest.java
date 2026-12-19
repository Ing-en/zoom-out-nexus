package com.zoomoutnexus;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShieldStateTest
{
	private final String[] actions = {"Select", null, "Examine"};
	private boolean listening = true;
	private boolean hidden;

	// Fail on unexpected calls, especially writes to the host's callbacks.
	private final Widget shield = (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(),
		new Class<?>[]{Widget.class}, (proxy, method, args) ->
		{
			switch (method.getName())
			{
				case "getActions": return actions;
				case "clearActions": Arrays.fill(actions, null); return null;
				case "setAction": actions[(int) args[0]] = (String) args[1]; return null;
				case "hasListener": return listening;
				case "setHasListener": listening = (boolean) args[0]; return proxy;
				case "isSelfHidden": return hidden;
				case "setHidden": hidden = (boolean) args[0]; return proxy;
				default: throw new AssertionError(method);
			}
		});

	@Test
	public void restoresSelectAndHoverWithShieldsShownOrHidden()
	{
		for (boolean hide : new boolean[]{true, false})
		{
			ZoomOutNexusPlugin.ShieldState state = new ZoomOutNexusPlugin.ShieldState(shield);
			state.setHidden(shield, hide);
			assertEquals(hide, hidden);
			assertNull(actions[0]);
			assertFalse(listening);
			state.restore(shield, true);
			assertFalse(hidden);
			assertTrue(listening);
			assertArrayEquals(new String[]{"Select", null, "Examine"}, actions);
		}
	}

	@Test
	public void leavesAnAlreadyHiddenShieldAlone()
	{
		hidden = true;
		listening = false;
		ZoomOutNexusPlugin.ShieldState state = new ZoomOutNexusPlugin.ShieldState(shield);
		state.setHidden(shield, true);
		state.restore(shield, true);
		assertTrue(hidden);
		assertFalse(listening);
	}
}
