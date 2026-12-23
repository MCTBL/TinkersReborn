package mctbl.tinkersreborn.library;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import org.apache.commons.lang3.tuple.Pair;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import mctbl.tinkersreborn.TinkersReborn;
import mctbl.tinkersreborn.TinkersRebornConfig;
import mctbl.tinkersreborn.common.TinkersRebornGeneral;
import mctbl.tinkersreborn.library.crafting.AlloyRecipe;
import mctbl.tinkersreborn.library.manuals.TinkersRebornRecipeHolder;
import mctbl.tinkersreborn.library.manuals.TinkersRebornRecipeHolder.RecipeType;
import mctbl.tinkersreborn.library.materials.MaterialStatusType;
import mctbl.tinkersreborn.library.materials.TinkersRebornMaterial;
import mctbl.tinkersreborn.library.materials.TinkersRebornMaterial.RenderMaterial;
import mctbl.tinkersreborn.library.smeltery.CastingRecipe;
import mctbl.tinkersreborn.library.smeltery.ICastingRecipe;
import mctbl.tinkersreborn.library.smeltery.PreferenceCastingRecipe;
import mctbl.tinkersreborn.library.tools.IModifier;
import mctbl.tinkersreborn.library.tools.ToolCore;
import mctbl.tinkersreborn.library.utils.DryingRecipe;
import mctbl.tinkersreborn.library.utils.HeadDropCallback;
import mctbl.tinkersreborn.library.utils.RecipeMatch;
import mctbl.tinkersreborn.smeltery.blocks.TinkersRebornFluid;
import mctbl.tinkersreborn.smeltery.utils.MaterialIntegration;
import mctbl.tinkersreborn.smeltery.utils.MeltingRecipe;
import mctbl.tinkersreborn.smeltery.utils.TinkersRebornFuelRecord;
import mctbl.tinkersreborn.tools.TinkersRebornTools;
import mctbl.tinkersreborn.tools.items.Pattern;
import mctbl.tinkersreborn.tools.items.TinkersRebornToolPart;
import mctbl.tinkersreborn.util.TinkersRebornUtils;

public class TinkersRebornRegistry implements ITinkersRebornModule {

    public static TinkersRebornRegistry instance = new TinkersRebornRegistry();

    private TinkersRebornRegistry() {}

    public static TinkersRebornCreativeTab blockTab;
    public static TinkersRebornCreativeTab toolsTab;
    public static TinkersRebornCreativeTab weaponsTab;
    public static TinkersRebornCreativeTab projectileTab;
    public static TinkersRebornCreativeTab partsTab;
    public static TinkersRebornCreativeTab shieldTab;
    public static TinkersRebornCreativeTab miscTab;

    protected static final List<ToolCore> tools = new ArrayList<>();
    protected static final Map<String, ToolCore> toolNameMap = new HashMap<>();
    protected static final Map<String, TinkersRebornToolPart> toolPartNameMap = new HashMap<>();
    protected static final List<ToolCore> toolStationCrafting = new ArrayList<>();
    protected static final List<ToolCore> toolForgeCrafting = new ArrayList<>();

    protected static final List<TinkersRebornMaterial> allMaterialsList = new ArrayList<>();
    protected static final Map<String, TinkersRebornMaterial> materialIdentifierMaps = new LinkedHashMap<>();
    protected static final Map<String, RenderMaterial> renderMaterials = new HashMap<>();

    protected static final Map<String, IModifier> modifierAndTraitIdentifierMaps = new LinkedHashMap<>();

    // contains all fluid that tinkers reborn registered
    protected static final Map<String, TinkersRebornFluid> allTinkersFluidMap = new LinkedHashMap<>();
    protected static final Map<Fluid, TinkersRebornFuelRecord> allAllowFuel = new LinkedHashMap<>();
    protected static final List<FluidStack> fluidForCast = new ArrayList<>();

    protected static final Multimap<Class<? extends EntityLivingBase>, HeadDropCallback> headDrops = ArrayListMultimap
        .create();
    protected static final List<MeltingRecipe> meltingRegistry = new ArrayList<>();
    protected static final List<ICastingRecipe> tableCastRegistry = new ArrayList<>();
    protected static final List<ICastingRecipe> basinCastRegistry = new ArrayList<>();

    protected static final Map<String, FluidStack> entityMeltingRegistry = new HashMap<>();
    private static List<AlloyRecipe> alloyRegistry = new ArrayList<>();
    protected static final List<MaterialIntegration> materialIntegrations = new ArrayList<>();
    protected static final List<ItemStack> meltingBlacklist = new ArrayList<>();

    protected static final Map<Fluid, Set<Pair<String, Integer>>> knownOreFluids = new HashMap<>();

    protected static final List<DryingRecipe> dryingRegistry = new ArrayList<>();

    protected static final Map<String, Object> manualIcons = new HashMap<>();
    protected static final Map<String, TinkersRebornRecipeHolder[]> recipeIcons = new HashMap<>();

    @Override
    public void preInit(FMLPreInitializationEvent e) {
        initCreativeTab();
        this.initRegistry();
    }

    @Override
    public void init(FMLInitializationEvent e) {
        // Nothing
    }

