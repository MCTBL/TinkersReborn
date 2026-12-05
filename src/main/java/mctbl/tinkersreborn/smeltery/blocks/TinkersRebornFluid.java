package mctbl.tinkersreborn.smeltery.blocks;

import net.minecraftforge.fluids.Fluid;

import mctbl.tinkersreborn.util.TinkersRebornUtils;

public class TinkersRebornFluid extends Fluid {

    public final int color;
    public final String identifier;
    public final String fluidName;

    /**
     * @param fluidName  iron.molten / blood
     * @param color      0xFFC1C1C1
     * @param identifier texture name like molten_iron / liquid_blood
     */
    public TinkersRebornFluid(String fluidName, int color, String identifier) {
        super("tinkersreborn." + fluidName);
        this.fluidName = fluidName;
        this.color = color;
        this.identifier = identifier;
    }

    public static TinkersRebornFluid createMolten(String name, int color, String identifier) {
        return createMolten(name, color, identifier, 300);
    }

    public static TinkersRebornFluid createMolten(String name, int color, String identifier, int temperature) {
        TinkersRebornFluid f = new TinkersRebornFluid("molten_" + name, color, identifier);
        f.setDensity(3000)
            .setViscosity(6000)
            .setTemperature(temperature)
            .setLuminosity(12);
        return f;
    }

    @Override
    public String getUnlocalizedName() {
        return "tinkersreborn.fluid." + this.fluidName;
    }

    @Override
    public String getLocalizedName() {
        return TinkersRebornUtils.translate(this.getUnlocalizedName());
    }

    @Override
    public int getColor() {
        return this.color;
    }
}
