package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import com.nucleolab.sample.SampleContent;
import net.minecraft.world.item.ItemStack;

import static com.nucleolab.detector.DetectorContent.*;

/** Charge input on the MCA. Ion chambers measure current and G-M tubes saturate,
 * so neither is a pulse height spectrometer. Never apply a PMT calibration here. */
public record PulseAcquisition(String detector, String source, double peak, double width, double[] counts) {
    public static boolean accepts(ItemStack s) {
        return s.is(SEMICONDUCTOR_DETECTOR.get()) || s.is(GAS_DETECTOR_ASSEMBLY.get())
                &&GasDetectorItem.data(s).archetype()==DetectorArchetype.PROPORTIONAL_COUNTER;
    }

    public static PulseAcquisition read(ItemStack detector,ItemStack source) {
        var sample=source.get(SampleContent.COMPONENT.get());
        if(sample==null||!accepts(detector))return null;
        String id=sample.primaryNuclideId();
        if(detector.is(SEMICONDUCTOR_DETECTOR.get())){
            var chip=SemiconductorDetectorItem.data(detector);
            if(!chip.calibrated())return null;
            var r=SemiconductorDetectorSimulator.evaluate(new SemiconductorDetectorSimulator.TestBenchInput(
                    chip.toSpec(),chip.calibratedBiasV(),ReadoutFrontend.CHARGE_SENSITIVE_PREAMP,
                    true,true,EnvironmentMode.ROOM_295K,id));
            if(!r.calibrationReady()||r.identifiedNuclideId().isEmpty())return null;
            return new PulseAcquisition(chip.archetypeId(),r.identifiedNuclideId(),
                    r.peakEnergyKeV(),r.fwhmPercent(),r.spectrum64());
        }
        var tube=GasDetectorItem.data(detector);
        var nuclide=NuclideRegistry.all().get(id);
        if(!tube.calibrated()||nuclide==null)return null;
        var r=GasDetectorSimulator.evaluate(new GasDetectorSimulator.TestBenchInput(tube.toSpec(),
                tube.wiringScheme(),tube.wiringScheme()==GasDetectorSimulator.WiringScheme.SCHEME_A_ANODE_POS_HV,
                true,tube.calibratedVoltageV(),1200,35,true,false));
        if(!r.calibrationReady())return null;
        // Thin alpha standard in the counting volume, 64 channels from 0 to 10 MeV.
        double[] counts=new double[64];
        double peak=0,most=0;
        for(var branch:nuclide.branches())for(var e:branch.emissions()){
            if(e.type()!=RadiationType.ALPHA||e.energyMeV()<=0||e.energyMeV()>=10)continue;
            double weight=branch.branchingRatio()*e.intensityPerDecay();
            double sigma=e.energyMeV()*r.proportionalFwhmPercent()/235.482;
            if(weight>most){peak=e.energyMeV()*1000;most=weight;}
            for(int i=0;i<counts.length;i++){
                double d=((i+.5)*10/64-e.energyMeV())/sigma;
                counts[i]+=weight*Math.exp(-.5*d*d);
            }
        }
        return most==0?null:new PulseAcquisition(tube.archetypeId(),id,peak,r.proportionalFwhmPercent(),counts);
    }
}