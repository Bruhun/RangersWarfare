// Generates item models: flat item/generated models for simple items and the
// hand crossbow with its pulling/charged display overrides. Output:
// assets/<modid>/models/item/
package net.Bruhun.rangerswarfare.datagen;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, RangersWarfare.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.SULPHUR.get());
        basicItem(ModItems.TESTAMENT.get());
        basicItem(ModItems.TRAP_TOOLS.get());
        basicItem(ModItems.CATAPULT.get());
        basicItem(ModItems.FLAME_TRAP.get());
        basicItem(ModItems.BEAR_TRAP.get());
        handCrossbow(ModItems.HAND_CROSSBOW.getId().getPath());
        galeForce(ModItems.GALE_FORCE.getId().getPath());
    }

    private void galeForce(String name) {
        ItemModelBuilder base = getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/galeforce/galeforce_standby"));

        base.transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(-90.0F, 0.0F, -60.0F).translation(2.0F, 0.1F, -3.0F).scale(0.9F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(-90.0F, 0.0F, 30.0F).translation(2.0F, 0.1F, -3.0F).scale(0.9F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-90.0F, 0.0F, -55.0F).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-90.0F, 0.0F, 35.0F).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .end();

        ItemModelBuilder pulling0 = getBuilder(name + "_pulling_0")
                .parent(base)
                .texture("layer0", modLoc("item/galeforce/galeforce_pulling_0"));
        ItemModelBuilder pulling1 = getBuilder(name + "_pulling_1")
                .parent(base)
                .texture("layer0", modLoc("item/galeforce/galeforce_pulling_1"));
        ItemModelBuilder pulling2 = getBuilder(name + "_pulling_2")
                .parent(base)
                .texture("layer0", modLoc("item/galeforce/galeforce_pulling_2"));
        ItemModelBuilder arrow = getBuilder(name + "_arrow")
                .parent(base)
                .texture("layer0", modLoc("item/galeforce/galeforce_arrow"));
        ItemModelBuilder testament = getBuilder(name + "_testament")
                .parent(base)
                .texture("layer0", modLoc("item/galeforce/galeforce_testament"));

        base.override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .model(pulling0)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .predicate(ResourceLocation.withDefaultNamespace("pull"), 0.58F)
                .model(pulling1)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .predicate(ResourceLocation.withDefaultNamespace("pull"), 1.0F)
                .model(pulling2)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("charged"), 1.0F)
                .model(arrow)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("charged"), 1.0F)
                .predicate(modLoc("testament"), 1.0F)
                .model(testament)
                .end();
    }

    private void handCrossbow(String name) {
        ItemModelBuilder base = getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", mcLoc("item/crossbow_standby"));

        base.transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(-90.0F, 0.0F, -60.0F).translation(2.0F, 0.1F, -3.0F).scale(0.9F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(-90.0F, 0.0F, 30.0F).translation(2.0F, 0.1F, -3.0F).scale(0.9F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-90.0F, 0.0F, -55.0F).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-90.0F, 0.0F, 35.0F).translation(1.13F, 3.2F, 1.13F).scale(0.68F).end()
                .end();

        ItemModelBuilder pulling0 = getBuilder(name + "_pulling_0")
                .parent(base)
                .texture("layer0", mcLoc("item/crossbow_pulling_0"));
        ItemModelBuilder pulling1 = getBuilder(name + "_pulling_1")
                .parent(base)
                .texture("layer0", mcLoc("item/crossbow_pulling_1"));
        ItemModelBuilder pulling2 = getBuilder(name + "_pulling_2")
                .parent(base)
                .texture("layer0", mcLoc("item/crossbow_pulling_2"));
        ItemModelBuilder arrow = getBuilder(name + "_arrow")
                .parent(base)
                .texture("layer0", mcLoc("item/crossbow_arrow"));
        ItemModelBuilder firework = getBuilder(name + "_firework")
                .parent(base)
                .texture("layer0", mcLoc("item/crossbow_firework"));

        base.override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .model(pulling0)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .predicate(ResourceLocation.withDefaultNamespace("pull"), 0.58F)
                .model(pulling1)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("pulling"), 1.0F)
                .predicate(ResourceLocation.withDefaultNamespace("pull"), 1.0F)
                .model(pulling2)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("charged"), 1.0F)
                .model(arrow)
                .end()
                .override()
                .predicate(ResourceLocation.withDefaultNamespace("charged"), 1.0F)
                .predicate(ResourceLocation.withDefaultNamespace("firework"), 1.0F)
                .model(firework)
                .end();
    }
}