    @Override
    public void postInit(FMLPostInitializationEvent e) {
        setCreativeTab();
    }

    private void initCreativeTab() {
        blockTab = new TinkersRebornCreativeTab("TinkersRebornBlocks");
        toolsTab = new TinkersRebornCreativeTab("TinkersRebornTools");
        weaponsTab = new TinkersRebornCreativeTab("TinkersRebornWeapons");
        projectileTab = new TinkersRebornCreativeTab("TinkersRebornProjectile");
        partsTab = new TinkersRebornCreativeTab("TinkersRebornParts");
        shieldTab = new TinkersRebornCreativeTab("TinkersRebornShields");
        miscTab = new TinkersRebornCreativeTab("TinkersRebornMisc");
    }

    private static void setCreativeTab() {
        blockTab.init(new ItemStack(TinkersRebornGeneral.goldHead));
        toolsTab.init(TinkersRebornTools.pickaxe.getToolForRender());
        weaponsTab.init(TinkersRebornTools.broadSword.getToolForRender());
        projectileTab.init(TinkersRebornTools.arrow.getToolForRender());
        partsTab.init(TinkersRebornTools.pickaxeHead.getNewPartWithMaterial(TinkersRebornTools.woodMaterial));
        shieldTab.init(TinkersRebornTools.roundShield.getToolForRender());
        miscTab.init(new ItemStack(TinkersRebornGeneral.heartCanister, 1, 2));
    }

    private void initRegistry() {
        this.initRenderMaterial();
    }

    private void initRenderMaterial() {
        renderMaterials.put("_internal_render1", new RenderMaterial("_internal_render1", 0XC1C1C1));
        renderMaterials.put("_internal_render2", new RenderMaterial("_internal_render2", 0X684E1E));
        renderMaterials.put("_internal_render3", new RenderMaterial("_internal_render3", 0X2376DD));
        renderMaterials.put("_internal_render4", new RenderMaterial("_internal_render4", 0X7146B0));
    }

    public static void addMaterialToMap(TinkersRebornMaterial m) {
        materialIdentifierMaps.put(m.identifier, m);
        allMaterialsList.add(m);
    }

    public static TinkersRebornMaterial getMaterialByIdentifier(String identifier) {
        return materialIdentifierMaps.getOrDefault(identifier, TinkersRebornMaterial.UNKNOWN);
    }

    public static TinkersRebornFluid getFluidByIdentifier(String identifier) {
        return allTinkersFluidMap.get(identifier);
    }

    public static void registerFluid(TinkersRebornFluid fluid) {
        allTinkersFluidMap.put(fluid.identifier, fluid);
    }

    /**
     * Call before adding a trait to a material. Checks consistency and takes care
     * everything is in a consistent state. Registers the trait if it's not
     * registered, takes events into account.
     */
    public static boolean checkMaterialTrait(TinkersRebornMaterial material, IModifier trait,
        MaterialStatusType staus) {
        if (material == null) {
            TinkersReborn.LOG.fatal("Could not add Trait \"{}\": Material is null", trait.getIdentifier());
            return false;
        }

        addModifierAndTrait(trait);

        return true;
    }

    public static void addModifierAndTrait(IModifier trait) {
        modifierAndTraitIdentifierMaps.put(trait.getIdentifier(), trait);
    }

    /**
     * Registers an alternate identifier for a modifier or trait.
     * <p>
     * Leveled traits use this to expose all concrete traits (for example
     * {@code magnetic1} and {@code magnetic2}) through one shared modifier data
     * identifier ({@code magnetic}).
     */
    public static void addModifierAndTraitAlias(IModifier trait, String alias) {
        modifierAndTraitIdentifierMaps.put(alias, trait);
    }

    public static IModifier getModifierAndTrait(String identifier) {
        return modifierAndTraitIdentifierMaps.get(identifier);
    }

    public static List<IModifier> getAllModifier() {
        return ImmutableList.copyOf(modifierAndTraitIdentifierMaps.values());
    }

    public static void registerTool(ToolCore tool) {
        tools.add(tool);
        toolNameMap.put(tool.toolTypeName, tool);
    }

    public static List<ToolCore> getAllTools() {
        return ImmutableList.copyOf(tools);
    }

    public static void registerToolPart(TinkersRebornToolPart part) {
        toolPartNameMap.put(part.texture, part);
    }

    public static TinkersRebornToolPart getToolPartByPartName(String name) {
        return toolPartNameMap.getOrDefault(name, null);
    }

    public static Collection<TinkersRebornToolPart> getAllToolParts() {
        return toolPartNameMap.values();
    }

    /**
     * Adds a tool to the Crafting UI of both the Tool Station as well as the Tool
     * Forge
     */
    public static void registerToolCrafting(ToolCore tool) {
        registerToolStationCrafting(tool);
        registerToolForgeCrafting(tool);
    }

    /** Adds a tool to the Crafting UI of the Tool Station */
    public static void registerToolStationCrafting(ToolCore tool) {
        toolStationCrafting.add(tool);
    }

    /** Adds a tool to the Crafting UI of the Tool Forge */
    public static void registerToolForgeCrafting(ToolCore tool) {
        toolForgeCrafting.add(tool);
    }

