package com.gmail.rohzek.simpleindustry.lib;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigurationManager
{
	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final General GENERAL = new General(BUILDER);
    public static final ModConfigSpec spec = BUILDER.build();
    
    public enum UpgradeSource { BOTH, CRAFT, LOOT }
    
    public static class General 
    {
    	public final ModConfigSpec.ConfigValue<Boolean> isDebug;
    	public final ModConfigSpec.IntValue dustPerOre;
    	public final ModConfigSpec.IntValue dustPerRaw;
    	public final ModConfigSpec.IntValue generatorOutput;
    	public final ModConfigSpec.IntValue diamondPerOre, emeraldPerOre, lapisPerOre, redstonePerOre, otherPerOre;
    	public final ModConfigSpec.EnumValue<UpgradeSource> upgradeSource;
    	
    	public General(ModConfigSpec.Builder builder)
        {
            builder.push("General");
            
            isDebug = builder
                    .comment("Enables/Disables debug mode logging [false/true|default:false]")
                    .translation("debugmode." + Reference.MODID + ".config")
                    .define("isDebug", false);
            
            dustPerOre = builder
                    .comment("Dust made by pulverizing one ore block [default:2]")
                    .defineInRange("dustPerOre", 2, 1, 64);
            
            dustPerRaw = builder
                    .comment("Dust made by pulverizing one raw metal [default:2]")
                    .defineInRange("dustPerRaw", 2, 1, 64);
            
            generatorOutput = builder
                    .comment("FE per tick made by the generator [default:40]")
                    .defineInRange("generatorOutput", 40, 1, 10000);

            diamondPerOre = builder.comment("Diamonds from pulverizing one ore block [default:2]").defineInRange("diamondPerOre", 2, 1, 64);
            emeraldPerOre = builder.comment("Emeralds from pulverizing one ore block [default:2]").defineInRange("emeraldPerOre", 2, 1, 64);
            lapisPerOre = builder.comment("Lapis from pulverizing one ore block [default:12]").defineInRange("lapisPerOre", 12, 1, 64);
            redstonePerOre = builder.comment("Redstone from pulverizing one ore block [default:8]").defineInRange("redstonePerOre", 8, 1, 64);
            
            otherPerOre = builder
                    .comment("Raw metal or gems from pulverizing one ore block that has no dust of its own, such as another mod's [default:2]")
                    .defineInRange("otherPerOre", 2, 1, 64);
            
            upgradeSource = builder
                    .comment("How efficiency upgrades are obtained: BOTH, CRAFT or LOOT. Takes effect on /reload or restart [default:BOTH]")
                    .defineEnum("upgradeSource", UpgradeSource.BOTH);

            builder.pop();
        }
    }
}
