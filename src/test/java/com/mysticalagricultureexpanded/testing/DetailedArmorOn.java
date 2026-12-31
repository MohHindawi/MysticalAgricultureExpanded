package com.mysticalagricultureexpanded.testing;

import com.mysticalagricultureexpanded.client.WornFraming;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.armor.client.DetailedArmorFraming;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Turns detailed armor on (it's off by default) for a test class, with {@code @ExtendWith(DetailedArmorOn.class)}, and
 * back as it was afterwards. Each change under it stays on unless the test turns it off. Also frames its pieces in
 * previews of them worn, as the feature does in game.
 */
public final class DetailedArmorOn implements BeforeAllCallback, AfterAllCallback {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(DetailedArmorOn.class);

    @Override
    public void beforeAll(ExtensionContext context) {
        WornFraming.addFramer(DetailedArmorFraming.INSTANCE);
        context.getStore(NAMESPACE).put("old", ModConfigs.DETAILED_ARMOR_ENABLED.get());
        ModConfigs.DETAILED_ARMOR_ENABLED.set(true);
    }

    @Override
    public void afterAll(ExtensionContext context) {
        ModConfigs.DETAILED_ARMOR_ENABLED.set(context.getStore(NAMESPACE).get("old", Boolean.class));
    }
}
