package me.eldodebug.soar.management.event;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.debug.SelfTest;
import me.eldodebug.soar.management.mods.Mod;

public abstract class Event {

	private boolean cancelled;

	public Event call() {
		this.cancelled = false;
		Event.call(this);
		return this;
	}

	public boolean isCancelled() {
		return this.cancelled;
	}

	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	private static void call(Event event) {
		Data[] handlers = Glide.getInstance().getEventManager().get(event.getClass());

		if (handlers == null) {
			return;
		}

		boolean selfTest = SelfTest.active();
		// snapshot array: handlers that (un)register during dispatch don't disturb this loop
		for (int i = 0; i < handlers.length; i++) {
			Data data = handlers[i];
			Mod tested = selfTest && data.source instanceof Mod ? (Mod) data.source : null;
			if (tested != null && (!tested.isToggled() || SelfTest.handlerDisabled(tested))) {
				continue;
			}
			boolean wasCancelled = event.isCancelled();
			try {
				data.handle.invokeExact(data.source, event);
			} catch (Throwable t) {
				if (tested != null) {
					event.setCancelled(wasCancelled);
					SelfTest.handlerFailed(tested, data.target.getName(), t);
				} else {
					t.printStackTrace();
				}
			}
		}
	}
}
