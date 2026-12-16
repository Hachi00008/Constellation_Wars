package com.hachi00008.constellationwars;

import com.hachi00008.constellationwars.command.ConstellationCommand;
import com.hachi00008.constellationwars.command.ExtraItemCommand;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

class ConstellationWarsBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(final BootstrapContext context) {

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS.newHandler(event -> {
            ConstellationCommand.register(event.registrar());
            ExtraItemCommand.register(event.registrar());
        }));
    }
}
