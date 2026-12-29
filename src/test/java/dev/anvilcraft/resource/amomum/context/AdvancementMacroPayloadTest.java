package dev.anvilcraft.resource.amomum.context;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AdvancementMacroPayloadTest {
    @Test
    void mergeTriggerFieldsProtectsReservedKeysAndDropsInvalidMacroKeys() {
        CompoundTag root = new CompoundTag();
        root.putString(AdvancementMacroPayload.KEY_ADVANCEMENT, "minecraft:story/mine_stone");
        root.putString(AdvancementMacroPayload.KEY_CRITERION, "get_stone");
        root.putString(AdvancementMacroPayload.KEY_TRIGGER, "minecraft:inventory_changed");
        root.putString(AdvancementMacroPayload.KEY_SOURCE, "trigger");

        CompoundTag triggerFields = new CompoundTag();
        triggerFields.putString(AdvancementMacroPayload.KEY_ADVANCEMENT, "hijacked");
        triggerFields.putString(AdvancementMacroPayload.KEY_CRITERION, "hijacked");
        triggerFields.putString(AdvancementMacroPayload.KEY_TRIGGER, "hijacked");
        triggerFields.putString(AdvancementMacroPayload.KEY_SOURCE, "hijacked");
        triggerFields.putString(AdvancementMacroPayload.KEY_RAW, "hijacked");
        triggerFields.putString("bad.key", "invalid");
        triggerFields.putString("bad-key", "invalid");
        triggerFields.putString("", "invalid");
        triggerFields.putInt("slots_full", 3);

        CompoundTag item = new CompoundTag();
        item.putString("id", "minecraft:cobblestone");
        triggerFields.put("item", item);

        AdvancementMacroPayload.mergeTriggerFields(root, triggerFields);
        item.putString("id", "minecraft:mutated");

        Assertions.assertEquals("minecraft:story/mine_stone", root.getStringOr(AdvancementMacroPayload.KEY_ADVANCEMENT, ""));
        Assertions.assertEquals("get_stone", root.getStringOr(AdvancementMacroPayload.KEY_CRITERION, ""));
        Assertions.assertEquals("minecraft:inventory_changed", root.getStringOr(AdvancementMacroPayload.KEY_TRIGGER, ""));
        Assertions.assertEquals("trigger", root.getStringOr(AdvancementMacroPayload.KEY_SOURCE, ""));
        Assertions.assertFalse(root.contains(AdvancementMacroPayload.KEY_RAW));
        Assertions.assertFalse(root.contains("bad.key"));
        Assertions.assertFalse(root.contains("bad-key"));
        Assertions.assertFalse(root.contains(""));
        Assertions.assertEquals(3, root.getIntOr("slots_full", -1));
        Assertions.assertEquals("minecraft:cobblestone", root.getCompoundOrEmpty("item").getStringOr("id", ""));
    }

    @Test
    void finalizePayloadSanitizesKeysAndAttachesNonRecursiveRawSnapshot() {
        CompoundTag root = new CompoundTag();
        root.putString(AdvancementMacroPayload.KEY_ADVANCEMENT, "example:test");
        root.putString("valid_key_1", "ok");
        root.putString("invalid.dot", "drop");
        root.putString(AdvancementMacroPayload.KEY_RAW, "stale");

        CompoundTag finalized = AdvancementMacroPayload.finalizePayload(root);

        Assertions.assertEquals("example:test", finalized.getStringOr(AdvancementMacroPayload.KEY_ADVANCEMENT, ""));
        Assertions.assertEquals("ok", finalized.getStringOr("valid_key_1", ""));
        Assertions.assertFalse(finalized.contains("invalid.dot"));
        Assertions.assertTrue(finalized.contains(AdvancementMacroPayload.KEY_RAW));

        CompoundTag raw = finalized.getCompoundOrEmpty(AdvancementMacroPayload.KEY_RAW);
        Assertions.assertEquals("example:test", raw.getStringOr(AdvancementMacroPayload.KEY_ADVANCEMENT, ""));
        Assertions.assertEquals("ok", raw.getStringOr("valid_key_1", ""));
        Assertions.assertFalse(raw.contains("invalid.dot"));
        Assertions.assertFalse(raw.contains(AdvancementMacroPayload.KEY_RAW));

        Tag topValid = finalized.get("valid_key_1");
        Assertions.assertNotNull(topValid);
        finalized.putString("valid_key_1", "mutated");
        Assertions.assertEquals("ok", raw.getStringOr("valid_key_1", ""));
    }

    @Test
    void macroKeyValidationMatchesVanillaMacroRules() {
        Assertions.assertTrue(AdvancementMacroPayload.isValidMacroKey("advancement"));
        Assertions.assertTrue(AdvancementMacroPayload.isValidMacroKey("player_uuid_2"));
        Assertions.assertFalse(AdvancementMacroPayload.isValidMacroKey(""));
        Assertions.assertFalse(AdvancementMacroPayload.isValidMacroKey("player.name"));
        Assertions.assertFalse(AdvancementMacroPayload.isValidMacroKey("item-id"));
        Assertions.assertFalse(AdvancementMacroPayload.isValidMacroKey("with space"));
    }
}
