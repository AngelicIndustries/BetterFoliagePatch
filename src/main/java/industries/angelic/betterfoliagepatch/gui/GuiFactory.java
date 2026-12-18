package industries.angelic.betterfoliagepatch.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import industries.angelic.betterfoliagepatch.BetterFoliagePatch;
import industries.angelic.betterfoliagepatch.config.Config;

public class GuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraft) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return Screen.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class Screen extends GuiConfig {

        public Screen(GuiScreen parent) {
            super(parent, categories(), BetterFoliagePatch.MODID, false, false, "Better Foliage Patch");
        }

        private static List<IConfigElement> categories() {
            List<IConfigElement> list = new ArrayList<>();
            for (String category : Config.Categories.ALL) {
                list.add(
                    new ConfigElement(
                        Config.configuration.getCategory(category)
                            .setLanguageKey(BetterFoliagePatch.MODID + ".config." + category)));
            }
            return list;
        }
    }
}
