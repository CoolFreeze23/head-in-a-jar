package com.coolfreeze23.headinajar.compat;

import com.coolfreeze23.headinajar.client.hostfit.HostFit;
import com.coolfreeze23.headinajar.form.Downsizing;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

/**
 * 0.8.4, Jade's fitting line on a host (client only: the fit is chosen from this client's fit files, nothing is sent).
 * A small body says which head size its fitting is for ("Small Animals Harness (downsized head)", "Full-Size Yoke
 * (full-size head)"); any other fitted body says its fitting, "with Reducer Bushing" when a downsized head sits in it. A
 * fitting's name is its first piece's ({@code hostfit.headinajar.<piece>}), else the company's plain one.
 */
final class JadeFitting {
    private JadeFitting() {
    }

    static Component line(Entity host) {
        HostFit.Fit fit = HostFit.of(host);
        if (fit == null) return null;
        boolean small = HostFit.hasReduced(host.getType()), reduced = Downsizing.headReduced(host);
        if (small && reduced) return Component.translatable("jade.headinajar.fitting.downsized", name(fit));
        if (small) return Component.translatable("jade.headinajar.fitting.full_size", Component.translatable("hostfit.headinajar.full_size_yoke"));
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
