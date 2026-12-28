package com.nucleolab.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;

public record PlayerDiscoveryData(Set<String> discoveredNuclides, Set<String> completedExperiments,
                                  Set<String> unlockedArticles, Set<String> discoveredParticles,
                                  Set<String> deflections, Set<String> standardModel,
                                  Set<String> reactorArchetypes, Set<String> fusionArchetypes,
                                  Set<String> detectorArchetypes) {
    private static final Codec<Set<String>> IDS = Codec.STRING.listOf()
            .xmap(Set::copyOf, ids -> ids.stream().sorted().toList());
    public static final Codec<PlayerDiscoveryData> CODEC = RecordCodecBuilder.create(b -> b.group(
            IDS.fieldOf("nuclides").forGetter(PlayerDiscoveryData::discoveredNuclides),
            IDS.fieldOf("experiments").forGetter(PlayerDiscoveryData::completedExperiments),
            IDS.fieldOf("articles").forGetter(PlayerDiscoveryData::unlockedArticles),
            IDS.optionalFieldOf("particles", Set.of()).forGetter(PlayerDiscoveryData::discoveredParticles),
            IDS.optionalFieldOf("deflections", Set.of()).forGetter(PlayerDiscoveryData::deflections),
            IDS.optionalFieldOf("standard_model", Set.of()).forGetter(PlayerDiscoveryData::standardModel),
            IDS.optionalFieldOf("reactor_archetypes", Set.of()).forGetter(PlayerDiscoveryData::reactorArchetypes),
            IDS.optionalFieldOf("fusion_archetypes", Set.of()).forGetter(PlayerDiscoveryData::fusionArchetypes),
            IDS.optionalFieldOf("detector_archetypes", Set.of()).forGetter(PlayerDiscoveryData::detectorArchetypes)
    ).apply(b, PlayerDiscoveryData::new));

    public PlayerDiscoveryData {
        discoveredNuclides = Set.copyOf(discoveredNuclides);
        completedExperiments = Set.copyOf(completedExperiments);
        unlockedArticles = Set.copyOf(unlockedArticles);
        discoveredParticles = Set.copyOf(discoveredParticles);
        deflections = Set.copyOf(deflections);
        standardModel = Set.copyOf(standardModel);
        reactorArchetypes = Set.copyOf(reactorArchetypes);
        fusionArchetypes = Set.copyOf(fusionArchetypes);
        detectorArchetypes = Set.copyOf(detectorArchetypes);
    }

    public PlayerDiscoveryData(Set<String> nuclides, Set<String> experiments, Set<String> articles,
                               Set<String> particles, Set<String> bends, Set<String> standardModel,
                               Set<String> reactorArchetypes, Set<String> fusionArchetypes) {
        this(nuclides, experiments, articles, particles, bends, standardModel, reactorArchetypes, fusionArchetypes, Set.of());
    }

    public PlayerDiscoveryData(Set<String> nuclides, Set<String> experiments, Set<String> articles,
                               Set<String> particles, Set<String> bends, Set<String> standardModel,
                               Set<String> reactorArchetypes) {
        this(nuclides, experiments, articles, particles, bends, standardModel, reactorArchetypes, Set.of(), Set.of());
    }

    public PlayerDiscoveryData(Set<String> nuclides, Set<String> experiments, Set<String> articles,
                               Set<String> particles, Set<String> bends, Set<String> standardModel) {
        this(nuclides, experiments, articles, particles, bends, standardModel, Set.of(), Set.of(), Set.of());
    }

    public PlayerDiscoveryData(Set<String> nuclides, Set<String> experiments, Set<String> articles,
                               Set<String> particles, Set<String> bends) {
        this(nuclides, experiments, articles, particles, bends, Set.of(), Set.of(), Set.of(), Set.of());
    }

    public PlayerDiscoveryData(Set<String> nuclides, Set<String> experiments, Set<String> articles) {
        this(nuclides, experiments, articles, Set.of(), Set.of(), Set.of(), Set.of(), Set.of(), Set.of());
    }

    public PlayerDiscoveryData withObservations(Set<String> particles, Set<String> bends) {
        return new PlayerDiscoveryData(discoveredNuclides, completedExperiments, unlockedArticles,
                particles, bends, standardModel, reactorArchetypes, fusionArchetypes, detectorArchetypes);
    }

    public PlayerDiscoveryData withStandardModel(Set<String> ids) {
        return new PlayerDiscoveryData(discoveredNuclides, completedExperiments, unlockedArticles,
                discoveredParticles, deflections, ids, reactorArchetypes, fusionArchetypes, detectorArchetypes);
    }

    public PlayerDiscoveryData withReactorArchetypes(Set<String> ids) {
        return new PlayerDiscoveryData(discoveredNuclides, completedExperiments, unlockedArticles,
                discoveredParticles, deflections, standardModel, ids, fusionArchetypes, detectorArchetypes);
    }

    public PlayerDiscoveryData withFusionArchetypes(Set<String> ids) {
        return new PlayerDiscoveryData(discoveredNuclides, completedExperiments, unlockedArticles,
                discoveredParticles, deflections, standardModel, reactorArchetypes, ids, detectorArchetypes);
    }

    public PlayerDiscoveryData withDetectorArchetypes(Set<String> ids) {
        return new PlayerDiscoveryData(discoveredNuclides, completedExperiments, unlockedArticles,
                discoveredParticles, deflections, standardModel, reactorArchetypes, fusionArchetypes, ids);
    }

    public static PlayerDiscoveryData empty() {
        return new PlayerDiscoveryData(Set.of(), Set.of(), Set.of());
    }

    public boolean completed(Experiment experiment) {
        return completedExperiments.contains(experiment.id);
    }
}
