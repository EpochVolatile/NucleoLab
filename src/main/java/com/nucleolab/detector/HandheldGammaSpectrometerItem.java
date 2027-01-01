package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GammaSpectrumSimulator;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Portable Radioisotope Identification Device (RIID) Handheld Gamma Spectrometer.
 * Unlike a blind Geiger-Müller counter, a calibrated CsI(Tl)+SiPM or NaI(Tl)+PMT handheld
 * spectrometer acquires gamma photopeaks in the field to identify emitting isotopes!
 * - Shift+Right-Click with a DetectorProbeItem in offhand swaps the installed probe.
 * - Right-Click scans an offhand NuclideSampleItem or nearby gamma radiation fields.
 */
public final class HandheldGammaSpectrometerItem extends Item {
    public HandheldGammaSpectrometerItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack withProbe(DetectorProbeComponent probe) {
        var stack = DetectorContent.HANDHELD_SPECTROMETER.toStack();
        stack.set(DetectorContent.PROBE_DATA.get(), probe);
        return stack;
    }

    public static DetectorProbeComponent installedProbe(ItemStack stack) {
        return stack.get(DetectorContent.PROBE_DATA.get());
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!(level instanceof ServerLevel server) || server.getGameTime() % 40 != 0) return;
        var p = stack.get(DetectorContent.PROBE_DATA.get());
        if (p == null || p.crystal().hermeticSealed() || p.archetype().hygroscopicity <= 0.0) return;
        boolean wet = entity.isInWaterRainOrBubble() || server.isRainingAt(entity.blockPosition().above());
        var next = p.advanceMoisture(server.getGameTime(), wet);
        if (next != p) stack.set(DetectorContent.PROBE_DATA.get(), next);
    }

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("handheld_riid", (p, pos, btn) -> {
            var main = p.getMainHandItem();
            if (main.is(DetectorContent.HANDHELD_SPECTROMETER.get())) scanUi(p, main, p.getOffhandItem());
            else if (p.getOffhandItem().is(DetectorContent.HANDHELD_SPECTROMETER.get())) scanUi(p, p.getOffhandItem(), main);
        });
    }

    private static boolean scanUi(net.minecraft.server.level.ServerPlayer sp, ItemStack self, ItemStack other) {
        if (!com.nucleolab.climate.SchoolNet.supportsUi(sp)) return false;
        var level = sp.serverLevel();
        var probe = self.get(DetectorContent.PROBE_DATA.get());
        var meters = new java.util.ArrayList<com.nucleolab.climate.InfoPanelNet.Meter>();
        var lines = new java.util.ArrayList<Component>();
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.rescan"), true, false));
        int accent = com.nucleolab.climate.InfoPanelNet.CYAN;
        Component sub = Component.literal("RIID");
        if (probe == null) {
            lines.add(Component.translatable("detector.nucleolab.riid.no_probe"));
            accent = com.nucleolab.climate.InfoPanelNet.ALERT;
        } else {
            sub = Component.literal(String.format(Locale.ROOT, "FWHM %.1f%%", probe.measuredFwhm662()));
            var report = OpticalChainModel.evaluate(probe.toAssemblyInput(0.0, 0.0, level.getMaxLocalRawBrightness(sp.blockPosition())));
            if (!report.usableForSpectroscopy()) {
                lines.add(Component.translatable("detector.nucleolab.fault." + report.primaryFault().id));
                accent = com.nucleolab.climate.InfoPanelNet.ALERT;
            } else if (!probe.calibrated()) {
                lines.add(Component.translatable("detector.nucleolab.riid.uncalibrated"));
                accent = com.nucleolab.climate.InfoPanelNet.GOLD;
            } else if (other.is(SampleContent.SAMPLE.get()) && other.get(SampleContent.COMPONENT.get()) != null) {
                var comp = other.get(SampleContent.COMPONENT.get());
                boolean current = com.nucleolab.metrology.InstrumentService.current(self, level.getGameTime());
                if (!current) lines.add(com.nucleolab.team.Collective.text("drift"));
                var spec = GammaSpectrumSimulator.simulate(probe.toAssemblyInput(current ? 0.0 : 0.015, 0.0, 0),
                        probe.toCalibration(), comp.composition(), false);
                if (!spec.identifiedNuclideId().isEmpty()) {
                    double peak = spec.peaks().isEmpty() ? 0.0 : spec.peaks().get(0).calibratedKeV();
                    meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                            Component.translatable("stationui.nucleolab.peak"),
                            Component.literal(String.format(Locale.ROOT, "%.1f keV", peak)),
                            (float) Math.clamp(peak / 2000.0, 0.05, 1.0), com.nucleolab.climate.InfoPanelNet.GREEN));
                    lines.add(Component.translatable("detector.nucleolab.riid.identified",
                            spec.identifiedNuclideId().toUpperCase(Locale.ROOT),
                            String.format(Locale.ROOT, "%.1f", peak),
                            String.format(Locale.ROOT, "%.1f%%", probe.measuredFwhm662())));
                    accent = com.nucleolab.climate.InfoPanelNet.GREEN;
                } else {
                    lines.add(Component.translatable("detector.nucleolab.riid.no_gamma_peak"));
                    accent = com.nucleolab.climate.InfoPanelNet.GOLD;
                }
            } else {
                var dose = RadiationField.at(level, new com.nucleolab.physics.radiation.Vec3d(sp.getX(), sp.getY() + 1.0, sp.getZ()));
                meters.add(new com.nucleolab.climate.InfoPanelNet.Meter(
                        Component.translatable("stationui.nucleolab.gamma_dose"),
                        Component.literal(String.format(Locale.ROOT, "%.2f µSv/h", dose.gamma())),
                        (float) Math.clamp(dose.gamma() / 100.0, 0.0, 1.0),
                        dose.gamma() > 1.0 ? com.nucleolab.climate.InfoPanelNet.GOLD : com.nucleolab.climate.InfoPanelNet.GREEN));
                lines.add(dose.gamma() > 1.0
                        ? Component.translatable("detector.nucleolab.riid.field_gamma",
                                String.format(Locale.ROOT, "%.1f", dose.gamma()),
                                String.format(Locale.ROOT, "%.1f%%", probe.measuredFwhm662()))
                        : Component.translatable("detector.nucleolab.riid.background",
                                String.format(Locale.ROOT, "%.2f", dose.total())));
                accent = dose.gamma() > 1.0 ? com.nucleolab.climate.InfoPanelNet.GOLD : com.nucleolab.climate.InfoPanelNet.GREEN;
            }
        }
        return com.nucleolab.climate.InfoPanelNet.showInteractive(sp, sp.blockPosition(), "handheld_riid",
                self.getHoverName(), sub, meters, lines,
                Component.translatable("detector.nucleolab.riid.usage"), accent, btns);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack self = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack other = player.getItemInHand(otherHand);

        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(self, true);

        // Shift+Right-Click with a detector probe in offhand swaps probes cleanly
        if (player.isShiftKeyDown() && other.is(DetectorContent.DETECTOR_PROBE.get())) {
            var old = self.get(DetectorContent.PROBE_DATA.get());
            self.remove(com.nucleolab.engineering.Engineering.CHECKED_AT.get());
            self.set(DetectorContent.PROBE_DATA.get(), DetectorProbeItem.data(other));
            if (old != null) {
                player.setItemInHand(otherHand, DetectorProbeItem.of(old));
            } else {
                other.shrink(1);
            }
            player.displayClientMessage(Component.translatable("detector.nucleolab.riid.swapped"), true);
            return InteractionResultHolder.consume(self);
        }

        if (player instanceof net.minecraft.server.level.ServerPlayer sp && scanUi(sp, self, other)) {
            return InteractionResultHolder.success(self);
        }

        var probe = self.get(DetectorContent.PROBE_DATA.get());
        if (probe == null) {
            player.displayClientMessage(Component.translatable("detector.nucleolab.riid.no_probe"), true);
            return InteractionResultHolder.fail(self);
        }

        var report = OpticalChainModel.evaluate(probe.toAssemblyInput(0.0, 0.0,
                level.getMaxLocalRawBrightness(player.blockPosition())));
        if (!report.usableForSpectroscopy()) {
            player.displayClientMessage(Component.translatable("detector.nucleolab.fault." + report.primaryFault().id), true);
            return InteractionResultHolder.fail(self);
        }
        if (!probe.calibrated()) {
            player.displayClientMessage(Component.translatable("detector.nucleolab.riid.uncalibrated"), true);
            return InteractionResultHolder.fail(self);
        }

        // Priority 1: scan a nuclide sample held in the offhand
        if (other.is(SampleContent.SAMPLE.get())) {
            var comp = other.get(SampleContent.COMPONENT.get());
            if (comp != null) {
                boolean current=com.nucleolab.metrology.InstrumentService.current(self,level.getGameTime());
                if(!current)player.sendSystemMessage(com.nucleolab.team.Collective.text("drift"));
                var spec = GammaSpectrumSimulator.simulate(probe.toAssemblyInput(current?0.0:0.015, 0.0, 0),
                        probe.toCalibration(), comp.composition(), false);
                if (!spec.identifiedNuclideId().isEmpty()) {
                    double peak = spec.peaks().isEmpty() ? 0.0 : spec.peaks().get(0).calibratedKeV();
                    player.displayClientMessage(Component.translatable("detector.nucleolab.riid.identified",
                            spec.identifiedNuclideId().toUpperCase(Locale.ROOT),
                            String.format(Locale.ROOT, "%.1f", peak),
                            String.format(Locale.ROOT, "%.1f%%", probe.measuredFwhm662())), true);
                    return InteractionResultHolder.success(self);
                }
                player.displayClientMessage(Component.translatable("detector.nucleolab.riid.no_gamma_peak"), true);
                return InteractionResultHolder.success(self);
            }
        }

        // Priority 2: scan local gamma field rate vs background
        if (level instanceof ServerLevel server) {
            var dose = RadiationField.at(server, new com.nucleolab.physics.radiation.Vec3d(
                    player.getX(), player.getY() + 1.0, player.getZ()));
            if (dose.gamma() > 1.0) {
                player.displayClientMessage(Component.translatable("detector.nucleolab.riid.field_gamma",
                        String.format(Locale.ROOT, "%.1f", dose.gamma()),
                        String.format(Locale.ROOT, "%.1f%%", probe.measuredFwhm662())), true);
            } else {
                player.displayClientMessage(Component.translatable("detector.nucleolab.riid.background",
                        String.format(Locale.ROOT, "%.2f", dose.total())), true);
            }
        }
        return InteractionResultHolder.success(self);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var p = stack.get(DetectorContent.PROBE_DATA.get());
        if (p == null) {
            tips.add(Component.translatable("detector.nucleolab.riid.empty_tip").withStyle(ChatFormatting.YELLOW));
            return;
        }
        tips.add(Component.translatable("detector.nucleolab.tip.card_probe",
                Component.translatable("detector.nucleolab.arch." + p.archetype().id),
                Component.translatable("detector.nucleolab.sensor." + p.photodetector().id)).withStyle(ChatFormatting.AQUA));
        tips.add(Component.translatable(p.calibrated() ? "detector.nucleolab.tip.cal_yes" : "detector.nucleolab.tip.cal_no")
                .withStyle(p.calibrated() ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        tips.add(Component.translatable("detector.nucleolab.riid.usage").withStyle(ChatFormatting.GRAY));
    }
}
