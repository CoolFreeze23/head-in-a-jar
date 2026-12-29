package com.coolfreeze23.headinajar.compat;

import com.coolfreeze23.headinajar.client.hostfit.HostFit;
import com.coolfreeze23.headinajar.form.Downsizing;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

/**
 * Builds Jade's fitting line from the client's fit files. Show the supported head size for a body with two
 * fittings, or the Reducer Bushing for a downsized head in a single fitting. The first piece supplies the
 * display name when available.
 */
final class JadeFitting {
    private JadeFitting() {
    }

    static Component line(Entity host) {
        HostFit.Fit fit = HostFit.of(host);
        if (fit == null) return null;
        boolean small = HostFit.hasReduced(host.getType()), reduced = Downsizing.headReduced(host);
        if (small && reduced) return Component.translatable("jade.headinajar.fitting.downsized", name(fit));
        if (small) return Component.translatable("jade.headinajar.fitting.full_size", name(fit));
        if (HostFit.bushed(host)) return Component.translatable("jade.headinajar.fitting.bushing", name(fit));
        return Component.translatable("jade.headinajar.fitting", name(fit));
    }

    /** A fit's name, by its first piece ({@code geo/entity/host_fit/<piece>.geo.json}). */
    static Component name(HostFit.Fit fit) {
        if (!fit.pieces().isEmpty()) {
            String path = fit.pieces().get(0).geo().getPath();
            String piece = path.substring(path.lastIndexOf('/') + 1).replace(".geo.json", "");
            String key = "hostfit.headinajar." + piece;
            if (Language.getInstance().has(key)) return Component.translatable(key);
        }
        return Component.translatable("hostfit.headinajar.fitting");
    }
}