    /**
     * Registers a beheading head drop for an entity
     *
     * @param clazz Entity class
     * @param head  Head that drops from that entity
     */
    public static void registerHeadDrop(Class<? extends EntityLivingBase> clazz, ItemStack head) {
        registerHeadDrop(clazz, e -> head.copy());
    }

    /**
     * Registers a beheading head drop for an entity with a callback.
     * Use this when the dropped ItemStack depends on the entity instance,
     * e.g. player heads that need a GameProfile written to NBT.
     *
     * @param clazz    Entity class
     * @param callback Function that produces the head ItemStack from the entity
     */
    public static void registerHeadDrop(Class<? extends EntityLivingBase> clazz, HeadDropCallback callback) {
        headDrops.put(clazz, callback);
        TinkersReborn.LOG.info("Registered head drop for {}", clazz.getSimpleName());
    }

    /**
     * Registers a beheading head drop for all entities that extend the given class.
     * Iterates EntityList.stringToClassMapping to find all registered subclasses.
     *
     * @param clazz Parent entity class
     * @param head  Head that drops from matching entities
     */
    @SuppressWarnings("unchecked")
    public static void registerHeadDropForAll(Class<? extends EntityLivingBase> clazz, ItemStack head) {
        for (Class<? extends Entity> obj : EntityList.stringToClassMapping.values()) {
            if (clazz.isAssignableFrom(obj) && EntityLivingBase.class.isAssignableFrom(obj)) {
                registerHeadDrop((Class<? extends EntityLivingBase>) obj, head);
            }
        }
    }

    /**
     * Gets the heads that would be dropped by an entity.
     * Checks all registered head drops using isAssignableFrom for inheritance matching.
     * Each matching callback is invoked with the entity to produce the ItemStack.
     *
     * @param entity Entity to check
     * @return A collection of the entity's head drops (may contain multiple entries)
     */
    public static Collection<ItemStack> getHeadDrops(EntityLivingBase entity) {
        Collection<ItemStack> drops = new ArrayList<>();
        for (HeadDropCallback callback : headDrops.get(entity.getClass())) {
            ItemStack stack = callback.getHeadDrop(entity);
            if (!TinkersRebornUtils.isStackEmpty(stack)) {
                drops.add(stack.copy());
            }
        }
        // Also check parent classes for registered drops (isAssignableFrom)
        for (Map.Entry<Class<? extends EntityLivingBase>, HeadDropCallback> entry : headDrops.entries()) {
            if (entry.getKey()
                .isAssignableFrom(entity.getClass()) && entry.getKey() != entity.getClass()) {
                ItemStack stack = entry.getValue()
                    .getHeadDrop(entity);
                if (!TinkersRebornUtils.isStackEmpty(stack)) {
                    drops.add(stack.copy());
                }
            }
        }
        return drops;
    }

    /**
     * consume fuel.amount can make multi work how many ticks
     * 
     * @param fuel
     * @param tick
     * @param multi
     */
    public static void registerFuel(FluidStack fuel, int fuelDuration, float temperatureMulti) {
        allAllowFuel.put(fuel.getFluid(), new TinkersRebornFuelRecord(fuel, fuelDuration, temperatureMulti));
    }

    public static boolean isSmelteryFuel(FluidStack fluid) {
        return allAllowFuel.containsKey(fluid.getFluid());
    }

    /**
     * Reduces the fluidstack by one increment of the fuel and returns how much fuel
     * duration it gives.
     */
    public static int consumeSmelteryFuel(FluidStack in) {
        for (Map.Entry<Fluid, TinkersRebornFuelRecord> entry : allAllowFuel.entrySet()) {
            if (in.getFluid() == entry.getKey()) {
                FluidStack fuel = entry.getValue()
                    .getFuel();
                int out = entry.getValue()
                    .getFuelDuration();
                if (in.amount < fuel.amount) {
                    float coeff = (float) in.amount / (float) fuel.amount;
                    out = Math.round(coeff * out);
                    in.amount = 0;
                } else {
                    in.amount -= fuel.amount;
                }

                return out;
            }
        }
        return 0;
    }

    public static TinkersRebornFuelRecord getSmelteryFuelRecord(FluidStack in) {
        return allAllowFuel.get(in.getFluid());
    }

