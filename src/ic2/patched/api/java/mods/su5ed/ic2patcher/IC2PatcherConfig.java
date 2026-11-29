package mods.su5ed.ic2patcher;

import java.io.File;
import java.util.Objects;
import ic2.core.util.Config;

public class IC2PatcherConfig extends net.minecraftforge.common.config.Configuration {

    private static IC2PatcherConfig config;
    /**
     * Determines if new UU System should be used.
     */
    public final boolean newUUCalculator;
    /**
     * Determines if the experimental World Reference patch should be used.
     */
    public final boolean worldReferenceSwitch;
    /**
     * Determines if the experimental Push/Pull tick logic should be used.
     */
    public final boolean enableUpgradeTickInterval;
    /**
     * Determines if the Fluid Cell should act like a normal bucket would.
     */
    public final boolean bucketCell;
    /**
     * Determines if Night Vision in Quantum Suit should be buffed (Removed Blindness effect)
     */
    public final boolean qsNVBuff;
    /**
     * Determines if Fall Damage Reduction in NanoSuit should be absorption instead.
     */
    public final boolean nsFDBuff;
    /**
     * Determines if the Generators should be more fuel efficient (Limit Burn-Rate when Energy Buffer is full).
     */
    public final boolean genEffBuff;
    /**
     * Makes Hard-Coded recipes that use values from <code>general.ini</code> configuration file to be loaded from the recipe .ini configurations instead.
     */
    public final boolean useRecipeInis;
    /**
     * Determines the tick interval of Push/Pull upgrades.
     */
    public final int upgradeTickInterval;
    /**
     * Determines the cooldown after failed push.
     */
    public final int pushCooldown;
    /**
     * Determines the HU per Coil in the Electric Heater.
     */
    public final int huPerCoil;
    /**
     * Determines the HU per Heat Exchanger in the Liquid Heat Exchanger.
     */
    public final int huPerExc;

    protected IC2PatcherConfig(String file) {
        super(new File("config/" + file + ".cfg"));

        bucketCell = this.getBoolean("bucketFluidCell", "patches", true,
            "Adds bucket-like behaviour to the FluidCell, allowing to pickup fluids that aren't adjacent to a block.");

        useRecipeInis = this.getBoolean("useRecipeInis", "patches", false,
            "Makes IC2 Hard-Coded recipes that use values from IC2's \"general.ini\" configuration file be loaded from recipe .ini configuration files instead.\n" +
                "By default, this is disabled to keep compatibility with modpacks that don't ship IC2-Patcher by default.\n" +
                "Machines that don't offer any customizability for their hard-coded recipes have recipe .ini support enabled by default.");

        enableUpgradeTickInterval = this.getBoolean("enableUpgradeTickInterval", "patches", false,
            "[Experimental] Forces the Push/Pull upgrades to tick only once every x ticks with few exceptions. If false, uses default IC2 behaviour.");

        upgradeTickInterval = this.getInt("upgradeSlotTickInterval", "patches", 5, 1, 100,
            "[Experimental] Forces the Push/Pull upgrades to tick only once every x ticks with few exceptions.\n" +
                "- For Push: Ticked if output is full, if transfer failed, triggers a cooldown.\n" +
                "- For Pull: Tick is skipped if output/input is full.\n ");

        pushCooldown = this.getInt("pushUpgradeCooldown", "patches", 20, 1, 1200,
            "[Experimental] Determines cooldown (in ticks) of push upgrades, after failed item transfer.");

        worldReferenceSwitch = this.getBoolean("worldReferenceSwitch", "patches", false,
            "[Experimental] Changes the way EnergyNet handles and stores World Reference, to possibly fix randomly disconnecting wires.\n" +
                "Enabling this switches out the previous patch for this new solution. Please report any issues related to EnergyNet if you have this patch enabled.\n" +
                "Creating a backup of the world before turning this patch on is recommended.");

        newUUCalculator = this.getBoolean("newUUMatterCalculator", "patches", false,
            "[Experimental] Replaces the original UU-Matter calculator with a completely custom solution.\n" +
                "This will affect UU-Values being calculated, to be possibly more \"fair\" than the defaults," +
                " and should resolve compatibility issues with mods that cause crashes of original solution.");

        qsNVBuff = this.getBoolean("buffedQuantumSuitNV", "balance", true,
            "Makes QuantumSuit Night Vision fully automatic, removing the blindness effect if the surrounds are too bright, only removing the Night Vision effect in that situation.");

        nsFDBuff = this.getBoolean("buffedNanoSuitFallDamageReduction", "balance", true,
            "Makes NanoSuit absorb up to 10 fall damage, instead of applying the full fall damage if it's higher than 10.");

        genEffBuff = this.getBoolean("efficientGenerators", "balance", true,
            "Changes the behaviour of the generators to limit the burn-rate if the energy buffer is full, making them more fuel efficient.");

        huPerCoil = this.getInt("huPerCoil", "balance", 10,
            0, 1000, "Determines the efficiency of Coils in the Electric Heater [HU produced per Coil].");

        huPerExc = this.getInt("huPerExchanger", "balance", 10, 1, 1000,
            "Determines the efficiency of Heat Exchangers in the Liquid Heat Exchanger [HU transferred per Exchanger].");

        if (this.hasChanged()) this.save();
    }

    public static IC2PatcherConfig get() {
        if (config == null) {
            set(new IC2PatcherConfig("IC2-Patcher"));
            config.load();
        }
        return config;
    }

    /**
     * Adds/removes default values for keys added to the original IC2 Config.
     * @param config Configuration to modify.
     * @implSpec Most configuration options should be specified in the IC2-Patcher configuration directly.
     * This extension is for configuration options that extend/fix IC2 config issues
     * (like lack of balance config for Creosote oil)
     */
    public static void patchIC2Config(Config config) {
        config.set("balance/energy/generator/semiFluidCreosote", 1.0f);
        config.set("balance/energy/heatgenerator/semiFluidCreosote", 1.0f);
        config.getSub("balance/energy/generator").sort();
        config.getSub("balance/energy/heatgenerator").sort();
        handleRecipeIniChanges(config);
    }

    /**
     * Used to translate old configuration values from the currently loaded config to new values.
     * @param config currently loaded main configuration file.
     */
    public static void upgradeIC2Config(Config config) {
        handleRecipeIniChanges(config);
    }

    private static void handleRecipeIniChanges(Config config) {
        if (IC2PatcherConfig.get().useRecipeInis) {
            config.remove("balance/fermenter/need_amount_biomass_per_run");
            config.remove("balance/fermenter/output_amount_biogas_per_run");
            config.remove("balance/fermenter/hU_per_run");
        }
    }

    protected static void set(IC2PatcherConfig config) {
        IC2PatcherConfig.config = Objects.requireNonNull(config);
    }
}