    /**
     * Registers this item with all its metadatas to melt into amount of the given
     * fluid.
     */
    public static void registerMelting(Item item, Fluid fluid, int amount) {
        ItemStack stack = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE);
        registerMelting(new MeltingRecipe(new RecipeMatch.Item(stack, 1, amount), fluid));
    }

    /**
     * Registers this block with all its metadatas to melt into amount of the given
     * fluid.
     */
    public static void registerMelting(Block block, Fluid fluid, int amount) {
        ItemStack stack = new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE);
        registerMelting(new MeltingRecipe(new RecipeMatch.Item(stack, 1, amount), fluid));
    }

    /**
     * Registers this itemstack NBT-SENSITIVE to melt into amount of the given
     * fluid.
     */
    public static void registerMelting(ItemStack stack, Fluid fluid, int amount) {
        registerMelting(new MeltingRecipe(new RecipeMatch.ItemCombination(amount, stack), fluid));
    }

    public static void registerMelting(String oredict, Fluid fluid, int amount) {
        registerMelting(new MeltingRecipe(new RecipeMatch.Oredict(oredict, 1, amount), fluid));
    }

    public static void registerMelting(MeltingRecipe recipe) {
        if (Arrays.stream(TinkersRebornConfig.fluidIgnore)
            .anyMatch(
                f -> f.equals(
                    recipe.output.getFluid()
                        .getName()))) {
            return;
        }
        meltingRegistry.add(recipe);
        // if (new TinkerRegisterEvent.MeltingRegisterEvent(recipe).fire()) {
        // meltingRegistry.add(recipe);
        // } else {
        // try {
        // String input =
        // recipe.input.getInputs().stream().findFirst().map(ItemStack::getUnlocalizedName)
        // .orElse("?");
        // log.debug("Registration of melting recipe for " +
        // recipe.getResult().getUnlocalizedName() + " from "
        // + input + " has been cancelled by event");
        // } catch (Exception e) {
        // log.error("Error when logging melting event", e);
        // }
        // }
    }

    /** Registers a casting recipe for casting table */
    public static void registerTableCasting(ItemStack output, ItemStack cast, Fluid fluid, int amount) {
        if (Arrays.stream(TinkersRebornConfig.fluidIgnore)
            .anyMatch(f -> f.equals(fluid.getName()))) {
            return;
        }
        RecipeMatch rm = null;
        if (cast != null) {
            rm = RecipeMatch.ofNBT(cast);
        }
        registerTableCasting(new CastingRecipe(output, rm, fluid, amount));
    }

    public static void registerTableCasting(ICastingRecipe recipe) {
        // if(new TinkerRegisterEvent.TableCastingRegisterEvent(recipe).fire()) {
        tableCastRegistry.add(recipe);
        // }
        // else {
        // try {
        // String output = Optional.ofNullable(recipe.getResult(ItemStack.EMPTY,
        // FluidRegistry.WATER)).map(ItemStack::getUnlocalizedName).orElse("Unknown");
        // log.debug("Registration of table casting recipe for " + output + " has been
        // cancelled by event");
        // } catch(Exception e) {
        // log.error("Error when logging table casting event", e);
        // }
        // }
    }

    /** Registers a casting recipe for the casting basin */
    public static void registerBasinCasting(ItemStack output, ItemStack cast, Fluid fluid, int amount) {
        if (Arrays.stream(TinkersRebornConfig.fluidIgnore)
            .anyMatch(f -> f.equals(fluid.getName()))) {
            return;
        }
        RecipeMatch rm = null;
        if (!TinkersRebornUtils.isStackEmpty(cast)) {
            rm = RecipeMatch.ofNBT(cast);
        }
        registerBasinCasting(new CastingRecipe(output, rm, fluid, amount));
    }

    public static void registerBasinCasting(ICastingRecipe recipe) {
        // if(new TinkerRegisterEvent.BasinCastingRegisterEvent(recipe).fire()) {
        basinCastRegistry.add(recipe);
        // }
        // else {
        // try {
        // String output = Optional.ofNullable(recipe.getResult(ItemStack.EMPTY,
        // FluidRegistry.WATER)).map(ItemStack::getUnlocalizedName).orElse("Unknown");
        // log.debug("Registration of basin casting recipe for " + output + " has been
        // cancelled by event");
        // } catch(Exception e) {
        // log.error("Error when logging basin casting event", e);
        // }
        // }
    }

    public static MeltingRecipe getMelting(ItemStack stack) {
        for (MeltingRecipe recipe : meltingRegistry) {
            if (recipe.matches(stack)) {
                return recipe;
            }
        }

        return null;
    }

    public static List<MeltingRecipe> getAllMeltingRecipies() {
        return ImmutableList.copyOf(meltingRegistry);
    }

    public static void integrate(MaterialIntegration mi) {
        materialIntegrations.add(mi);
    }

    public static List<MaterialIntegration> getMaterialIntegrations() {
        return materialIntegrations;
    }

    /**
     * Called by MaterialIntegration's to register tool part recipes
     * 
     * @param material
     */
    public static void registerToolpartMeltingCasting(TinkersRebornMaterial material) {
        // melt ALL the toolparts n stuff. Also cast them.
        Fluid fluid = material.getFluid();
        for (String type : TinkersRebornTools.patternAndCast.getAllPatternType()) {
            TinkersRebornToolPart toolPart = TinkersRebornRegistry.toolPartNameMap.get(type);
            ItemStack stack = toolPart.getNewPartWithMaterial(material);
            ItemStack cast = Pattern.newStackWithIdentifier(type);

            if (fluid != null && stack != null) {
                // melting
                registerMelting(stack, fluid, toolPart.getCost());
                // casting
                registerTableCasting(stack, cast, fluid, toolPart.getCost());
            }
            if (stack != null) {
                // register cast creation from the toolparts
                for (FluidStack fs : fluidForCast) {
                    registerTableCasting(new CastingRecipe(cast, RecipeMatch.ofNBT(stack), fs, true, true));
                }
            }

        }

        // same for shard
        ItemStack shardStack = TinkersRebornTools.shard.getNewPartWithMaterial(material);
        if (TinkersRebornTools.castShard != null && shardStack != null) {
            int cost = TinkersRebornTools.shard.cost;

            if (fluid != null) {
                // melting
                registerMelting(shardStack, fluid, cost);
                // casting
                registerTableCasting(shardStack, TinkersRebornTools.castShard, fluid, cost);
            }
            // register cast creation from the toolparts
            for (FluidStack fs : fluidForCast) {
                registerTableCasting(
                    new CastingRecipe(TinkersRebornTools.castShard, RecipeMatch.ofNBT(shardStack), fs, true, true));
            }
        }
    }

    /**
     * Registers melting for all directly supported pre- and suffixes of the ore.
     * E.g. "Iron" -> "ingotIron", "blockIron", "oreIron",
     */
    @SuppressWarnings("unchecked")
    public static void registerOredictMeltingCasting(Fluid fluid, String ore) {
        ImmutableSet.Builder<Pair<String, Integer>> builder = ImmutableSet.builder();
        Pair<String, Integer> nuggetOre = Pair.of("nugget" + ore, TinkersRebornMaterial.VALUE_Nugget);
        Pair<String, Integer> ingotOre = Pair.of("ingot" + ore, TinkersRebornMaterial.VALUE_Ingot);
        Pair<String, Integer> blockOre = Pair.of("block" + ore, TinkersRebornMaterial.VALUE_Block);
        Pair<String, Integer> oreOre = Pair.of("ore" + ore, TinkersRebornMaterial.VALUE_Ore());
        Pair<String, Integer> oreNetherOre = Pair.of("oreNether" + ore, (int) (2 * TinkersRebornMaterial.VALUE_Ore()));
        Pair<String, Integer> oreDenseOre = Pair.of("denseore" + ore, (int) (3 * TinkersRebornMaterial.VALUE_Ore()));
        Pair<String, Integer> orePoorOre = Pair.of("orePoor" + ore, (int) (3 * TinkersRebornMaterial.VALUE_Ore()));
        Pair<String, Integer> oreNuggetOre = Pair.of("oreNugget" + ore, (int) (TinkersRebornMaterial.VALUE_Ore()));
        Pair<String, Integer> plateOre = Pair.of("plate" + ore, TinkersRebornMaterial.VALUE_Ingot);
        Pair<String, Integer> gearOre = Pair.of("gear" + ore, TinkersRebornMaterial.VALUE_Ingot * 4);
        Pair<String, Integer> dustOre = Pair.of("dust" + ore, TinkersRebornMaterial.VALUE_Ingot);

        builder.add(
            nuggetOre,
            ingotOre,
            blockOre,
            oreOre,
            oreNetherOre,
            oreDenseOre,
            orePoorOre,
            oreNuggetOre,
            plateOre,
            gearOre,
            dustOre);
        Set<Pair<String, Integer>> knownOres = builder.build();

        // register oredicts
        addKnownOreFluid(fluid, knownOres);

        // register oredict castings!
        // ingot casting
        registerTableCasting(
            new PreferenceCastingRecipe(
                ingotOre.getLeft(),
                RecipeMatch.ofNBT(TinkersRebornTools.castIngot),
                fluid,
                ingotOre.getRight()));
        // nugget casting
        registerTableCasting(
            new PreferenceCastingRecipe(
                nuggetOre.getLeft(),
                RecipeMatch.ofNBT(TinkersRebornTools.castNugget),
                fluid,
                nuggetOre.getRight()));
        // block casting
        registerBasinCasting(
            new PreferenceCastingRecipe(
                blockOre.getLeft(),
                null, // no cast
                fluid,
                blockOre.getRight()));

        // plate casting
        // registerTableCasting(new PreferenceCastingRecipe(plateOre.getLeft(),
        // RecipeMatch.ofNBT(castPlate), fluid,
        // plateOre.getRight()));
        // gear casting
        // registerTableCasting(
        // new PreferenceCastingRecipe(gearOre.getLeft(), RecipeMatch.ofNBT(castGear),
        // fluid, gearOre.getRight()));

        // and also cast creation!
        for (FluidStack fs : fluidForCast) {
            registerTableCasting(
                new CastingRecipe(TinkersRebornTools.castIngot, RecipeMatch.of(ingotOre.getLeft()), fs, true, true));
            registerTableCasting(
                new CastingRecipe(TinkersRebornTools.castNugget, RecipeMatch.of(nuggetOre.getLeft()), fs, true, true));
            // registerTableCasting(new CastingRecipe(castPlate,
            // RecipeMatch.of(plateOre.getLeft()), fs, true, true));
            // registerTableCasting(new CastingRecipe(castGear,
            // RecipeMatch.of(gearOre.getLeft()), fs, true, true));
        }
    }

    public static void registerGemMeltingCasting(Fluid fluid, String oreSuffix, ItemStack gemCast) {
        String gemOre = "gem" + oreSuffix;
        String blockOre = "block" + oreSuffix;
        String rawOre = "ore" + oreSuffix;

        registerMelting(new MeltingRecipe(RecipeMatch.of(gemOre, TinkersRebornMaterial.VALUE_Gem), fluid));

        registerMelting(new MeltingRecipe(RecipeMatch.of(blockOre, TinkersRebornMaterial.VALUE_Gem * 9), fluid));

        registerMelting(
            new MeltingRecipe(
                RecipeMatch.of(rawOre, (int) (TinkersRebornMaterial.VALUE_Gem * TinkersRebornConfig.oreToIngotRatio)),
                fluid));

        registerTableCasting(
            new PreferenceCastingRecipe(gemOre, RecipeMatch.ofNBT(gemCast), fluid, TinkersRebornMaterial.VALUE_Gem));

        registerBasinCasting(new PreferenceCastingRecipe(blockOre, null, fluid, TinkersRebornMaterial.VALUE_Gem * 9));
    }

    /**
     * Adds a fluid to the knownOreFluids list, adding recipes for each combination
     * 
     * @param fluid     Fluid recipes belong to
     * @param knownOres Set of pairs of an oredict name to a integer fluid amount
     */
    private static void addKnownOreFluid(Fluid fluid, Set<Pair<String, Integer>> knownOres) {
        if (Arrays.stream(TinkersRebornConfig.fluidIgnore)
            .anyMatch(f -> f.equals(fluid.getName()))) {
            return;
        }
        for (Pair<String, Integer> pair : knownOres) {
            registerMelting(new MeltingRecipe(RecipeMatch.of(pair.getLeft(), pair.getRight()), fluid));
        }

        knownOreFluids.put(fluid, knownOres);
    }

    public static void removeHiddenMaterial() {
        materialIdentifierMaps.entrySet()
            .removeIf(
                e -> e.getValue()
                    .isHidden());

        allMaterialsList.clear();
        allMaterialsList.addAll(materialIdentifierMaps.values());
    }

    public static List<TinkersRebornMaterial> getAllMaterialList() {
        return ImmutableList.copyOf(allMaterialsList);
    }

    public static RenderMaterial getRenderMaterial(String identifier) {
        return renderMaterials.get(identifier);
    }

    public static Map<String, RenderMaterial> getRenderMaterialMap() {
        return ImmutableMap.copyOf(renderMaterials);
    }

    public static Map<String, TinkersRebornFluid> getAllFluidMap() {
        return ImmutableMap.copyOf(allTinkersFluidMap);
    }

    public static List<ToolCore> getToolForgeCraftingList() {
        return ImmutableList.copyOf(toolForgeCrafting);
    }

    public static List<ToolCore> getToolStationCraftingList() {
        return ImmutableList.copyOf(toolStationCrafting);
    }

    public static ICastingRecipe getTableCasting(ItemStack cast, Fluid fluid) {
        for (ICastingRecipe recipe : tableCastRegistry) {
            if (recipe.matches(cast, fluid)) {
                return recipe;
            }
        }
        return null;
    }

    public static ICastingRecipe getBasinCasting(ItemStack cast, Fluid fluid) {
        for (ICastingRecipe recipe : basinCastRegistry) {
            if (recipe.matches(cast, fluid)) {
                return recipe;
            }
        }
        return null;
    }

    public static List<ICastingRecipe> getTableCasting() {
        return ImmutableList.copyOf(tableCastRegistry);
    }

    public static List<ICastingRecipe> getBasinCasting() {
        return ImmutableList.copyOf(basinCastRegistry);
    }

    public static void addFluidForCast() {
        for (String entry : TinkersRebornConfig.fluidForCast) {
            String[] parts = entry.split(";");
            if (parts.length != 2) {
                TinkersReborn.LOG.error("Invalid fluid for cast entry: {}", entry);
                continue;
            }
            String fluidName = parts[0];
            int amount;
            try {
                amount = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                TinkersReborn.LOG.error("Invalid fluid amount in fluid for cast entry: {}", entry);
                continue;
            }
            Fluid fluid = FluidRegistry.getFluid(fluidName);
            if (fluid == null) {
                TinkersReborn.LOG.error("Fluid not found for cast: {}", fluidName);
                continue;
            }
            fluidForCast.add(new FluidStack(fluid, amount));
        }
    }

    /**
     * Register all entities (and optionally subtypes) from config to melt into the
     * specified fluidstack
     */
    public static void registerEntityMelting() {
        for (String entry : TinkersRebornConfig.entityMelting) {
            String[] parts = entry.split(";");
            if (parts.length != 4) {
                TinkersReborn.LOG.error("Invalid entity melting entry: {}", entry);
                continue;
            }
            String entityRL = parts[0];
            String subtypes = parts[1];
            String fluidName = parts[2];
            int amount;
            try {
                amount = Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                TinkersReborn.LOG.error("Invalid fluid amount in entity melting entry: {}", entry);
                continue;
            }

            Class<? extends Entity> entityEntry = EntityList.stringToClassMapping.get(entityRL);
            if (entityEntry == null) {
                TinkersReborn.LOG.error("Entity not found for melting: {}", entityRL);
                continue;
            }
            Fluid fluid = FluidRegistry.getFluid(fluidName);
            if (fluid == null) {
                TinkersReborn.LOG.error("Fluid not found for entity melting: {}", fluidName);
                continue;
            }

            FluidStack fluidStack = new FluidStack(fluid, amount);
            if (subtypes.equals("true")) {
                TinkersRebornRegistry.registerEntityMeltingForAll(entityEntry, fluidStack);
            } else {
                TinkersRebornRegistry.registerEntityMelting(entityEntry, fluidStack);
            }
        }
    }

    /**
     * Register all entities that extend the given class to melt into the specified
     * fluidstack
     */
    public static void registerEntityMeltingForAll(Class<? extends Entity> clazz, FluidStack liquid) {
        for (Class<? extends Entity> entityClass : EntityList.stringToClassMapping.values()) {
            if (clazz.isAssignableFrom(entityClass)) {
                registerEntityMelting(entityClass, liquid);
            }
        }
    }

    /**
     * Register an entity to melt into the given fluidstack. The fluidstack is
     * returned for 1 heart damage
     */
    public static void registerEntityMelting(Class<? extends Entity> clazz, FluidStack liquid) {
        String name = EntityList.classToStringMapping.get(clazz);

        if (name == null) {
            TinkersReborn.LOG
                .fatal("Entity Melting: Entity {} is not registered in the EntityList", clazz.getSimpleName());
            return;
        }
        entityMeltingRegistry.put(name, liquid);
        if (TinkersRebornConfig.debug) {
            TinkersReborn.LOG.info(
                "Registered entity melting for {} into {} mB of {}",
                clazz.getSimpleName(),
                liquid.amount,
                liquid.getLocalizedName());
        }
    }

    public static FluidStack getMeltingForEntity(Entity entity) {
        String name = EntityList.classToStringMapping.get(entity.getClass());
        return getMeltingForEntity(name);
    }

    public static FluidStack getMeltingForEntity(String name) {
        FluidStack fluidStack = entityMeltingRegistry.get(name);
        // check if the fluid is the correct one to use
        return Optional.ofNullable(fluidStack)
            .orElse(null);
    }

    public static Map<String, FluidStack> getAllEntityMelting() {
        return ImmutableMap.copyOf(entityMeltingRegistry);
    }

    public static void registerAlloy(FluidStack result, FluidStack... inputs) {
        if (result.amount < 1) {
            TinkersReborn.LOG.fatal(
                "Alloy Recipe: Resulting alloy {} has to have an amount ({})",
                result.getLocalizedName(),
                result.amount);
            return;
        }
        if (inputs.length < 2) {
            TinkersReborn.LOG
                .fatal("Alloy Recipe: Alloy for {} must consist of at least 2 liquids", result.getLocalizedName());
            return;
        }

        registerAlloy(new AlloyRecipe(result, inputs));
    }

    public static void registerAlloy(AlloyRecipe recipe) {
        // if(new TinkerRegisterEvent.AlloyRegisterEvent(recipe).fire()) {
        alloyRegistry.add(recipe);
        // }
        // else {
        // try {
        // String input = recipe.getFluids().stream().map(FluidStack::getUnlocalizedName).collect(Collectors.joining(",
        // "));
        // String output = recipe.getResult().getUnlocalizedName();
        // log.debug("Registration of alloy recipe for " + output + " from [" + input + "] has been cancelled by
        // event");
        // } catch(Exception e) {
        // log.error("Error when logging alloy event", e);
        // }
        // }
    }

    public static boolean isIntegrated(Fluid fluid) {
        String name = FluidRegistry.getFluidName(fluid);
        if (name != null) {
            for (MaterialIntegration integration : getMaterialIntegrations()) {
                if (integration.isIntegrated() && integration.fluid != null
                    && name.equals(integration.fluid.getName())) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean isIntegrated(Fluid... fluids) {
        return Arrays.asList(fluids)
            .stream()
            .map(TinkersRebornRegistry::isIntegrated)
            .allMatch(Boolean::booleanValue);
    }

    public static List<AlloyRecipe> getAlloys() {
        return ImmutableList.copyOf(alloyRegistry);
    }

    /**
     * @return The list of all drying rack recipes
     */
    public static List<DryingRecipe> getAllDryingRecipes() {
        return ImmutableList.copyOf(dryingRegistry);
    }

    /**
     * Adds a new drying recipe
     *
     * @param input  Input ItemStack
     * @param output Output ItemStack
     * @param time   Recipe time in ticks
     */
    public static void registerDryingRecipe(ItemStack input, ItemStack output, int time) {
        if (TinkersRebornUtils.isStackEmpty(output) || TinkersRebornUtils.isStackEmpty(input)) {
            return;
        }
        addDryingRecipe(new DryingRecipe(new RecipeMatch.Item(input, 1), output, time));
    }

    /**
     * Adds a new drying recipe
     *
     * @param input  Input Item
     * @param output Output ItemStack
     * @param time   Recipe time in ticks
     */
    public static void registerDryingRecipe(Item input, ItemStack output, int time) {
        if (TinkersRebornUtils.isStackEmpty(output) || input == null) {
            return;
        }

        ItemStack stack = new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE);
        addDryingRecipe(new DryingRecipe(new RecipeMatch.Item(stack, 1), output, time));
    }

    /**
     * Adds a new drying recipe
     *
     * @param input  Input Item
     * @param output Output Item
     * @param time   Recipe time in ticks
     */
    public static void registerDryingRecipe(Item input, Item output, int time) {
        if (output == null || input == null) {
            return;
        }

        ItemStack stack = new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE);
        addDryingRecipe(new DryingRecipe(new RecipeMatch.Item(stack, 1), new ItemStack(output), time));
    }

    /**
     * Adds a new drying recipe
     *
     * @param input  Input Block
     * @param output Output Block
     * @param time   Recipe time in ticks
     */
    public static void registerDryingRecipe(Block input, Block output, int time) {
        if (output == null || input == null) {
            return;
        }

        ItemStack stack = new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE);
        addDryingRecipe(new DryingRecipe(new RecipeMatch.Item(stack, 1), new ItemStack(output), time));
    }

    /**
     * Adds a new drying recipe
     *
     * @param oredict Input ore dictionary entry
     * @param output  Output ItemStack
     * @param time    Recipe time in ticks
     */
    public static void registerDryingRecipe(String oredict, ItemStack output, int time) {
        if (TinkersRebornUtils.isStackEmpty(output) || oredict == null) {
            return;
        }

        addDryingRecipe(new DryingRecipe(new RecipeMatch.Oredict(oredict, 1), output, time));
    }

    public static void addDryingRecipe(DryingRecipe recipe) {
        // if(new TinkerRegisterEvent.DryingRackRegisterEvent(recipe).fire()) {
        dryingRegistry.add(recipe);
        // }
        // else {
        // try {
        // String input = recipe.input.getInputs().stream().findFirst().map(ItemStack::getUnlocalizedName).orElse("?");
        // String output = recipe.getResult().getUnlocalizedName();
        // log.debug("Registration of drying rack recipe for " + output + " from " + input + " has been cancelled by
        // event");
        // } catch(Exception e) {
        // log.error("Error when logging drying rack event", e);
        // }
        // }
    }

    /**
     * Gets the drying time for a drying recipe
     *
     * @param input Input ItemStack
     * @return Output drying time, or -1 if no recipe is found
     */
    public static int getDryingTime(ItemStack input) {
        for (DryingRecipe r : dryingRegistry) {
            if (r.matches(input)) {
                return r.getTime();
            }
        }

        return -1;
    }

    /**
     * Gets the result for a drying recipe
     *
     * @param input Input ItemStack
     * @return Output A copy of the output ItemStack, or Itemstack.EMPTY if no recipe is found
     */
    public static ItemStack getDryingResult(ItemStack input) {
        for (DryingRecipe r : dryingRegistry) {
            if (r.matches(input)) {
                return r.getResult();
            }
        }

        return null;
    }

    public static boolean checkHadManualIconRegistered(String name) {
        return manualIcons.containsKey(name);
    }

    public static void registerManualIcon(String name, ItemStack stack) {
        manualIcons.put(name, stack);
    }

    public static void registerManualIcon(String name, ItemStack[] stacks) {
        manualIcons.computeIfAbsent(name, k -> stacks);
    }

    public static Object getManualIcon(String name) {
        return manualIcons.get(name);
    }

    public static ItemStack getOrRegisterManualIcon(String name) {
        if (!checkHadManualIconRegistered(name)) {
            registerManualIcon(name, getItemStackFromString(name));
        }
        return (ItemStack) getManualIcon(name);
    }

    public static ItemStack getItemStackFromString(String name) {
        String[] icon = name.split(":");
        String iconStackName = name;
        int iconDamage = 0;
        if (icon.length == 3) {
            iconStackName = icon[0] + ":" + icon[1];
            iconDamage = Integer.parseInt(icon[2]);
        }
        return new ItemStack((Item) Item.itemRegistry.getObject(iconStackName), 1, iconDamage);
    }

    public static ItemStack getOrRegisterManualIcon(String name, ItemStack stack) {
        if (!checkHadManualIconRegistered(name)) {
            registerManualIcon(name, stack);
        }
        return (ItemStack) getManualIcon(name);
    }

    public static TinkersRebornRecipeHolder[] getOrRegisterRecipeIcon(String name) {
        if (!recipeIcons.containsKey(name)) {
            ItemStack outPutStack = getOrRegisterManualIcon(name);
            List<TinkersRebornRecipeHolder> recipes = new ArrayList<>();
            for (IRecipe i : CraftingManager.getInstance()
                .getRecipeList()) {
                ItemStack output = i.getRecipeOutput();
                if (output != null && output.isItemEqual(outPutStack)) recipes.add(new TinkersRebornRecipeHolder(i));
            }

            for (Entry<ItemStack, ItemStack> t : FurnaceRecipes.smelting()
                .getSmeltingList()
                .entrySet()) {
                if (t.getValue()
                    .isItemEqual(outPutStack)) recipes.add(new TinkersRebornRecipeHolder(t.getKey(), t.getValue()));
            }

            recipeIcons.put(name, recipes.toArray(new TinkersRebornRecipeHolder[] {}));
        }
        return recipeIcons.get(name);
    }

    public static TinkersRebornRecipeHolder[] registerTinkersRebornToolRecipeIcon(String name, ItemStack[][] inputs,
        ItemStack output, RecipeType type) {
        if (!recipeIcons.containsKey(name)) {
            getOrRegisterManualIcon(name, output);
            recipeIcons
                .put(name, new TinkersRebornRecipeHolder[] { new TinkersRebornRecipeHolder(inputs, output, type) });
        }
        return recipeIcons.get(name);
    }
}
